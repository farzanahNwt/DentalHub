package dentist.dentalhub.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import dentist.dentalhub.model.Patient;
import java.util.Optional;

@Repository
public interface PatientRepository extends JpaRepository<Patient, Long> {

    // Check if a patient with this email exists
    boolean existsByEmail(String email);

    // Find a patient by email and password for login
    Optional<Patient> findByEmailAndPassword(String email, String password);
}