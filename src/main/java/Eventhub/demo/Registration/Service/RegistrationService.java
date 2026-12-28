package Eventhub.demo.Registration.Service;

import Eventhub.demo.Registration.DTO.RegistrationDTO;
import Eventhub.demo.Registration.Entity.Registration;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

public interface RegistrationService {
    RegistrationDTO registerForEvent(UUID eventId);
    List<RegistrationDTO> viewRegistrations();
    List<RegistrationDTO> viewRegistrationsByEventId(UUID eventId);
    RegistrationDTO cancelRegistration(UUID registrationId);
}
