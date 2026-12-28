package Eventhub.demo.Event.Repository;

import Eventhub.demo.Event.Entity.Event;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.UUID;

@Repository
public interface EventRepository extends JpaRepository<Event,UUID> {

    boolean existsByVenue_VenueId(UUID venueId);

    Event findEventByEventId(UUID eventId);

    @Query("Select e from Event e")
    Page<Event> findAllEvents(Pageable pageable);

    @Query("Select e from Event e where  e.dateAndTime > :currTime")
    Page<Event> findUpcomingEvents(@Param("currTime") Instant currTime, Pageable pageable);

    @Query("Select e from Event e where e.dateAndTime >= :prevTime and e.dateAndTime < :nxtTime ")
    Page<Event> findEventsWithinTimePeriod(@Param("prevTime") Instant prevTime,@Param("nxtTime") Instant nxtTime, Pageable pageable);

    Page<Event> findByEventNameContainingIgnoreCase(String keyword, Pageable pageable);
}
