package dentist.dentalhub.repository;

import dentist.dentalhub.model.Appointment;
import dentist.dentalhub.model.Patient;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface AppointmentRepository extends JpaRepository<Appointment, Long> {
    // This custom query method allows Spring Data JPA to automatically filter records by patient
    List<Appointment> findByPatient(Patient patient);
}