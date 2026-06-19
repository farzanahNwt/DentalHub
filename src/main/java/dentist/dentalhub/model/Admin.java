package dentist.dentalhub.model;

import dentist.dentalhub.model.Admin.AdminRole;
import dentist.dentalhub.model.Admin.AdminStatus;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.SequenceGenerator;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "ADMINS")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Admin {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "admin_seq")
    @SequenceGenerator(name = "admin_seq", sequenceName = "ADMIN_SEQ", allocationSize = 1)
    @Column(name = "ADMIN_ID")
    private Long id;

    @NotBlank
    @Column(name = "FIRST_NAME", nullable = false, length = 100)
    private String firstName;

    @NotBlank
    @Column(name = "LAST_NAME", nullable = false, length = 100)
    private String lastName;

    @Email
    @Column(name = "EMAIL", unique = true, nullable = false, length = 150)
    private String email;

    @NotBlank                                           // ── ADDED ──
    @Column(name = "PASSWORD", nullable = false)        //
    private String password;                            //

    @Column(name = "PHONE", length = 20)
    private String phone;

    @Enumerated(EnumType.STRING)
    @Column(name = "ROLE", length = 30)
    private AdminRole role;

    @Enumerated(EnumType.STRING)
    @Column(name = "STATUS", length = 20)
    private AdminStatus status;

    public enum AdminRole {
        SUPER_ADMIN,
        ADMIN,
        RECEPTIONIST
    }

    public enum AdminStatus {
        ACTIVE,
        INACTIVE
    }

    public String getFullName() {
        return firstName + " " + lastName;
    }
}