package Eventhub.demo.Registration.Service.impl;

import Eventhub.demo.Common.Exception.*;
import Eventhub.demo.Event.Entity.Event;
import Eventhub.demo.Config.AuthUtils;
import Eventhub.demo.Event.Utils.EventUtils;
import Eventhub.demo.Registration.DTO.RegistrationDTO;
import Eventhub.demo.Registration.DTO.RegistrationStatusEnum;
import Eventhub.demo.Registration.Entity.Registration;
import Eventhub.demo.Registration.Repository.RegistrationRepository;
import Eventhub.demo.Registration.Service.RegistrationService;
import Eventhub.demo.Registration.Utils.RegistrationUtils;
import jakarta.transaction.Transactional;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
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
    @Transactional
    public RegistrationDTO registerForEvent(UUID eventId) {
        Event event = eventUtils.findEventByEventId(eventId);
        if(event==null){
            throw new EventNotFoundException("No Event Found with the given EventId");
        }
        if (event.getDateAndTime().isBefore(java.time.Instant.now())){
            throw new BadRequestException("Event has already started or completed. Cannot register for the event");
        }
        if (registrationUtils.getAllActiveRegistrationsForAEvent(eventId).size() >= event.getEventCapacity()){
            throw new BadRequestException("Event reached full capacity. Cannot register for the event");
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
        UUID userId = AuthUtils.getCurrentUserId();
        List<Registration> registrations = registrationRepository.findAllByUser_UserId(userId);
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

    @Override
    public List<RegistrationDTO> viewRegistrationsByEventId(UUID eventId) {
        List<Registration> registrations =  registrationRepository.findAllByEvent_EventId(eventId);
        List<RegistrationDTO>registrationDTOS = new ArrayList<>();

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

    @Override
    public RegistrationDTO cancelRegistration(UUID registrationId) {
        Optional<Registration> registration = registrationUtils.findRegistrationByRegistrationId(registrationId);
        if (registration.isEmpty()){
            throw new RegistrationNotFoundException("No registration found with the given registration ID");
        }

        Registration registrationToCancel = registration.get();
        if (registrationToCancel.registrationStatus.toString().equalsIgnoreCase(RegistrationStatusEnum.CANCELLED.toString())){
            throw new BadRequestException("Registration is already cancelled");
        }

        UUID currUserId = AuthUtils.getCurrentUserId();
        if (currUserId == null){
            throw new UserNotAuthenticatedException("User not authenticated or logged in");
        }

        if (!registrationToCancel.getUser().getUserId().equals(AuthUtils.getCurrentUserId())){
            throw new BadRequestException("User not authorized to cancel this registration");
        }

        registrationToCancel.setRegistrationStatus(RegistrationStatusEnum.CANCELLED);
        registrationToCancel.setCancelledAt(java.time.Instant.now());
        registrationRepository.save(registrationToCancel);
        return RegistrationDTO.builder()
                .registrationId(registrationToCancel.getRegistrationID())
                .userId(registrationToCancel.getUser().getUserId())
                .eventId(registrationToCancel.getEvent().getEventId())
                .registeredAt(registrationToCancel.getRegisteredAt())
                .registrationStatus(registrationToCancel.getRegistrationStatus())
                .cancelledAt(registrationToCancel.getCancelledAt())
                .build();
    }
}
