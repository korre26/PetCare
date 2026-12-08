package gr.hua.petcare;

import org.springframework.data.jpa.repository.JpaRepository;

public interface VaccineRepository extends JpaRepository<Vaccine, Long> {
    void deleteByPetId(Long petId);
}
