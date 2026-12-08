package gr.hua.petcare;

import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

/** All business rules live here; controllers never touch repositories. */
@Service
public class PetCareService {

    private static final LocalTime OPEN = LocalTime.of(9, 0);
    private static final LocalTime CLOSE = LocalTime.of(17, 0);
    private static final int MINUTES = 30;

    private final PetRepository pets;
    private final AppointmentRepository appointments;
    private final VetAvailabilityRepository availability;
    private final VisitRepository visits;
    private final VaccineRepository vaccines;

    public PetCareService(PetRepository pets, AppointmentRepository appointments,
                          VetAvailabilityRepository availability, VisitRepository visits,
                          VaccineRepository vaccines) {
        this.pets = pets;
        this.appointments = appointments;
        this.availability = availability;
        this.visits = visits;
        this.vaccines = vaccines;
    }

    // Read methods: controllers ask the service, so they never touch a repository directly.
    // Sort.by(...) becomes ORDER BY in the SQL query.
    public List<Pet> listPets() { return pets.findAll(Sort.by("id")); }
    public List<Appointment> listAppointments() { return appointments.findAll(Sort.by("day", "startTime")); }
    public List<VetAvailability> listAvailability() { return availability.findAll(Sort.by("day", "startTime")); }
    public List<Visit> listVisits() { return visits.findAll(Sort.by("day").descending()); }
    public List<Vaccine> listVaccines() { return vaccines.findAll(Sort.by("day").descending()); }

    public Pet addPet(String name, String type, Integer age) {
        need(name, type, age);
        if (age < 0) throw bad("Η ηλικία δεν μπορεί να είναι αρνητική.");
        Pet p = new Pet();
        p.name = name.trim();
        p.type = type.trim();
        p.age = age;
        return pets.save(p);
    }

    /**
     * Deletes a pet together with everything that points to it.
     * Appointments, visits and vaccines have a foreign key (pet_id) to the pet, so PostgreSQL
     * refuses to delete the pet while those rows exist. They must be deleted first.
     * @Transactional puts all four deletes in ONE database transaction: if any step fails,
     * everything is rolled back and nothing stays half-deleted (atomicity, the "A" in ACID).
     */
    @Transactional
    public void deletePet(Long id) {
        if (!pets.existsById(id)) throw notFound("Το κατοικίδιο δεν βρέθηκε.");
        appointments.deleteByPetId(id);
        visits.deleteByPetId(id);
        vaccines.deleteByPetId(id);
        pets.deleteById(id);
    }

    /**
     * Books an appointment. The rules run in order, and the first one that fails stops the method
     * with an HTTP error (400 invalid input, 404 unknown pet, 409 time already taken).
     * Nothing is written to the database unless every rule passes.
     * Note: two requests arriving at the same moment could both pass the overlap check before either
     * saves. A database constraint or a lock would close that gap (a good topic for the report).
     */
    @Transactional
    public Appointment book(Long petId, LocalDate day, LocalTime time, String reason) {
        need(petId, day, time);
        // Rule 0: the pet must exist (404 otherwise).
        Pet pet = pet(petId);
        // Rule 1: the appointment must be in the future.
        if (!LocalDateTime.of(day, time).isAfter(LocalDateTime.now())) throw bad("Επίλεξε μελλοντική ημερομηνία και ώρα!");
        // Rule 2: Monday to Friday, and the whole 30-minute slot must fit between 09:00 and 17:00.
        // The last allowed start time is therefore 16:30 (CLOSE minus MINUTES).
        checkWeekday(day);
        LocalTime end = time.plusMinutes(MINUTES);
        if (time.isBefore(OPEN) || time.isAfter(CLOSE.minusMinutes(MINUTES))) throw bad("Το ωράριο του κτηνιατρείου είναι 09:00–17:00.");
        // Rule 3: the vet must have declared a free period that fully contains this slot.
        // anyMatch(...) is true if at least one availability row on that day covers [time, end].
        boolean offered = availability.findByDay(day).stream()
                .anyMatch(a -> !time.isBefore(a.startTime) && !end.isAfter(a.endTime));
        if (!offered) throw bad("Ο κτηνίατρος δεν έχει δηλώσει διαθεσιμότητα για αυτή την ημερομηνία και ώρα.");
        // Rule 4: no overlap with an existing, non-cancelled appointment on the same day.
        // Two time ranges overlap when each one starts before the other one ends:
        //   newStart < existingEnd  AND  existingStart < newEnd
        boolean taken = appointments.findByDay(day).stream()
                .anyMatch(a -> !"CANCELLED".equals(a.status)
                        && time.isBefore(a.startTime.plusMinutes(MINUTES)) && a.startTime.isBefore(end));
        if (taken) throw conflict("Η ώρα αυτή είναι ήδη δεσμευμένη!");
        // All rules passed: create the row. The status defaults to PENDING until the vet confirms.
        Appointment a = new Appointment();
        a.pet = pet;
        a.day = day;
        a.startTime = time;
        a.reason = reason;
        return appointments.save(a);
    }

