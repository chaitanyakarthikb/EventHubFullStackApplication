package Eventhub.demo.User.Entity;

import Eventhub.demo.Registration.Entity.Registration;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.*;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;


@Entity
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "users")
@Builder
public class User {
    public enum UserRoles{
        ADMIN,
        USER
    }
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Setter(AccessLevel.NONE)
    private UUID userId;
    private String fullName;
    @Column(unique = true)
    private String email;
    private String passwordHash;
    @Enumerated(EnumType.STRING)
    private UserRoles role;
    private Instant createdAt;
    @OneToMany(mappedBy = "user")
    @JsonIgnore
    private List<Registration> registrations = new ArrayList<>();
}
