package dentist.dentalhub.repository;

import dentist.dentalhub.model.Appointment;
import dentist.dentalhub.model.Dentist;
import dentist.dentalhub.model.Patient;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface AppointmentRepository extends JpaRepository<Appointment, Long> {

    // ✅ Uses Patient object instead of patientId
    List<Appointment> findByPatientOrderByAppointmentDateDesc(Patient patient);

    // ✅ Uses Dentist object instead of dentistId
    List<Appointment> findByDentist(Dentist dentist);
}