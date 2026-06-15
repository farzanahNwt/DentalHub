package dentist.dentalhub.controller;

import dentist.dentalhub.model.Admin;
import dentist.dentalhub.model.Dentist;
import dentist.dentalhub.model.Patient;
import dentist.dentalhub.service.AdminService;
import dentist.dentalhub.service.DentistService;
import dentist.dentalhub.service.PatientService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.Optional;

@Controller
public class LoginController {

    @Autowired
    private AdminService adminService;

    @Autowired
    private DentistService dentistService;

    @Autowired
    private PatientService patientService;

    // ── Show Login Page ──────────────────────────────────────

    @GetMapping("/login")
    public String showLogin() {
        return "login";
    }

    // ── Process Login ────────────────────────────────────────

    @PostMapping("/login")
    public String loginPatient(@RequestParam("email") String email,
                               @RequestParam("password") String password,
                               HttpSession session,
                               Model model) {

        // 1. Get the patient using your service
        Patient patient = patientService.login(email, password);

        // 2. Check if the login returned a valid patient
        if (patient != null) {
            session.setAttribute("loggedInPatient", patient);
            session.setAttribute("role", "PATIENT");
            return "redirect:/patients/dashboard"; // Redirect to your dashboard view
        }

        // 3. If login fails, return back to login page with an error
        model.addAttribute("error", "Invalid email or password.");
        return "login";
    }
    // ── Logout ───────────────────────────────────────────────

    @GetMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/login";
    }
}