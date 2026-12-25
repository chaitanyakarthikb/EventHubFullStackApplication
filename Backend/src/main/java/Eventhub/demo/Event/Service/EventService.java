package Eventhub.demo.Event.Service;

import Eventhub.demo.Event.DTO.EventReqDTO;
import Eventhub.demo.Event.Entity.Event;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public interface EventService {
    Event createEvent(EventReqDTO eventReqDTO);
    Event getEventById(UUID eventId);
    List<Event> getAllEvents();
    Event deleteEvent(UUID eventId);
    Event updateEvent(UUID eventId, EventReqDTO eventReqDTO);
    Page<Event> getUpcomingEvents(Pageable page);
    Page<Event> getEventsWithinTime(Pageable page, Instant prev, Instant nxt);
    Page<Event> getEventsKeyword(String keyword, Pageable pageable);
}
