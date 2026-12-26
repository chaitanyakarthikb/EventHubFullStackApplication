package Eventhub.demo.Event.Utils;
import Eventhub.demo.Common.Exception.BadRequestException;
import Eventhub.demo.Common.Exception.EventNotFoundException;
import Eventhub.demo.Event.Entity.Event;
import Eventhub.demo.Event.Repository.EventRepository;
import Eventhub.demo.Registration.DTO.RegistrationStatusEnum;
import Eventhub.demo.Registration.Entity.Registration;
import Eventhub.demo.Registration.Repository.RegistrationRepository;
import Eventhub.demo.Registration.Utils.RegistrationUtils;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.List;
import java.util.UUID;


@Component
public class EventUtils {
    private final EventRepository eventRepository;
    private final RegistrationRepository registrationRepository;

    public EventUtils(EventRepository eventRepository, RegistrationRepository registrationRepository){
        this.eventRepository = eventRepository;
        this.registrationRepository = registrationRepository;
    }

    public boolean hasEventsByVenueId(UUID venueId){
        return eventRepository.existsByVenue_VenueId(venueId);
    }

    public Event findEventByEventId(UUID eventId){
        return eventRepository.findEventByEventId(eventId);
    }

    public void addRegistrationToEvent(UUID eventId, Registration registration){
        Event event = findEventByEventId(eventId);
        if (event == null){
            throw new EventNotFoundException("No event with the given event ID found : "+eventId);
        }

        List<Registration>registrations = event.getRegistrations();
        if(registrationRepository.findAllByEvent_EventIdAndRegistrationStatusNot(eventId, RegistrationStatusEnum.CANCELLED).size()>=event.getEventCapacity()){
            throw new BadRequestException("Event Capacity Exhausted for the event with ID : " + eventId);
        }
        registrations.add(registration);
    }

    public void validateTimings(String prevTime, String nxtTime){
        if(prevTime!=null && prevTime.isBlank()){
            throw new BadRequestException("Previous Time cannot be empty");
        }

        if (nxtTime!=null && nxtTime.isBlank()){
            throw new BadRequestException("Next Time cannot be empty");
        }
    }

    public void validateInstants(Instant prevInstant, Instant nxtInstant){
        if (prevInstant.isAfter(nxtInstant) || prevInstant.equals(nxtInstant)){
            throw new BadRequestException("Start Date cannot be equal to or after nextDate");
        }
    }
}