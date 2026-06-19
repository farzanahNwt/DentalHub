package dentist.dentalhub.repository;

import dentist.dentalhub.model.Dentist;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository
public interface DentistRepository extends JpaRepository<Dentist, Long> {

    // Existing method
    Optional<Dentist> findByEmail(String email);

    // Add this new method signature!
    boolean existsByEmail(String email);

}