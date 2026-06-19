package dentist.dentalhub.service;

import dentist.dentalhub.model.Appointment;
import dentist.dentalhub.model.Patient;
import dentist.dentalhub.repository.AppointmentRepository;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Optional;

@Service
public class AppointmentService {

    private final AppointmentRepository appointmentRepository;

    public AppointmentService(AppointmentRepository appointmentRepository) {
        this.appointmentRepository = appointmentRepository;
    }

    public List<Appointment> getAppointmentsByPatient(Patient patient) {
        return appointmentRepository.findByPatient(patient);
    }

    public void saveAppointment(Appointment appointment) {
        appointmentRepository.save(appointment);
    }

    // Handle what AppointmentController line 43 is calling
    public void bookAppointment(Appointment appointment) {
        appointmentRepository.save(appointment);
    }

    // 🔥 FIXED: Now returns Optional<Appointment> so AppointmentController line 64 can use .ifPresent()
    public Optional<Appointment> getAppointmentDetails(Long id) {
        return appointmentRepository.findById(id);
    }

    // Cancel/Delete logic for AppointmentController line 70
    public void cancelAppointment(Long id) {
        appointmentRepository.deleteById(id);
    }
}