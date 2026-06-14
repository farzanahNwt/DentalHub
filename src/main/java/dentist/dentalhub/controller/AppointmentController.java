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

    // Matches booking.html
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

    // FIXED: Changed from "history" to match "appointment-history" in your templates folder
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

    // Matches appointment-details.html (If you create it later for your task list)
    @GetMapping("/details")
    public String viewDetails(@RequestParam("id") Long appointmentId, Model model) {
        appointmentService.getAppointmentDetails(appointmentId).ifPresent(appt -> model.addAttribute("appointment", appt));
        return "appointment-details";
    }

    @PostMapping("/cancel")
    public String cancel(@RequestParam("id") Long appointmentId, @RequestParam("patientId") Long patientId) {
        appointmentService.cancelAppointment(appointmentId);
        return "redirect:/appointments/history?patientId=" + patientId;
    }
}