package dentist.dentalhub.controller;

import dentist.dentalhub.model.Appointment;
import dentist.dentalhub.model.Patient;
import dentist.dentalhub.model.Dentist;
import dentist.dentalhub.service.AppointmentService;
import org.springframework.ui.Model;
import jakarta.servlet.http.HttpSession;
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
                                  @RequestParam("contactNumber") String contactNumber, // Maps from HTML form
                                  @RequestParam("email") String email,                 // Maps from HTML form
                                  HttpSession session,
                                  Model model) {
        Patient patient = (Patient) session.getAttribute("loggedInPatient");
        if (patient == null) return "redirect:/patients/login";

        // 1. Map session patient and update their contact details dynamic inputs
        // FIXED: Changed from setContactNumber to setPhoneNumber to match your Patient model!
        patient.setPhoneNumber(contactNumber);
        patient.setEmail(email);
        appointment.setPatient(patient);

        // 2. Map dentist placeholder
        Dentist dentistPlaceholder = new Dentist();
        dentistPlaceholder.setDentistId(dentistId);
        appointment.setDentist(dentistPlaceholder);

        try {
            // 3. Try saving to Oracle database
            appointmentService.bookAppointment(appointment);
        } catch (Exception e) {
            // 4. If ORA-02291 triggers, send an error message back to the UI
            model.addAttribute("errorMessage", "The Dentist ID '" + dentistId + "' does not exist. Please check your clinic directory.");
            model.addAttribute("appointment", appointment);
            return "booking"; // Reloads the page safely
        }

        return "redirect:/patients/dashboard";
    }

    // Matches "appointment-history" in your templates folder
    @GetMapping("/history")
    public String viewHistory(HttpSession session, Model model) {
        Patient patient = (Patient) session.getAttribute("loggedInPatient");
        if (patient == null) return "redirect:/patients/login";

        List<Appointment> history = appointmentService.getAppointmentsByPatient(patient);
        model.addAttribute("history", history);
        model.addAttribute("patient", patient);
        return "appointment-history";
    }

    // Matches appointment-details.html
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