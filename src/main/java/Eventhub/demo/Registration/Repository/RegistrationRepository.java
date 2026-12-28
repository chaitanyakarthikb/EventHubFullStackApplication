package Eventhub.demo.Registration.Repository;

import Eventhub.demo.Registration.DTO.RegistrationStatusEnum;
import Eventhub.demo.Registration.Entity.Registration;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface RegistrationRepository extends JpaRepository<Registration, UUID> {
    Optional<Registration> findByUser_UserIdAndEvent_EventId(
            UUID userId,
            UUID eventId
    );

    List<Registration>findAllByEvent_EventId(UUID eventId);
    List<Registration>findAllByUser_UserId(UUID userId);
    Optional<Registration> findByRegistrationID(UUID registrationId);
    List<Registration> findAllByEvent_EventIdAndRegistrationStatusNot(
            UUID eventId,
            RegistrationStatusEnum status
    );

}
