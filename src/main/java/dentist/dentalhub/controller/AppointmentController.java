package dentist.dentalhub.controller;

import dentist.dentalhub.model.Appointment;
import dentist.dentalhub.model.Patient;
import dentist.dentalhub.model.Dentist;
import dentist.dentalhub.service.AppointmentService;
import dentist.dentalhub.repository.DentistRepository;
import org.springframework.ui.Model;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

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
                                  @RequestParam("dentistId") Long dentistId,
                                  HttpSession session,
                                  org.springframework.ui.Model model) {
        Patient patient = (Patient) session.getAttribute("loggedInPatient");
        if (patient == null) return "redirect:/patients/login";

        // 1. Map session patient
        appointment.setPatient(patient);

        // 2. Map dentist placeholder
        Dentist dentistPlaceholder = new Dentist();
        dentistPlaceholder.setDentistId(dentistId);
        appointment.setDentist(dentistPlaceholder);

        try {
            // 3. Try saving to Oracle database
            appointmentService.bookAppointment(appointment);
        } catch (Exception e) {
            // 4. If ORA-02291 triggers (or any data issue), send an error message back to the UI
            model.addAttribute("errorMessage", "The Dentist ID '" + dentistId + "' does not exist. Please check your clinic directory.");
            model.addAttribute("appointment", appointment);
            return "booking"; // Reloads the page safely
        }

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
    public String cancel(@RequestParam("id") Long appointmentId, HttpSession session) {
        Patient patient = (Patient) session.getAttribute("loggedInPatient");
        if (patient == null) return "redirect:/patients/login";

        appointmentService.cancelAppointment(appointmentId);
        return "redirect:/appointments/history";
    }
}