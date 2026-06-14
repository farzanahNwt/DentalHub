package dentist.dentalhub.service;

import dentist.dentalhub.model.Patient;
import dentist.dentalhub.repository.PatientRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class PatientService {

    @Autowired
    private PatientRepository patientRepository;

    // ── Authentication ───────────────────────────────────────

    /**
     * Validate patient login credentials.
     * Returns the Patient if email and password match, otherwise empty.
     */
    public Optional<Patient> login(String email, String password) {
        Optional<Patient> patient = patientRepository.findByEmail(email);
        if (patient.isPresent() && patient.get().getPassword().equals(password)) {
            return patient;
        }
        return Optional.empty();
    }

    // ── CRUD ─────────────────────────────────────────────────

    /** Return all patients. */
    public List<Patient> getAllPatients() {
        return patientRepository.findAll();
    }

    /** Return a single patient by ID. */
    public Optional<Patient> getPatientById(Long id) {
        return patientRepository.findById(id);
    }

    /** Save a new or updated patient record. */
    public Patient save(Patient patient) {
        return patientRepository.save(patient);
    }

    /** Delete a patient by ID. */
    public void delete(Long id) {
        patientRepository.deleteById(id);
    }

    /** Check if email is already taken (e.g., during registration). */
    public boolean emailExists(String email) {
        return patientRepository.existsByEmail(email);
    }
}