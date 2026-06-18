package dentist.dentalhub.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;

import dentist.dentalhub.model.Appointment;
import dentist.dentalhub.model.Dentist;
import dentist.dentalhub.repository.AppointmentRepository;
import dentist.dentalhub.repository.DentistRepository;
import dentist.dentalhub.repository.PatientRepository;
import jakarta.servlet.http.HttpSession;

@Controller
public class AppointmentController {

    @Autowired
    private DentistRepository dentistRepository;

    @Autowired
    private PatientRepository patientRepository;

    @Autowired
    private AppointmentRepository appointmentRepository;

    @GetMapping("/appointments/book")
    public String showBookingForm(Model model) {
        Appointment appointment = new Appointment();
        appointment.setDentist(new Dentist());
        model.addAttribute("appointment", appointment);
        return "booking";
    }

    @PostMapping("/appointments/book")
    public String bookAppointment(@ModelAttribute("appointment") Appointment appointment,
                                  HttpSession session,
                                  Model model) {

        String patientEmail = (String) session.getAttribute("patientEmail");

        // // The line below unwraps the Optional to get the Patient object
        // Patient currentPatient = patientRepository.findByEmail(patientEmail)
        //         .orElseThrow(() -> new RuntimeException("Patient not found"));

        // appointment.setPatient(currentPatient);
        // appointment.setStatus("PENDING");

        if (!dentistRepository.existsById(appointment.getDentist().getDentistId())) {
            model.addAttribute("errorMessage", "Dentist ID not found.");
            return "booking";
        }

        appointmentRepository.save(appointment);

        return "redirect:/patients/dashboard";
    }
}