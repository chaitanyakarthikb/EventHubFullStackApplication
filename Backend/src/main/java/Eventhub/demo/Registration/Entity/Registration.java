package Eventhub.demo.Registration.Entity;

import Eventhub.demo.Event.Entity.Event;
import Eventhub.demo.Registration.DTO.RegistrationStatusEnum;
import Eventhub.demo.User.Entity.User;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;
import java.util.UUID;

@Entity
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Table(
        name = "registration",
        uniqueConstraints = {@UniqueConstraint(
                columnNames = {"userId", "eventId"}
        )}
)
public class Registration {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    public UUID registrationID;
    @ManyToOne
    @JoinColumn(name = "userId")
    private User user;
    @ManyToOne
    @JoinColumn(name = "eventId")
    @JsonIgnore
    @ToString.Exclude
    private Event event;
    @Enumerated(EnumType.STRING)
    public RegistrationStatusEnum registrationStatus;
    public Instant registeredAt;
    public Instant cancelledAt;
}
