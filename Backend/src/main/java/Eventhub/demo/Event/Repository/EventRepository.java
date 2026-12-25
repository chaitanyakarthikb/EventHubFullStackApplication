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
    @Query("Select e from Event e where e.dateAndTime > :nowTime")
    Page<Event> findUpcomingEvents(@Param("nowTime") Instant time, Pageable pageable);
    Page<Event> findByEventNameContainingIgnoreCase(String keyword, Pageable pageable);

}
