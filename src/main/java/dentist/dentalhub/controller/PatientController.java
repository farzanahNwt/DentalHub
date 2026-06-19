package dentist.dentalhub.controller;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import dentist.dentalhub.model.Appointment;
import dentist.dentalhub.model.Patient;
import dentist.dentalhub.service.AppointmentService;
import dentist.dentalhub.service.PatientService;
import jakarta.servlet.http.HttpSession;

/**
 * Controller to handle Patient module: registration, login, dashboard, profile, appointments, and password management.
 */
@Controller
@RequestMapping("/patients")
public class PatientController {

    private final PatientService patientService;
    private final AppointmentService appointmentService;

    public PatientController(PatientService patientService, AppointmentService appointmentService) {
        this.patientService = patientService;
        this.appointmentService = appointmentService;
    }

    // --------------------- REGISTER ---------------------
    @GetMapping("/register")
    public String showRegisterForm(Model model) {
        model.addAttribute("patient", new Patient());
        return "register";
    }

    @PostMapping("/register")
    public String registerPatient(@ModelAttribute Patient patient, Model model) {
        if (patientService.emailExists(patient.getEmail())) {
            model.addAttribute("error", "Email already registered");
            return "register";
        }
        patientService.save(patient);
        model.addAttribute("success", "Registration successful. Please login.");
        return "login";
    }

    // --------------------- LOGIN ---------------------
    @GetMapping("/login")
    public String showLoginForm(Model model) {
        model.addAttribute("patient", new Patient());
        return "login";
    }

    @PostMapping("/login")
    public String loginPatient(@RequestParam String email,
                               @RequestParam String password,
                               HttpSession session,
                               Model model) {
        Optional<Patient> patientOpt = PatientService.login(email, password);
        if (patientOpt.isPresent()) {
            Patient patient = patientOpt.get();
            session.setAttribute("loggedInPatient", patient);
            session.setAttribute("role", "PATIENT");
            return "redirect:/patients/dashboard";
        }
        model.addAttribute("error", "Invalid email or password.");
        return "login";
    }

    // --------------------- DASHBOARD ---------------------
    @GetMapping("/dashboard")
    public String patientDashboard(HttpSession session, Model model) {
        Patient patient = (Patient) session.getAttribute("loggedInPatient");
        if (patient == null) return "redirect:/patients/login";

        model.addAttribute("patient", patient);

        List<Appointment> appointments = appointmentService.getAppointmentsByPatient(patient);
        model.addAttribute("appointments", appointments);

        long upcomingCount = appointments.stream()
                .filter(a -> "CONFIRMED".equalsIgnoreCase(a.getStatus()) ||
                        "PENDING".equalsIgnoreCase(a.getStatus()))
                .count();

        long completedCount = appointments.stream()
                .filter(a -> "COMPLETED".equalsIgnoreCase(a.getStatus()))
                .count();

        model.addAttribute("upcomingCount", upcomingCount);
        model.addAttribute("completedCount", completedCount);

        return "patient-dashboard";
    }

    // --------------------- APPOINTMENTS ---------------------
    @GetMapping("/appointments")
    public String patientAppointments(HttpSession session, Model model) {
        Patient patient = (Patient) session.getAttribute("loggedInPatient");
        if (patient == null) return "redirect:/patients/login";

        model.addAttribute("patient", patient);
        List<Appointment> appointments = appointmentService.getAppointmentsByPatient(patient);
        model.addAttribute("appointments", appointments);
        model.addAttribute("appointment", new Appointment());

        return "booking";
    }

    @PostMapping("/appointments/book")
    public String processBookingForm(@ModelAttribute("appointment") Appointment appointment,
                                     HttpSession session) {
        Patient patient = (Patient) session.getAttribute("loggedInPatient");
        if (patient == null) return "redirect:/patients/login";

        appointment.setPatient(patient);
        appointment.setStatus("PENDING");

        appointmentService.saveAppointment(appointment);

        return "redirect:/patients/dashboard";
    }

    // --------------------- PROFILE ---------------------
    @GetMapping("/profile")
    public String patientProfile(HttpSession session, Model model) {
        Patient patient = (Patient) session.getAttribute("loggedInPatient");
        if (patient == null) return "redirect:/patients/login";

        model.addAttribute("patient", patient);
        List<Appointment> appointments = appointmentService.getAppointmentsByPatient(patient);
        model.addAttribute("appointments", appointments);

        long upcomingCount = appointments.stream()
                .filter(a -> "CONFIRMED".equalsIgnoreCase(a.getStatus()) ||
                        "PENDING".equalsIgnoreCase(a.getStatus()))
                .count();

        long completedCount = appointments.stream()
                .filter(a -> "COMPLETED".equalsIgnoreCase(a.getStatus()))
                .count();

        model.addAttribute("upcomingCount", upcomingCount);
        model.addAttribute("completedCount", completedCount);

        return "patient-profile";
    }

    @PostMapping("/profile")
    public String updatePatientProfile(@ModelAttribute Patient updatedPatient,
                                       HttpSession session,
                                       Model model) {
        Patient patient = (Patient) session.getAttribute("loggedInPatient");
        if (patient == null) return "redirect:/patients/login";

        patient.setFullName(updatedPatient.getFullName());
        patient.setEmail(updatedPatient.getEmail());
        patient.setPhoneNumber(updatedPatient.getPhoneNumber());
        patient.setPassword(updatedPatient.getPassword());

        patientService.save(patient);
        session.setAttribute("loggedInPatient", patient);

        return patientProfile(session, model); // reuse profile method to reload data
    }

    // --------------------- CHANGE PASSWORD ---------------------
    @PostMapping("/change-password")
    public String changePassword(@RequestParam String currentPassword,
                                 @RequestParam String newPassword,
                                 @RequestParam String confirmPassword,
                                 HttpSession session,
                                 Model model) {
        Patient patient = (Patient) session.getAttribute("loggedInPatient");
        if (patient == null) return "redirect:/patients/login";

        List<Appointment> appointments = appointmentService.getAppointmentsByPatient(patient);
        model.addAttribute("appointments", appointments);
        model.addAttribute("upcomingCount", appointments.stream()
                .filter(a -> "CONFIRMED".equalsIgnoreCase(a.getStatus()) ||
                        "PENDING".equalsIgnoreCase(a.getStatus()))
                .count());
        model.addAttribute("completedCount", appointments.stream()
                .filter(a -> "COMPLETED".equalsIgnoreCase(a.getStatus()))
                .count());
        model.addAttribute("patient", patient);

        if (!patient.getPassword().equals(currentPassword)) {
            model.addAttribute("error", "Current password is incorrect");
            return "patient-profile";
        }
        if (!newPassword.equals(confirmPassword)) {
            model.addAttribute("error", "New passwords do not match");
            return "patient-profile";
        }

        patient.setPassword(newPassword);
        patientService.save(patient);
        session.setAttribute("loggedInPatient", patient);
        model.addAttribute("success", "Password updated successfully");

        return "patient-profile";
    }

    // --------------------- LOGOUT ---------------------
    @GetMapping("/logout")
    public String logoutPatient(HttpSession session) {
        session.invalidate();
        return "redirect:/patients/login";
    }
}