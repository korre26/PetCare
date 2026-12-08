package gr.hua.petcare;

import org.springframework.data.jpa.repository.JpaRepository;

public interface VisitRepository extends JpaRepository<Visit, Long> {
    void deleteByPetId(Long petId);
}
