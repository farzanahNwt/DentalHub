package dentist.dentalhub.service;

import java.util.List;

import org.springframework.stereotype.Service;

import dentist.dentalhub.model.Patient;
import dentist.dentalhub.repository.PatientRepository;

@Service
public class PatientService {

    private final PatientRepository patientRepository;

    public PatientService(PatientRepository patientRepository) {
        this.patientRepository = patientRepository;
    }

    // ── Renamed to match controller calls ──────────────────

    public Patient save(Patient patient) {                      // was savePatient()
        return patientRepository.save(patient);
    }

    // public boolean emailExists(String email) {                  // was getPatientByEmail()
    //     return patientRepository.findByEmail(email) != null;
    // }

    // public Patient login(String email, String password) {       // was missing entirely
    //     Patient patient = patientRepository.findByEmail(email);
    //     if (patient != null && patient.getPassword().equals(password)) {
    //         return patient;
    //     }
    //     return null;
    // }

    // ── Unchanged methods ───────────────────────────────────

    public List<Patient> getAllPatients() {
        return patientRepository.findAll();
    }

    public Patient getPatientById(Long id) {
        return patientRepository.findById(id).orElse(null);
    }

    // public Patient getPatientByEmail(String email) {
    //     return patientRepository.findByEmail(email);
    // }

    public void deletePatientById(Long id) {
        patientRepository.deleteById(id);
    }
}