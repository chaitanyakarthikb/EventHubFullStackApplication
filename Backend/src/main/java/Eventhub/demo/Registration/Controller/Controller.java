package Eventhub.demo.Registration.Controller;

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

    @GetMapping()
    public ResponseEntity<Map<String,Object>> viewRegistrations(){
        log.info("Received request to view registrations");
        List<RegistrationDTO>registrations = registrationService.viewRegistrations();
        HashMap<String,Object>response = new HashMap<>();
        response.put("apiStatus","success");
        response.put("registrations",registrations);
        return new ResponseEntity<>(response,HttpStatusCode.valueOf(200));
    }


}
