package byElizavetaZhurenko.booking_service.repository;

import byElizavetaZhurenko.booking_service.entity.Seat;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface SeatRepository extends JpaRepository<Seat, String> {
    List<Seat> findByEventId(String eventId);
}
