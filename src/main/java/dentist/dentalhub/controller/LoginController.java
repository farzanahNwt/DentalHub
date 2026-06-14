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
    public String processLogin(@RequestParam String email,
                               @RequestParam String password,
                               HttpSession session,
                               Model model) {

        // 1. Check Admin table
        Optional<Admin> admin = adminService.login(email, password);
        if (admin.isPresent()) {
            session.setAttribute("admin", admin.get());
            session.setAttribute("role", "ADMIN");
            return "redirect:/admin/dashboard";
        }

        // 2. Check Dentist table
        Optional<Dentist> dentist = dentistService.login(email, password);
        if (dentist.isPresent()) {
            session.setAttribute("dentist", dentist.get());
            session.setAttribute("role", "DENTIST");
            return "redirect:/dentist/dashboard";
        }

        // 3. Check Patient table
        Optional<Patient> patient = patientService.login(email, password);
        if (patient.isPresent()) {
            session.setAttribute("patient", patient.get());
            session.setAttribute("role", "PATIENT");
            return "redirect:/patient/dashboard";
        }

        // 4. No match found — return error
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