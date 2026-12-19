package Eventhub.demo.Registration.Service.impl;

import Eventhub.demo.Common.Exception.BadRequestException;
import Eventhub.demo.Common.Exception.EventNotFoundException;
import Eventhub.demo.Common.Exception.UserNotAuthenticatedException;
import Eventhub.demo.Event.Entity.Event;
import Eventhub.demo.Config.AuthUtils;
import Eventhub.demo.Event.Utils.EventUtils;
import Eventhub.demo.Registration.DTO.RegistrationDTO;
import Eventhub.demo.Registration.Entity.Registration;
import Eventhub.demo.Registration.Repository.RegistrationRepository;
import Eventhub.demo.Registration.Service.RegistrationService;
import Eventhub.demo.Registration.Utils.RegistrationUtils;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
public class RegistrationServiceImpl implements RegistrationService {
    private final EventUtils eventUtils;
    private final RegistrationUtils registrationUtils;
    private final RegistrationRepository registrationRepository;

    public RegistrationServiceImpl(EventUtils eventUtils, RegistrationUtils registrationUtils, RegistrationRepository registrationRepository){
        this.eventUtils = eventUtils;
        this.registrationUtils = registrationUtils;
        this.registrationRepository = registrationRepository;
    }

    @Override
    public RegistrationDTO registerForEvent(UUID eventId) {
        Event event = eventUtils.findEventByEventId(eventId);
        if(event==null){
            throw new EventNotFoundException("No Event Found with the given EventId");
        }
        if (!AuthUtils.isAuthenticated()){
            throw new UserNotAuthenticatedException("User not authenticated or logged in");
        }
        UUID userId = AuthUtils.getCurrentUserId();


        if (registrationUtils.findRegistrationByEventId(eventId,userId).isPresent()){
            throw new BadRequestException("User Already registered for this event");
        }

        Registration registration = registrationUtils.initiateRegistration(userId,eventId);
        return RegistrationDTO.builder()
                .registeredAt(registration.getRegisteredAt())
                .registrationStatus(registration.getRegistrationStatus())
                .cancelledAt(registration.getCancelledAt())
                .eventId(registration.getEvent().getEventId())
                .userId(registration.getUser().getUserId())
                .registrationId(registration.getRegistrationID())
                .build();
    }

    @Override
    public List<RegistrationDTO> viewRegistrations() {
        List<Registration> registrations= registrationRepository.findAll();
        List<RegistrationDTO> registrationDTOS = new ArrayList<>();

        for (Registration registration : registrations){
            RegistrationDTO registrationDTO = RegistrationDTO.builder()
                    .registrationId(registration.getRegistrationID())
                    .userId(registration.getUser().getUserId())
                    .eventId(registration.getEvent().getEventId())
                    .registeredAt(registration.getRegisteredAt())
                    .registrationStatus(registration.getRegistrationStatus())
                    .cancelledAt(registration.getCancelledAt())
                    .build();
            registrationDTOS.add(registrationDTO);
        }
        return registrationDTOS;
    }
}
