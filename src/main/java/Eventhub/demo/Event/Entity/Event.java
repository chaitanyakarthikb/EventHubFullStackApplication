package Eventhub.demo.Event.Entity;

import Eventhub.demo.Registration.DTO.RegistrationDTO;
import Eventhub.demo.Registration.Entity.Registration;
import Eventhub.demo.Venue.Entity.Venue;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.*;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Getter
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Entity
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class Event {
    @EqualsAndHashCode.Include
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID eventId;
    @Setter
    @ManyToOne
    @JoinColumn(name = "venueId")
    @JsonIgnore
    @ToString.Exclude
    private Venue venue;
    @Setter
    private String eventName;
    @Setter
    private int eventCapacity;
    @Setter
    private Instant dateAndTime;

  @OneToMany(mappedBy = "event")
  @ToString.Exclude
  @JsonIgnore
  private List<Registration> registrations = new ArrayList<>();
}
