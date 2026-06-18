package dentist.dentalhub.controller;

import java.util.List;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import dentist.dentalhub.model.Appointment;
import dentist.dentalhub.model.Patient;
import dentist.dentalhub.service.AppointmentService;
import dentist.dentalhub.service.PatientService;
import jakarta.servlet.http.HttpSession;

/**
 * Controller to handle Patient module: registration, login, dashboard, and profile.
 */
@Controller
@RequestMapping("/patients")
public class PatientController {

    private final PatientService patientService;
    private final AppointmentService appointmentService;

    // Both services injected in constructor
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

    // @PostMapping("/register")
    // public String registerPatient(@ModelAttribute Patient patient, Model model) {
    //     if (patientService.emailExists(patient.getEmail())) {
    //         model.addAttribute("error", "Email already registered");
    //         return "register";
    //     }
    //     patientService.save(patient);
    //     model.addAttribute("success", "Registration successful. Please login.");
    //     return "login";
    // }

    // --------------------- LOGIN ---------------------

    @GetMapping("/login")
    public String showLoginForm(Model model) {
        model.addAttribute("patient", new Patient());
        return "login";
    }

    @PostMapping("/login")
    public String loginPatient(@RequestParam("email") String email,
                               @RequestParam("password") String password,
                               HttpSession session,
                               Model model) {
        // // 1. Delegate authentication to your PatientService
        // Optional<Patient> patient = patientService.login(email, password);

        // // 2. If a match is found, establish the session details
        // if (patient.isPresent()) {
        //     session.setAttribute("patient", patient.get());
        //     session.setAttribute("role", "PATIENT"); // Matches your central role strategy
        //     return "redirect:/patient/dashboard";
        // }

        // 3. Fallback error if credentials don't match
        model.addAttribute("error", "Invalid email or password.");
        return "login";

    }

    // --------------------- DASHBOARD ---------------------

    @GetMapping("/dashboard")
    public String patientDashboard(HttpSession session, Model model) {
        Patient patient = (Patient) session.getAttribute("loggedInPatient");
        if (patient == null) return "redirect:/patients/login";

        model.addAttribute("patient", patient);

        // Fetch appointments for this patient
        List<Appointment> appointments = appointmentService.getAppointmentsByPatient(patient);
        model.addAttribute("appointments", appointments);

        return "patient-dashboard";
    }

    // --------------------- APPOINTMENTS ---------------------

    /**
     * Handles rendering the "Book New Appointment" page view.
     */
    @GetMapping("/appointments")
    public String patientAppointments(HttpSession session, Model model) {
        Patient patient = (Patient) session.getAttribute("loggedInPatient");
        if (patient == null) return "redirect:/patients/login";

        model.addAttribute("patient", patient);

        // Pass appointments array to the booking view safely
        List<Appointment> appointments = appointmentService.getAppointmentsByPatient(patient);
        model.addAttribute("appointments", appointments);

        // Provide the empty form-backing object that booking.html binds to
        model.addAttribute("appointment", new Appointment());

        return "booking";
    }

    /**
     * Processes the booking form submission and saves the record.
     */
    @PostMapping("/appointments/book")
    public String processBookingForm(@ModelAttribute("appointment") Appointment appointment,
                                     HttpSession session) {
        Patient patient = (Patient) session.getAttribute("loggedInPatient");
        if (patient == null) return "redirect:/patients/login";

        // Automatically assign the logged-in patient entity to the appointment record
        appointment.setPatient(patient);

        // Assign initial status
        appointment.setStatus("PENDING");

        // Save into the database via service layer
        appointmentService.saveAppointment(appointment);

        // Send back to dashboard where they can see their updated schedule list
        return "redirect:/patients/dashboard";
    }

    // --------------------- PROFILE ---------------------

    @GetMapping("/profile")
    public String patientProfile(HttpSession session, Model model) {
        Patient patient = (Patient) session.getAttribute("loggedInPatient");
        if (patient == null) return "redirect:/patients/login";

        model.addAttribute("patient", patient);

        // Pass appointments and counts for the stats card
        List<Appointment> appointments = appointmentService.getAppointmentsByPatient(patient);
        model.addAttribute("appointments", appointments);

        long upcoming = appointments.stream()
                .filter(a -> "CONFIRMED".equalsIgnoreCase(a.getStatus()) ||
                        "PENDING".equalsIgnoreCase(a.getStatus()))
                .count();

        long completed = appointments.stream()
                .filter(a -> "COMPLETED".equalsIgnoreCase(a.getStatus()))
                .count();

        model.addAttribute("upcomingCount", upcoming);
        model.addAttribute("completedCount", completed);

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

        model.addAttribute("patient", patient);
        model.addAttribute("success", "Profile updated successfully");

        // Re-add appointments for the stats card
        List<Appointment> appointments = appointmentService.getAppointmentsByPatient(patient);
        model.addAttribute("appointments", appointments);

        long upcoming = appointments.stream()
                .filter(a -> "CONFIRMED".equalsIgnoreCase(a.getStatus()) ||
                        "PENDING".equalsIgnoreCase(a.getStatus()))
                .count();
        long completed = appointments.stream()
                .filter(a -> "COMPLETED".equalsIgnoreCase(a.getStatus()))
                .count();

        model.addAttribute("upcomingCount", upcoming);
        model.addAttribute("completedCount", completed);

        return "patient-profile";
    }

    // --------------------- CHANGE PASSWORD ---------------------

    @PostMapping("/change-password")
    public String changePassword(@RequestParam("currentPassword") String currentPassword,
                                 @RequestParam("newPassword") String newPassword,
                                 @RequestParam("confirmPassword") String confirmPassword,
                                 HttpSession session,
                                 Model model) {
        Patient patient = (Patient) session.getAttribute("loggedInPatient");
        if (patient == null) return "redirect:/patients/login";

        // Re-add required model attributes regardless of outcome
        List<Appointment> appointments = appointmentService.getAppointmentsByPatient(patient);
        model.addAttribute("appointments", appointments);
        model.addAttribute("upcomingCount", appointments.stream()
                .filter(a -> "CONFIRMED".equalsIgnoreCase(a.getStatus()) ||
                        "PENDING".equalsIgnoreCase(a.getStatus())).count());
        model.addAttribute("completedCount", appointments.stream()
                .filter(a -> "COMPLETED".equalsIgnoreCase(a.getStatus())).count());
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