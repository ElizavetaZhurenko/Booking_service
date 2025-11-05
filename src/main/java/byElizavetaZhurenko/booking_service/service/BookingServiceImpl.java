package byElizavetaZhurenko.booking_service.service;

import byElizavetaZhurenko.booking_service.config.RabbitConfig;
import byElizavetaZhurenko.booking_service.dto.request.BookSeatRequest;
import byElizavetaZhurenko.booking_service.dto.request.BookingMessage;
import byElizavetaZhurenko.booking_service.dto.request.CancelBookingRequest;
import byElizavetaZhurenko.booking_service.dto.response.BookingResponse;
import byElizavetaZhurenko.booking_service.dto.response.BookingResultStatus;
import byElizavetaZhurenko.booking_service.dto.response.BookingStatusResponse;
import byElizavetaZhurenko.booking_service.dto.response.CancelBookingResultStatus;
import byElizavetaZhurenko.booking_service.dto.response.CancelResponse;
import byElizavetaZhurenko.booking_service.entity.Booking;
import byElizavetaZhurenko.booking_service.entity.BookingStatus;
import byElizavetaZhurenko.booking_service.entity.IdempotencyKey;
import byElizavetaZhurenko.booking_service.entity.Seat;
import byElizavetaZhurenko.booking_service.entity.SeatStatus;
import byElizavetaZhurenko.booking_service.repository.BookingRepository;
import byElizavetaZhurenko.booking_service.repository.IdempotencyKeyRepository;
import byElizavetaZhurenko.booking_service.repository.SeatRepository;
import io.micrometer.core.instrument.MeterRegistry;
import jakarta.transaction.Transactional;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

@Service
@RequiredArgsConstructor
@Slf4j
public class BookingServiceImpl implements BookingService {

    private final RabbitTemplate rabbitTemplate;
    private final BookingRepository bookingRepository;
    private final IdempotencyKeyRepository idempotencyKeyRepository;
    private final SeatRepository seatRepository;
    private final MeterRegistry meterRegistry;
    private final RedisLockService redisLockService;

    @Value("${scheduler.ttl}")
    private int ttl;

    @Transactional
    @Override
    public BookingResponse bookSeat(BookSeatRequest request) {
        long start = System.currentTimeMillis();
        String idempotencyKey = request.getIdempotencyKey();
        String seatId = String.format("seat-%s-%s", request.getEventId(), request.getSeatId());
        log.info("Запрос на бронирование места: seatId={}, userId={}, idempotencyKey={}", seatId, request.getUserId(), idempotencyKey);
        try {
            if (null != idempotencyKey) {
                Optional<IdempotencyKey> existingKey = idempotencyKeyRepository.findById(idempotencyKey);
                if (existingKey.isPresent()) {
                    Booking existingBooking = bookingRepository.findById(existingKey.get().getBookingId()).orElse(null);
                    if (existingBooking != null) {
                        BookingResultStatus status = switch (existingBooking.getStatus()) {
                            case CONFIRMED -> BookingResultStatus.SUCCESS;
                            case PENDING -> BookingResultStatus.PENDING;
                            default -> BookingResultStatus.ERROR;
                        };
                        log.info("Повторный запрос idempotencyKey={} возвращает статус {}", request.getIdempotencyKey(), status);
                        return new BookingResponse(status, existingBooking.getId(), existingBooking.getExpiresAt());
                    }
                }
            }
            Seat seat = seatRepository.findById(seatId).orElseThrow(() -> new IllegalArgumentException("Место не найдено: " + request.getSeatId()));
            if (seat.getStatus() != SeatStatus.FREE) {
                log.warn("Место {} уже занято или заблокировано другим пользователем", seatId);
                return new BookingResponse(BookingResultStatus.SEAT_ALREADY_TAKEN, null, null);
            }
            String seatKey = "seat:" + seat.getId();
            if (!redisLockService.acquireLock(seatKey, request.getUserId(), Duration.ofSeconds(10))) {
                log.warn("Место {} уже заблокировано другим пользователем", seatId);
                return new BookingResponse(BookingResultStatus.SEAT_ALREADY_TAKEN, null, null);
            }
            try {
                Booking booking = new Booking();
                booking.setId("book-" + UUID.randomUUID());
                booking.setUserId(request.getUserId());
                booking.setSeat(seat);
                booking.setStatus(BookingStatus.PENDING);
                booking.setExpiresAt(LocalDateTime.now().plusMinutes(ttl));
                bookingRepository.save(booking);
                log.info("Создана временная бронь {} (статус PENDING, истекает {})", booking.getId(), booking.getExpiresAt());

                IdempotencyKey key = new IdempotencyKey();
                key.setId(request.getIdempotencyKey());
                key.setBookingId(booking.getId());
                idempotencyKeyRepository.save(key);
                log.debug("Сохранён идемпотентный ключ для брони {}", booking.getId());

                BookingMessage message = new BookingMessage(booking.getId(), booking.getExpiresAt());
                rabbitTemplate.convertAndSend(RabbitConfig.BOOKING_QUEUE, message);
                log.info("Отправлено сообщение в очередь: bookingId={}", booking.getId());

                meterRegistry.counter("booking_requests_total").increment();
                meterRegistry.timer("booking_request_latency_ms").record(System.currentTimeMillis() - start, TimeUnit.MILLISECONDS);
                log.info("Запрос на бронирование обработан успешно: bookingId={}, userId={}", booking.getId(), request.getUserId());
                return new BookingResponse(BookingResultStatus.PENDING, booking.getId(), booking.getExpiresAt());
            } finally {
                redisLockService.releaseLock(seatKey, request.getUserId());
                log.debug("Разблокировано место {}", seatId);
            }
        } catch (Exception e) {
            log.error("Ошибка при бронировании места {} пользователем {}: {}", seatId, request.getUserId(), e.getMessage(), e);
            meterRegistry.counter("booking_request_errors_total").increment();
            throw e;
        }
    }

