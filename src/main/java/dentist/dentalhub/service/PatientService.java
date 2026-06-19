package dentist.dentalhub.service;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;

import dentist.dentalhub.model.Patient;
import dentist.dentalhub.repository.PatientRepository;

@Service
public class PatientService {

    private final PatientRepository patientRepository;

    public PatientService(PatientRepository patientRepository) {
        this.patientRepository = patientRepository;
    }

    // ------------------- SAVE / REGISTER -------------------
    public Patient save(Patient patient) {
        return patientRepository.save(patient);
    }

    // ------------------- GET PATIENT -------------------
    public List<Patient> getAllPatients() {
        return patientRepository.findAll();
    }

    public Patient getPatientById(Long id) {
        return patientRepository.findById(id).orElse(null);
    }

    public boolean existsById(Long id) {
        return patientRepository.existsById(id);
    }

    public boolean emailExists(String email) {
        return patientRepository.existsByEmail(email);
    }

    // ------------------- DELETE -------------------
    public void deleteById(Long id) {
        patientRepository.deleteById(id);
    }

    // ------------------- LOGIN -------------------
    /**
     * Authenticates a patient by email and password.
     * Returns Optional.empty() if login fails.
     */
    public static Optional<Patient> login(String email, String password) {
        return patientRepository.findByEmailAndPassword(email, password);
    }
}