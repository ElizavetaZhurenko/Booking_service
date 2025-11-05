package byElizavetaZhurenko.booking_service.service;

import byElizavetaZhurenko.booking_service.repository.IdempotencyKeyRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
@Slf4j
public class IdempotencyCleanupServiceImpl{
    private final IdempotencyKeyRepository idempotencyKeyRepository;

    @Scheduled(cron = "0 0 3 * * *")
    public void cleanupOldKeys() {
        LocalDateTime threshold = LocalDateTime.now().minusHours(24);
        int deleted = idempotencyKeyRepository.deleteByCreatedAtBefore(threshold);
        if (deleted > 0) {
            log.info("Очистка идемпотентных ключей: удалено {} записей (старше 24ч)", deleted);
        }
    }
}
