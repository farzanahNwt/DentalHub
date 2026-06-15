package dentist.dentalhub.service;

import dentist.dentalhub.model.Patient;
import dentist.dentalhub.repository.PatientRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Service;

import java.util.List;

// PatientService handles the business logic for Patient entity.
// All interactions with the PatientRepository go through this service

@Service
public class PatientService {

    private final PatientRepository patientRepository;

    public PatientService(PatientRepository patientRepository) {
        this.patientRepository = patientRepository;
    }

    // 1. Add this for emailExists check
    public boolean emailExists(String email) {
        return patientRepository.existsByEmail(email);
    }

    // 2. Add/Ensure this for saving patients
    public Patient save(Patient patient) {
        return patientRepository.save(patient);
    }

    // 3. Add this for login logic
    public Patient login(String email, String password) {
        return patientRepository.findByEmail(email)
                // .filter works on the Optional, not the Patient
                .filter(p -> p.getPassword().equals(password))
                .orElse(null);
    }

    // ... keep your existing methods (getAllPatients, getPatientById, etc.)
}
