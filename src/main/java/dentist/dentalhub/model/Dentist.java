package dentist.dentalhub.model;

import jakarta.persistence.*;

@Entity
@Table(name = "DENTISTS", schema = "E228142") // Added the 'S' to match your CREATE TABLE dentists statement
public class Dentist {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "DENTIST_ID")
    private Long dentistId;

    @Column(name = "FIRST_NAME", nullable = false) // Matches SQL script
    private String firstName;

    @Column(name = "LAST_NAME", nullable = false)  // Matches SQL script
    private String lastName;

    @Column(name = "EMAIL", nullable = false, unique = true)
    private String email;

    @Column(name = "PASSWORD", nullable = false)
    private String password;

    @Column(name = "PHONE")                        // Changed from PHONE_NUMBER to match SQL script
    private String phone;

    @Column(name = "SPECIALIZATION")
    private String specialization;

    @Column(name = "WORKING_HOURS")                // Matches SQL script
    private String workingHours;

    // ── Constructors ────────────────────────────────────────
    public Dentist() {}

    // ── Getters & Setters ───────────────────────────────────
    public Long getDentistId() { return dentistId; }
    public void setDentistId(Long dentistId) { this.dentistId = dentistId; }

    public String getFirstName() { return firstName; }
    public void setFirstName(String firstName) { this.firstName = firstName; }

    public String getLastName() { return lastName; }
    public void setLastName(String lastName) { this.lastName = lastName; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public String getSpecialization() { return specialization; }
    public void setSpecialization(String specialization) { this.specialization = specialization; }

    public String getWorkingHours() { return workingHours; }
    public void setWorkingHours(String workingHours) { this.workingHours = workingHours; }
}
