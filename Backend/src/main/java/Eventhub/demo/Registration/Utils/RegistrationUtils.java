package Eventhub.demo.Registration.Utils;

import Eventhub.demo.Event.Entity.Event;
import Eventhub.demo.Event.Repository.EventRepository;
import Eventhub.demo.Event.Utils.EventUtils;
import Eventhub.demo.Registration.DTO.RegistrationStatusEnum;
import Eventhub.demo.Registration.Entity.Registration;
import Eventhub.demo.Registration.Repository.RegistrationRepository;
import Eventhub.demo.User.Entity.User;
import Eventhub.demo.User.Repository.UserRepository;
import Eventhub.demo.User.Utils.UserUtils;
import org.springframework.stereotype.Component;

import java.util.Date;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Component
public class RegistrationUtils {
    private final RegistrationRepository registrationRepository;
    private final UserUtils userUtils;
    private final EventUtils eventUtils;
    private final UserRepository userRepository;
    private final EventRepository eventRepository;

    public RegistrationUtils(RegistrationRepository registrationRepository, UserUtils userUtils, EventUtils eventUtils, UserRepository userRepository,EventRepository eventRepository){
        this.registrationRepository=registrationRepository;
        this.userUtils=userUtils;
        this.eventUtils=eventUtils;
        this.eventRepository=eventRepository;
        this.userRepository=userRepository;
    }

    public Registration initiateRegistration(UUID userId, UUID eventId){
        User user = userUtils.findUserByUserId(userId);
        Event event = eventUtils.findEventByEventId(eventId);
        Registration registration = new Registration();
        registration.setEvent(event);
        registration.setUser(user);
        registration.setRegisteredAt(new Date().toInstant());
        registration.setCancelledAt(null);
        registration.setRegistrationStatus(RegistrationStatusEnum.INITIATED);
        userUtils.addRegistrationToUser(userId,registration);
        eventUtils.addRegistrationToEvent(eventId,registration);
        registrationRepository.save(registration);
        userRepository.save(user);
        eventRepository.save(event);
        return registration;
    }

    public Optional<Registration> findRegistrationByEventId(UUID eventId, UUID userId){
        return registrationRepository.findByUser_UserIdAndEvent_EventId(userId,eventId);
    }

    public Optional<Registration> findRegistrationByRegistrationId(UUID registrationId){
        return registrationRepository.findByRegistrationID(registrationId);
    }

    public List<Registration> getAllActiveRegistrationsForAEvent(UUID eventId){
        return registrationRepository.findAllByEvent_EventIdAndRegistrationStatusNot(eventId,RegistrationStatusEnum.CANCELLED);
    }
}
