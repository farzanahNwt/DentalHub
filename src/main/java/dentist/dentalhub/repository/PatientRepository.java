package dentist.dentalhub.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import dentist.dentalhub.model.Patient;

// PatientRepository handles database operations for the Patient entity
// This allows CRUD operations and finding patients by email

@Repository
public interface PatientRepository extends JpaRepository<Patient, Long> {

    // Find a patient by their email address.
    boolean existsByEmail(String email);

    
}