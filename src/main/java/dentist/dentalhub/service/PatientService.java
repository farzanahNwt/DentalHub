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
    public List<Patient> findAll() {
    return patientRepository.findAll();
}
 
public boolean existsById(Long id) {
    return patientRepository.existsById(id);
}
 
public void deleteById(Long id) {
    patientRepository.deleteById(id);
}
   public boolean emailExists(String email) {
        return patientRepository.existsByEmail(email);
    }

 
}