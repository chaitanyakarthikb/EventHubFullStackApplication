package Eventhub.demo.Registration.Controller;

import Eventhub.demo.Config.AuthUtils;
import Eventhub.demo.Registration.DTO.RegistrationDTO;
import Eventhub.demo.Registration.Entity.Registration;
import Eventhub.demo.Registration.Service.RegistrationService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Slf4j
@RestController
@RequestMapping("/api/v1/registrations")
public class Controller {
//    register event
//    view registrations
//    cancel registration
    private final RegistrationService registrationService;

    Controller(RegistrationService registrationService){
        this.registrationService = registrationService;
    }

    @PostMapping("/register/{eventId}")
    public ResponseEntity<Map<String,Object>> registerForEvent(@PathVariable UUID eventId){
        log.info("Received request to register for event.");
        RegistrationDTO registration = registrationService.registerForEvent(eventId);
        Map<String, Object> map = new HashMap<>();
        map.put("apiStatus","success");
        map.put("registration", registration);
        return new ResponseEntity<>(map,HttpStatusCode.valueOf(201));
    }

    @GetMapping("/myregistrations")
    public ResponseEntity<Map<String,Object>> viewRegistrations(){
        log.info("Received request to view registrations");
        List<RegistrationDTO>registrations = registrationService.viewRegistrations();
        HashMap<String,Object>response = new HashMap<>();
        response.put("apiStatus","success");
        response.put("registrations",registrations);
        return new ResponseEntity<>(response,HttpStatusCode.valueOf(200));
    }

    @GetMapping("/event/{eventId}")
    public ResponseEntity<Map<String,Object>> getRegistrationsByEventId(@PathVariable("eventId") UUID eventId){
//        ============================THIS ENDPOINT IS ONLY ACCESSIBLE BY ADMINS========================
        log.info("Received ADMIN-ONLY request to get registrations by eventId: {}",eventId);
        List<RegistrationDTO>registrationsByEventId = registrationService.viewRegistrationsByEventId(eventId);
        HashMap<String,Object>response = new HashMap<>();
        response.put("apiStatus","success");
        response.put("registrations",registrationsByEventId);
        return new ResponseEntity<>(response,HttpStatusCode.valueOf(200));
    }


    @PostMapping("/cancel/{registrationId}")
    public ResponseEntity<Map<String,Object>> cancelRegistration(@PathVariable("registrationId") UUID registrationId){
        log.info("Received request to cancel registration with ID: {}",registrationId);
        RegistrationDTO canceledRegistration = registrationService.cancelRegistration(registrationId);
        HashMap<String,Object>response = new HashMap<>();
        response.put("apiStatus","success");
        response.put("canceledRegistration",canceledRegistration);
        return new ResponseEntity<>(response,HttpStatusCode.valueOf(200));
    }


}
