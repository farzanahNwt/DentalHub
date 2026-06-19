package dentist.dentalhub.controller;

import java.time.LocalDate;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import dentist.dentalhub.model.Admin;
import dentist.dentalhub.model.Appointment;
import dentist.dentalhub.model.Dentist;
import dentist.dentalhub.model.Patient;
import dentist.dentalhub.repository.AdminRepository;
import dentist.dentalhub.repository.AppointmentRepository;
import dentist.dentalhub.repository.DentistRepository;
import dentist.dentalhub.repository.PatientRepository;
import jakarta.transaction.Transactional;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class AdminController {

    private final PatientRepository patientRepository;
    private final AdminRepository adminRepository;
    private final DentistRepository dentistRepository;
    private final AppointmentRepository appointmentRepository;

    // ─────────────────────────────────────────
    //  DASHBOARD
    // ─────────────────────────────────────────

    @GetMapping("/dashboard")
    public ResponseEntity<AdminDashboardDTO> getDashboard() {
        long totalPatients = patientRepository.count();
        long totalDentists = dentistRepository.count();

        long totalBookingsToday = appointmentRepository
                .findAll()
                .stream()
                .filter(a -> LocalDate.now().equals(a.getAppointmentDate()))
                .count();

        return ResponseEntity.ok(new AdminDashboardDTO(
                totalPatients,
                totalDentists,
                totalBookingsToday
        ));
    }

    // ─────────────────────────────────────────
    //  ADMIN CRUD
    // ─────────────────────────────────────────

    @GetMapping
    public ResponseEntity<List<Admin>> getAllAdmins() {
        return ResponseEntity.ok(adminRepository.findAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Admin> getAdminById(@PathVariable Long id) {
        Admin admin = adminRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Admin not found: " + id));
        return ResponseEntity.ok(admin);
    }

    @PostMapping
    public ResponseEntity<Admin> createAdmin(@Valid @RequestBody Admin admin) {
        if (adminRepository.existsByEmail(admin.getEmail())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Email already registered: " + admin.getEmail());
        }
        if (admin.getRole()   == null) admin.setRole(Admin.AdminRole.ADMIN);
        if (admin.getStatus() == null) admin.setStatus(Admin.AdminStatus.ACTIVE);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(adminRepository.save(admin));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Admin> updateAdmin(@PathVariable Long id,
                                              @Valid @RequestBody Admin updated) {
        Admin existing = adminRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Admin not found: " + id));

        existing.setFirstName(updated.getFirstName());
        existing.setLastName(updated.getLastName());
        existing.setEmail(updated.getEmail());
        existing.setPhone(updated.getPhone());
        existing.setRole(updated.getRole());
        existing.setStatus(updated.getStatus());

        return ResponseEntity.ok(adminRepository.save(existing));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteAdmin(@PathVariable Long id) {
        if (!adminRepository.existsById(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND,
                    "Admin not found: " + id);
        }
        adminRepository.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<Admin> updateAdminStatus(@PathVariable Long id,
                                                    @RequestParam Admin.AdminStatus status) {
        Admin admin = adminRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Admin not found: " + id));
        admin.setStatus(status);
        return ResponseEntity.ok(adminRepository.save(admin));
    }

    // ─────────────────────────────────────────
    //  PATIENT MANAGEMENT
    // ─────────────────────────────────────────

    @GetMapping("/patients")
    public ResponseEntity<List<Patient>> getAllPatients() {
        return ResponseEntity.ok(patientRepository.findAll());
    }

    @PostMapping("/patients")
    public ResponseEntity<Patient> addPatient(@Valid @RequestBody Patient patient) {
        if (patientRepository.existsByEmail(patient.getEmail())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Email already registered: " + patient.getEmail());
        }
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(patientRepository.save(patient));
    }

    @DeleteMapping("/patients/{id}")
    public ResponseEntity<Void> removePatient(@PathVariable Long id) {
        if (!patientRepository.existsById(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND,
                    "Patient not found: " + id);
        }
        patientRepository.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    // ─────────────────────────────────────────
    //  DENTIST MANAGEMENT
    // ─────────────────────────────────────────

    @GetMapping("/dentists")
    public ResponseEntity<List<Dentist>> getAllDentists() {
        return ResponseEntity.ok(dentistRepository.findAll());
    }

    @PostMapping("/dentists")
    public ResponseEntity<Dentist> addDentist(@RequestBody Dentist dentist) {
        if (dentistRepository.existsByEmail(dentist.getEmail())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Email already registered: " + dentist.getEmail());
        }
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(dentistRepository.save(dentist));
    }

    @DeleteMapping("/dentists/{id}")
    public ResponseEntity<Void> removeDentist(@PathVariable Long id) {
        if (!dentistRepository.existsById(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND,
                    "Dentist not found: " + id);
        }
        dentistRepository.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/dentists/{id}/status")
    public ResponseEntity<Dentist> updateDentistStatus(
            @PathVariable Long id,
            @RequestParam Dentist.DentistStatus status) {

        Dentist dentist = dentistRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Dentist not found: " + id));
        dentist.setActive(status == Dentist.DentistStatus.ACTIVE);
        return ResponseEntity.ok(dentistRepository.save(dentist));
    }

    // ─────────────────────────────────────────
    //  BOOKING OVERVIEW
    // ─────────────────────────────────────────

    @Transactional
    @GetMapping("/bookings")
    public ResponseEntity<List<Appointment>> getAllBookings() {
        return ResponseEntity.ok(appointmentRepository.findAll());
    }

    @Transactional
    @PutMapping("/bookings/{id}/cancel")
    public ResponseEntity<Void> cancelBooking(@PathVariable Long id) {
        Appointment appt = appointmentRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Booking not found: " + id));
        appt.setStatus("CANCELLED");
        appointmentRepository.save(appt);
        return ResponseEntity.noContent().build();
    }

    // ─────────────────────────────────────────
    //  INNER DTO
    // ─────────────────────────────────────────

    public record AdminDashboardDTO(
            long totalPatients,
            long totalDentists,
            long totalBookings
    ) {}
}