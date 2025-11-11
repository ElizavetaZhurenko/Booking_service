package byElizavetaZhurenko.booking_service.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;

import java.time.Duration;

@Component
@RequiredArgsConstructor
@Slf4j
public class RedisLockService {
    private final RedisTemplate<String, Object> redisTemplate;

    public boolean acquireLock(String seatId, String userId, Duration ttl) {
        String key = "lock:seat:" + seatId;
        log.debug("Попытка установить Redis-блокировку: key={}, userId={}, ttl={} сек",
                key, userId, ttl.toSeconds());

        Boolean success = redisTemplate.opsForValue().setIfAbsent(key, userId, ttl);
        if (Boolean.TRUE.equals(success)) {
            log.info("Успешно установлена блокировка: seatId={}, userId={}", seatId, userId);
            return true;
        } else {
            Object currentHolder = redisTemplate.opsForValue().get(key);
            log.warn("Не удалось установить блокировку для seatId={} — уже заблокировано пользователем {}",
                    seatId, currentHolder);
            return false;
        }
    }

    public void releaseLock(String seatId, String userId) {
        String key = "lock:seat:" + seatId;
        Object current = redisTemplate.opsForValue().get(key);

        if (current == null) {
            log.debug("Попытка снять несуществующую блокировку: seatId={}, userId={}", seatId, userId);
            return;
        }

        if (userId.equals(current)) {
            redisTemplate.delete(key);
            log.info("Блокировка снята: seatId={}, userId={}", seatId, userId);
        } else {
            log.warn("Пользователь {} попытался снять чужую блокировку: seatId={}, владелец={}",
                    userId, seatId, current);
        }
    }
}
