package dentist.dentalhub.controller;

import dentist.dentalhub.model.Appointment;
import dentist.dentalhub.model.Patient;
import dentist.dentalhub.service.AppointmentService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import jakarta.servlet.http.HttpSession;

import java.util.List;

@Controller
@RequestMapping("/appointments")
public class AppointmentController {

    private final AppointmentService appointmentService;

    public AppointmentController(AppointmentService appointmentService) {
        this.appointmentService = appointmentService;
    }

    // --------------------- BOOK FORM ---------------------

    @GetMapping("/book")
    public String showBookingForm(HttpSession session, Model model) {
        Patient patient = (Patient) session.getAttribute("loggedInPatient");
        if (patient == null) return "redirect:/patients/login";

        model.addAttribute("appointment", new Appointment());
        return "booking";
    }

    @PostMapping("/book")
    public String bookAppointment(@ModelAttribute("appointment") Appointment appointment,
                                  HttpSession session) {
        Patient patient = (Patient) session.getAttribute("loggedInPatient");
        if (patient == null) return "redirect:/patients/login";

        // ✅ Set patient from session instead of getPatientId()
        appointment.setPatient(patient);
        appointmentService.bookAppointment(appointment);

        return "redirect:/patients/dashboard";
    }

    // --------------------- HISTORY ---------------------

    @GetMapping("/history")
    public String viewHistory(HttpSession session, Model model) {
        Patient patient = (Patient) session.getAttribute("loggedInPatient");
        if (patient == null) return "redirect:/patients/login";

        // ✅ Use getAppointmentsByPatient() instead of getHistory(patientId)
        List<Appointment> history = appointmentService.getAppointmentsByPatient(patient);
        model.addAttribute("history", history);
        model.addAttribute("patient", patient);
        return "appointment-history";
    }
}