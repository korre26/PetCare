package gr.hua.petcare;

import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDate;
import java.util.List;

public interface AppointmentRepository extends JpaRepository<Appointment, Long> {
    List<Appointment> findByDay(LocalDate day);
    void deleteByPetId(Long petId);
}
