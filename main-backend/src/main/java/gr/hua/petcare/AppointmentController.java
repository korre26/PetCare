package gr.hua.petcare;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

@RestController
@RequestMapping("/api")
public class AppointmentController {

    // Request bodies: Jackson converts the JSON sent by script.js into these records.
    // A date such as "2026-12-04" becomes a LocalDate and "09:30" becomes a LocalTime.
    public record AppointmentReq(Long petId, LocalDate day, LocalTime startTime, String reason) { }
    public record StatusReq(String status) { }
    public record AvailabilityReq(LocalDate day, LocalTime startTime, LocalTime endTime) { }

    private final PetCareService service;

    public AppointmentController(PetCareService service) { this.service = service; }

    @GetMapping("/appointments")
    public List<Appointment> appointments() { return service.listAppointments(); }

    @PostMapping("/appointments") @ResponseStatus(HttpStatus.CREATED)
    public Appointment book(@RequestBody AppointmentReq r) {
        return service.book(r.petId(), r.day(), r.startTime(), r.reason());
    }

    // PATCH = change one field of an existing row (here only the status), unlike POST which creates a row.
    @PatchMapping("/appointments/{id}/status")
    public Appointment setStatus(@PathVariable Long id, @RequestBody StatusReq r) {
        return service.setStatus(id, r.status());
    }

    @DeleteMapping("/appointments/{id}") @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteAppointment(@PathVariable Long id) { service.deleteAppointment(id); }

    @GetMapping("/availability")
    public List<VetAvailability> availability() { return service.listAvailability(); }

    @PostMapping("/availability") @ResponseStatus(HttpStatus.CREATED)
    public VetAvailability addAvailability(@RequestBody AvailabilityReq r) {
        return service.addAvailability(r.day(), r.startTime(), r.endTime());
    }

    @DeleteMapping("/availability/{id}") @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteAvailability(@PathVariable Long id) { service.deleteAvailability(id); }
}
