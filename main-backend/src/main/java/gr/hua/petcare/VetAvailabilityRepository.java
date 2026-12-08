package gr.hua.petcare;

import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDate;
import java.util.List;

public interface VetAvailabilityRepository extends JpaRepository<VetAvailability, Long> {
    List<VetAvailability> findByDay(LocalDate day);
}
