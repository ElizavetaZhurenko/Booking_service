package byElizavetaZhurenko.booking_service.repository;

import byElizavetaZhurenko.booking_service.entity.Booking;
import byElizavetaZhurenko.booking_service.entity.BookingStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface BookingRepository extends JpaRepository<Booking, String> {
    List<Booking> findAllByExpiresAtBeforeAndStatusIn(LocalDateTime time, List<BookingStatus> statuses);
}
