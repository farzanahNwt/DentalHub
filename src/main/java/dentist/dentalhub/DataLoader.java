package dentist.dentalhub;

import dentist.dentalhub.model.Dentist;
import dentist.dentalhub.repository.DentistRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class DataLoader implements CommandLineRunner {

    private final DentistRepository dentistRepository;

    public DataLoader(DentistRepository dentistRepository) {
        this.dentistRepository = dentistRepository;
    }

    @Override
    public void run(String... args) throws Exception {
        // Only add dummy data if the database is empty
        if (dentistRepository.count() == 0) {
            Dentist d = new Dentist();
            d.setDentistId(502L); // Manually setting the ID as you requested
            d.setFirstName("John");
            d.setLastName("Smith");
            d.setEmail("john.smith@dentalhub.com");
            d.setPassword("password123");
            d.setSpecialization("Orthodontics");

            dentistRepository.save(d);
            System.out.println("Dummy dentist added: ID 502");
        }
    }
}