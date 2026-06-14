package dentist.dentalhub.repository;

import dentist.dentalhub.model.Patient;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface PatientRepository extends JpaRepository<Patient, Long> {

    /** Find a patient by their email address — used for login. */
    Optional<Patient> findByEmail(String email);

    /** Check if an email already exists — used during registration. */
    boolean existsByEmail(String email);
}