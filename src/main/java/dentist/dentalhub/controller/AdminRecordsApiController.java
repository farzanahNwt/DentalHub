package dentist.dentalhub.controller;

import java.util.List;
import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import dentist.dentalhub.model.Dentist;
import dentist.dentalhub.model.Patient;
import dentist.dentalhub.service.DentistService;
import dentist.dentalhub.service.PatientService;

/**
 * REST API endpoints for the Admin frontend (admin-records.html).
 * All routes are under /api/admin/... or /api/patients/...
 *
 * These are separate from the Thymeleaf @Controller classes —
 * they return JSON, not rendered views.
 */
@RestController
@RequestMapping("/api")
public class AdminRecordsApiController {

    private final PatientService patientService;
    private final DentistService dentistService;

    public AdminRecordsApiController(PatientService patientService,
                                     DentistService dentistService) {
        this.patientService = patientService;
        this.dentistService = dentistService;
    }

    // ════════════════════════════════════════════════════════
    // PATIENTS
    // ════════════════════════════════════════════════════════

    /**
     * GET /api/patients
     * Returns all patients as JSON.
     * Frontend field names expected: patientId, fullName, email, phoneNumber
     */
    @GetMapping("/patients")
    public ResponseEntity<List<Patient>> getAllPatients() {
        return ResponseEntity.ok(patientService.findAll());
    }

    /**
     * POST /api/patients
     * Creates a new patient record.
     * Request body: { "fullName": "...", "email": "...", "phoneNumber": "..." }
     */
    @PostMapping("/patients")
    public ResponseEntity<?> createPatient(@RequestBody Patient patient) {
        Patient saved = patientService.save(patient);
        return ResponseEntity.ok(saved);
    }

    /**
     * DELETE /api/patients/{id}
     * Removes a patient by their ID.
     */
    @DeleteMapping("/patients/{id}")
    public ResponseEntity<?> deletePatient(@PathVariable Long id) {
        if (!patientService.existsById(id)) {
            return ResponseEntity
                .status(404)
                .body(Map.of("error", "Patient not found."));
        }
        patientService.deleteById(id);
        return ResponseEntity.ok(Map.of("message", "Patient removed."));
    }

    // ════════════════════════════════════════════════════════
    // DENTISTS
    // ════════════════════════════════════════════════════════

    /**
     * GET /api/admin/dentists
     * Returns all dentists as JSON.
     * Frontend field names expected: dentistId, fullName, email, phoneNumber, specialization
     */
    @GetMapping("/dentists")
    public ResponseEntity<List<Dentist>> getAllDentists() {
        return ResponseEntity.ok(dentistService.findAll());
    }

    /**
     * POST /api/admin/dentists
     * Creates a new dentist record.
     * Request body: { "fullName": "...", "email": "...", "phoneNumber": "...", "specialization": "..." }
     */
    @PostMapping("/dentists")
    public ResponseEntity<?> createDentist(@RequestBody Dentist dentist) {
        if (dentistService.emailExists(dentist.getEmail())) {
            return ResponseEntity
                .badRequest()
                .body(Map.of("error", "A dentist with this email already exists."));
        }
        Dentist saved = dentistService.save(dentist);
        return ResponseEntity.ok(saved);
    }

    /**
     * DELETE /api/admin/dentists/{id}
     * Removes a dentist by their ID.
     */
    @DeleteMapping("/dentists/{id}")
    public ResponseEntity<?> deleteDentist(@PathVariable Long id) {
        if (!dentistService.existsById(id)) {
            return ResponseEntity
                .status(404)
                .body(Map.of("error", "Dentist not found."));
        }
        dentistService.deleteById(id);
        return ResponseEntity.ok(Map.of("message", "Dentist removed."));
    }
}
