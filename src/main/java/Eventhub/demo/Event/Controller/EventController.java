package Eventhub.demo.Event.Controller;

import Eventhub.demo.Event.DTO.EventReqDTO;
import Eventhub.demo.Event.DTO.PaginationParametersForUpcomingEvents;
import Eventhub.demo.Event.Entity.Event;
import Eventhub.demo.Event.Service.EventService;
import Eventhub.demo.Event.Utils.EventUtils;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;


import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.*;
@Slf4j
@RestController
@RequestMapping("/api/v1/events")
public class EventController {
    private final EventService eventService;
    private final EventUtils eventUtils;

    public EventController(EventService eventService, EventUtils eventUtils){
        this.eventService = eventService;
        this.eventUtils = eventUtils;
    }

    @PostMapping
    public ResponseEntity<Map<String,Object>> saveEvent(@Valid @RequestBody EventReqDTO eventReqDTO){
        log.info("Received request to create event. venueId={}, eventName={} " ,eventReqDTO.getVenueId(), eventReqDTO.getEventName());
        Map<String,Object> response = new HashMap<>();
        response.put("apiStatus","Success");
        response.put("event",eventService.createEvent(eventReqDTO));
        return new ResponseEntity<>(response,HttpStatusCode.valueOf(201));
    }

    @GetMapping("/{id}")
    public ResponseEntity<Map<String,Object>> findById(@PathVariable("id")UUID id){
        log.info("Received request to find event by ID. eventId={} " ,id);
        Event event = eventService.getEventById(id);
        Map<String,Object> response = new HashMap<>();
        response.put("apiStatus","Success");
        response.put("event",event);
        return new ResponseEntity<>(response,HttpStatusCode.valueOf(200));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String,Object>> deleteById(@PathVariable("id") UUID id){
        log.info("Received request to delete event by ID. eventId={} " ,id);
        Map<String,Object> response = new HashMap<>();
        response.put("apiStatus","Success");
        response.put("event",eventService.deleteEvent(id));
        return new ResponseEntity<>(response,HttpStatusCode.valueOf(200));
    }

    @GetMapping
    public ResponseEntity<Map<String, Object>> findAllEvents(@Valid PaginationParametersForUpcomingEvents paginationParametersForUpcomingEvents){
        log.info("Received request to find all events.");
        Map<String,Object> response = new HashMap<>();
        Pageable pageable = PageRequest.of(paginationParametersForUpcomingEvents.getPage(),paginationParametersForUpcomingEvents.getSize(),Sort.by(Sort.Direction.ASC,"dateAndTime"));
        Page<Event> events = eventService.getAllEvents(pageable);
        response.put("apiStatus","Success");
        response.put("events",events.getContent());
        response.put("currentPage",events.getPageable().getPageNumber());
        response.put("totalElements",events.getTotalElements());
        response.put("isLastPage",events.isLast());
        response.put("isFirstPage",events.isFirst());
        return new ResponseEntity<>(response,HttpStatusCode.valueOf(200));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Map<String,Object>> updateEvent(@PathVariable("id") UUID id,@Valid @RequestBody EventReqDTO eventReqDTO){
        log.info("Received request to update event. eventId={} " ,id);
        Map<String,Object> response = new HashMap<>();
        response.put("apiStatus","Success");
        response.put("event",eventService.updateEvent(id,eventReqDTO));
        return new ResponseEntity<>(response,HttpStatusCode.valueOf(200));
    }

    @GetMapping("/upcoming-events")
    public ResponseEntity<Map<String,Object>> getUpcomingEvents(@Valid @ModelAttribute PaginationParametersForUpcomingEvents paginationParametersForUpcomingEvents){
        HashMap<String, Object>response = new HashMap<>();
        int page = paginationParametersForUpcomingEvents.getPage();
        int size = paginationParametersForUpcomingEvents.getSize();
        log.info("Received request to get upcoming events. page={} , size={}",page,size);
        Pageable pages = PageRequest.of(page,size,Sort.by(Sort.Direction.ASC,"dateAndTime"));
        Page<Event> upcomingEvents = eventService.getUpcomingEvents(pages);
        response.put("apiStatus","success");
        response.put("upcomingEvents",upcomingEvents.getContent());
        response.put("currentPage",upcomingEvents.getPageable().getPageNumber());
        response.put("totalElements",upcomingEvents.getTotalElements());
        response.put("isLastPage",upcomingEvents.isLast());
        response.put("isFirstPage",upcomingEvents.isFirst());
        return new ResponseEntity<>(response,HttpStatusCode.valueOf(200));
    }

    @GetMapping("/eventsintimeperiod")
    public ResponseEntity<Map<String,Object>> getEventsWithinTimePeriod(@Valid @ModelAttribute PaginationParametersForUpcomingEvents paginationParametersForUpcomingEvents, @RequestParam String prevTime, @RequestParam String nxtTime){
        eventUtils.validateTimings(prevTime,nxtTime);

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd-MM-yyyy");
        LocalDate prevTimeLD = LocalDate.parse(prevTime,formatter);
        LocalDate nextTimeLD = LocalDate.parse(nxtTime,formatter);

        Instant prevInstant = prevTimeLD.atStartOfDay().atZone(ZoneOffset.UTC).toInstant();
        Instant nextInstant = nextTimeLD.atStartOfDay().atZone(ZoneOffset.UTC).toInstant();

        eventUtils.validateInstants(prevInstant,nextInstant);

        nextInstant = nextInstant.plus(1, ChronoUnit.DAYS);

        HashMap<String, Object>response = new HashMap<>();

        int page = paginationParametersForUpcomingEvents.getPage();
        int size = paginationParametersForUpcomingEvents.getSize();
        log.info("Received request to get events within timeperiod page={} , size={} , prevTime={} , nxtTime={}",page,size,prevInstant,nextInstant);
        Pageable pages = PageRequest.of(page,size,Sort.by(Sort.Direction.ASC,"dateAndTime"));
        Page<Event> upcomingEvents = eventService.getEventsWithinTime(pages,prevInstant,nextInstant);
        response.put("apiStatus","success");
        response.put("upcomingEvents",upcomingEvents.getContent());
        response.put("currentPage",upcomingEvents.getPageable().getPageNumber());
        response.put("totalElements",upcomingEvents.getTotalElements());
        response.put("isLastPage",upcomingEvents.isLast());
        response.put("isFirstPage",upcomingEvents.isFirst());
        return new ResponseEntity<>(response,HttpStatusCode.valueOf(200));
    }

    @GetMapping("/eventbyname")
    public ResponseEntity<Map<String,Object>> getEventsByName(@RequestParam String keyword, @Valid @ModelAttribute PaginationParametersForUpcomingEvents paginationParametersForUpcomingEvents){
        if (keyword==null || keyword.isBlank()){
            throw new IllegalArgumentException("Keyword parameter is required and cannot be blank.");
        }
        log.info("Received request to get events by name. keyword={} " ,keyword);
        Map<String,Object> response = new HashMap<>();
        Pageable pageable = PageRequest.of(
            paginationParametersForUpcomingEvents.getPage(),
            paginationParametersForUpcomingEvents.getSize(),
            Sort.by(Sort.Direction.ASC, "dateAndTime"));
        Page<Event>eventsResults = eventService.getEventsKeyword(keyword.trim(),pageable);
        response.put("apiStatus","success");
        response.put("isLast",eventsResults.isLast());
        response.put("isFirst",eventsResults.isFirst());
        response.put("totalElements",eventsResults.getTotalElements());
        response.put("results",eventsResults.getContent());
        return new ResponseEntity<>(response,HttpStatusCode.valueOf(200));
    }
}
