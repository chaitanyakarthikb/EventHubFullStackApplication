package Eventhub.demo.Registration.DTO;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import java.time.Instant;
import java.util.UUID;

@Builder
@Setter
@Getter
public class RegistrationDTO {
    private UUID registrationId;
    private UUID userId;
    private UUID eventId;
    private RegistrationStatusEnum registrationStatus;
    private Instant registeredAt;
    private Instant cancelledAt;
}
