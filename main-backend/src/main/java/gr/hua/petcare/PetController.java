package gr.hua.petcare;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api")
public class PetController {

    // Request bodies (JSON -> record). The controller only passes the values to the service;
    // all rules and validation live in PetCareService.
    public record PetReq(String name, String type, Integer age) { }
    public record VisitReq(Long petId, LocalDate day, String notes, String treatment) { }
    public record VaccineReq(Long petId, String name, LocalDate day) { }

    private final PetCareService service;

    public PetController(PetCareService service) { this.service = service; }

    @GetMapping("/pets")
    public List<Pet> pets() { return service.listPets(); }

    @PostMapping("/pets") @ResponseStatus(HttpStatus.CREATED)
    public Pet addPet(@RequestBody PetReq r) { return service.addPet(r.name(), r.type(), r.age()); }

    @DeleteMapping("/pets/{id}") @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deletePet(@PathVariable Long id) { service.deletePet(id); }

    @GetMapping("/visits")
    public List<Visit> visits() { return service.listVisits(); }

    @PostMapping("/visits") @ResponseStatus(HttpStatus.CREATED)
    public Visit addVisit(@RequestBody VisitReq r) { return service.addVisit(r.petId(), r.day(), r.notes(), r.treatment()); }

    @GetMapping("/vaccines")
    public List<Vaccine> vaccines() { return service.listVaccines(); }

    @PostMapping("/vaccines") @ResponseStatus(HttpStatus.CREATED)
    public Vaccine addVaccine(@RequestBody VaccineReq r) { return service.addVaccine(r.petId(), r.name(), r.day()); }
}