    @Transactional
    @Override
    public CancelResponse cancelBooking(CancelBookingRequest request) {
        log.info("Запрос на отмену брони: bookingId={}", request.getBookingId());
        try {
            Optional<Booking> bookingOpt = bookingRepository.findById(request.getBookingId());
            if (bookingOpt.isEmpty()) {
                log.warn("Не удалось найти бронь для отмены бронирования с BookingId: {}", request.getBookingId());
                return new CancelResponse(CancelBookingResultStatus.NOT_FOUND);
            }

            Booking booking = bookingOpt.get();

            if (booking.getStatus() == BookingStatus.CANCELED ||
                booking.getStatus() == BookingStatus.EXPIRED) {
                log.warn("Бронь с BookingId: {} уже не действительна", request.getBookingId());
                return new CancelResponse(CancelBookingResultStatus.ERROR);
            }

            booking.setStatus(BookingStatus.CANCELED);
            booking.getSeat().setStatus(SeatStatus.FREE);
            bookingRepository.save(booking);
            log.info("Бронь с BookingId: {} успешно отменена и место освобождено", request.getBookingId());
            return new CancelResponse(CancelBookingResultStatus.SUCCESS);
        } catch (Exception e) {
            log.error("Ошибка при отмене брони {}: {}", request.getBookingId(), e.getMessage(), e);
            throw e;
        }
    }

    @Transactional
    @Override
    public BookingStatusResponse getBookingStatus(String bookingId) {
        log.debug("Проверка статуса брони: {}", bookingId);
        return bookingRepository.findById(bookingId)
                .map(booking -> new BookingStatusResponse(booking.getId(), booking.getStatus()))
                .orElse(null);
    }

    @Transactional
    @Scheduled(fixedRateString = "${scheduler.fixedRate}")
    @Override
    public void cancelExpiredBookings() {
        LocalDateTime now = LocalDateTime.now();
        log.debug("Проверка просроченных броней на {}", now);
        List<Booking> expired = bookingRepository.findAllByExpiresAtBeforeAndStatusIn(
                now,
                List.of(BookingStatus.PENDING, BookingStatus.CONFIRMED)
        );

        if (expired.isEmpty()) {
            log.trace("Нет просроченных броней для обработки");
            return;
        }

        int updatedCount = 0;

        for (Booking booking : expired) {
            Seat seat = booking.getSeat();

            if (seat.getStatus() != SeatStatus.PAID) {
                booking.setStatus(BookingStatus.EXPIRED);
                seat.setStatus(SeatStatus.FREE);
                updatedCount++;
                log.info("Бронь {} истекла, место {} освобождено", booking.getId(), seat.getId());
            }
        }

        bookingRepository.saveAll(expired);
        log.info("Обновлено {} просроченных броней", updatedCount);
    }
}