package dentist.dentalhub.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestMapping;

import dentist.dentalhub.model.Appointment;
import dentist.dentalhub.model.Dentist;
import dentist.dentalhub.model.Patient;
import dentist.dentalhub.repository.AppointmentRepository;
import dentist.dentalhub.repository.DentistRepository;
import dentist.dentalhub.repository.PatientRepository;
import dentist.dentalhub.service.AppointmentService;

import jakarta.servlet.http.HttpSession;
import java.util.List;
import java.util.Optional;

@Controller
@RequestMapping("/appointments")
public class AppointmentController {

    @Autowired
    private DentistRepository dentistRepository;

    @Autowired
    private PatientRepository patientRepository;

    @Autowired
    private AppointmentRepository appointmentRepository;

    @Autowired
    private AppointmentService appointmentService;

    // Show booking form
    @GetMapping("/book")
    public String showBookingForm(Model model) {
        Appointment appointment = new Appointment();
        appointment.setDentist(new Dentist());
        model.addAttribute("appointment", appointment);
        return "booking";
    }

    // Handle booking submission
    @PostMapping("/book")
    public String bookAppointment(@ModelAttribute("appointment") Appointment appointment,
                                  @RequestParam("dentistId") Long dentistId,
                                  HttpSession session,
                                  Model model) {

        // Check logged-in patient
        Patient patient = (Patient) session.getAttribute("loggedInPatient");
        if (patient == null) return "redirect:/patients/login";

        // Map patient
        appointment.setPatient(patient);

        // Map dentist placeholder
        Dentist dentistPlaceholder = new Dentist();
        dentistPlaceholder.setDentistId(dentistId);
        appointment.setDentist(dentistPlaceholder);

        // Check dentist existence
        if (!dentistRepository.existsById(dentistId)) {
            model.addAttribute("errorMessage", "Dentist ID not found.");
            model.addAttribute("appointment", appointment);
            return "booking";
        }

        try {
            // Save appointment via service
            appointmentService.bookAppointment(appointment);
        } catch (Exception e) {
            model.addAttribute("errorMessage", "Error saving appointment. Please check Dentist ID.");
            model.addAttribute("appointment", appointment);
            return "booking";
        }

        appointmentRepository.save(appointment);
        return "redirect:/patients/dashboard";
    }

    // View patient appointment history
    @GetMapping("/history")
    public String viewHistory(HttpSession session, Model model) {
        Patient patient = (Patient) session.getAttribute("loggedInPatient");
        if (patient == null) return "redirect:/patients/login";

        List<Appointment> history = appointmentService.getAppointmentsByPatient(patient);
        model.addAttribute("history", history);
        model.addAttribute("patient", patient);
        return "appointment-history";
    }

    // View appointment details
    @GetMapping("/details")
    public String viewDetails(@RequestParam("id") Long appointmentId, Model model) {
        Optional<Appointment> appointmentOpt = appointmentService.getAppointmentDetails(appointmentId);
        appointmentOpt.ifPresent(appt -> model.addAttribute("appointment", appt));
        return "appointment-details";
    }

    // Cancel appointment
    @PostMapping("/cancel")
    public String cancel(@RequestParam("id") Long appointmentId, HttpSession session) {
        Patient patient = (Patient) session.getAttribute("loggedInPatient");
        if (patient == null) return "redirect:/patients/login";

        appointmentService.cancelAppointment(appointmentId);
        return "redirect:/appointments/history";
    }
}