    // Only the vet's two actions are allowed here; any other text is rejected with 400.
    public Appointment setStatus(Long id, String status) {
        if (!"CONFIRMED".equals(status) && !"CANCELLED".equals(status)) throw bad("Άκυρη κατάσταση.");
        Appointment a = appointments.findById(id).orElseThrow(() -> notFound("Το ραντεβού δεν βρέθηκε."));
        a.status = status;
        return appointments.save(a);
    }

    public void deleteAppointment(Long id) {
        if (!appointments.existsById(id)) throw notFound("Το ραντεβού δεν βρέθηκε.");
        appointments.deleteById(id);
    }

    /**
     * Adds a period when the vet accepts appointments. The checks go from cheapest to most expensive:
     * valid range, not in the past, weekday, inside opening hours, and finally a database lookup
     * to make sure it does not overlap another period on the same day (409).
     */
    @Transactional
    public VetAvailability addAvailability(LocalDate day, LocalTime start, LocalTime end) {
        need(day, start, end);
        if (!start.isBefore(end)) throw bad("Η ώρα λήξης πρέπει να είναι μετά την έναρξη.");
        if (day.isBefore(LocalDate.now())) throw bad("Δεν μπορείτε να επιλέξετε περασμένη ημερομηνία.");
        checkWeekday(day);
        if (start.isBefore(OPEN) || end.isAfter(CLOSE)) throw bad("Το ωράριο του κτηνιατρείου είναι 09:00–17:00.");
        // Same overlap formula as for appointments: newStart < existingEnd AND existingStart < newEnd.
        boolean overlaps = availability.findByDay(day).stream()
                .anyMatch(a -> start.isBefore(a.endTime) && a.startTime.isBefore(end));
        if (overlaps) throw conflict("Αυτό το διάστημα επικαλύπτεται με υπάρχουσα διαθεσιμότητα.");
        VetAvailability a = new VetAvailability();
        a.day = day;
        a.startTime = start;
        a.endTime = end;
        return availability.save(a);
    }

    public void deleteAvailability(Long id) {
        if (!availability.existsById(id)) throw notFound("Η διαθεσιμότητα δεν βρέθηκε.");
        availability.deleteById(id);
    }

    public Visit addVisit(Long petId, LocalDate day, String notes, String treatment) {
        need(petId, day);
        Visit v = new Visit();
        v.pet = pet(petId);
        v.day = day;
        v.notes = notes;
        v.treatment = treatment;
        return visits.save(v);
    }

    public Vaccine addVaccine(Long petId, String name, LocalDate day) {
        need(petId, name, day);
        Vaccine v = new Vaccine();
        v.pet = pet(petId);
        v.name = name.trim();
        v.day = day;
        return vaccines.save(v);
    }

    // findById returns an Optional (a value that may be missing). orElseThrow turns "missing" into a 404.
    private Pet pet(Long id) {
        return pets.findById(id).orElseThrow(() -> notFound("Το κατοικίδιο δεν βρέθηκε."));
    }

    // The vet is closed on Saturday and Sunday, so those days are rejected with 400.
    private static void checkWeekday(LocalDate day) {
        DayOfWeek d = day.getDayOfWeek();
        if (d == DayOfWeek.SATURDAY || d == DayOfWeek.SUNDAY) {
            throw bad("Το κτηνιατρείο λειτουργεί μόνο Δευτέρα έως Παρασκευή, 09:00–17:00.");
        }
    }

    /**
     * Generic "required field" check. Object... accepts any number of values of any type.
     * A value is invalid if it is null, or if it is a String that is empty or only spaces.
     * ("v instanceof String s" tests the type and gives the name s in one step.)
     */
    private static void need(Object... values) {
        for (Object v : values) {
            if (v == null || (v instanceof String s && s.isBlank())) throw bad("Συμπληρώστε όλα τα απαιτούμενα πεδία.");
        }
    }

    // Helpers that build the HTTP errors. They only RETURN the exception; the caller writes
    // "throw bad(...)". Spring catches a ResponseStatusException and sends that status code and
    // message to the browser: 400 = invalid input, 404 = not found, 409 = conflict with existing data.
    private static ResponseStatusException bad(String m) { return new ResponseStatusException(HttpStatus.BAD_REQUEST, m); }
    private static ResponseStatusException notFound(String m) { return new ResponseStatusException(HttpStatus.NOT_FOUND, m); }
    private static ResponseStatusException conflict(String m) { return new ResponseStatusException(HttpStatus.CONFLICT, m); }
}
