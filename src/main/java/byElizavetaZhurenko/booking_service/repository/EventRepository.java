package byElizavetaZhurenko.booking_service.repository;

import byElizavetaZhurenko.booking_service.entity.Event;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EventRepository extends JpaRepository<Event, String> {
}
