package byElizavetaZhurenko.booking_service.repository;

import byElizavetaZhurenko.booking_service.entity.IdempotencyKey;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;

public interface IdempotencyKeyRepository extends JpaRepository<IdempotencyKey, String> {
    int deleteByCreatedAtBefore(LocalDateTime time);
}
