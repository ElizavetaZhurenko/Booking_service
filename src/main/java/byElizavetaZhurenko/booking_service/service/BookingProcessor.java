package byElizavetaZhurenko.booking_service.service;

import byElizavetaZhurenko.booking_service.config.RabbitConfig;
import byElizavetaZhurenko.booking_service.dto.request.BookingMessage;
import byElizavetaZhurenko.booking_service.entity.Booking;
import byElizavetaZhurenko.booking_service.entity.BookingStatus;
import byElizavetaZhurenko.booking_service.entity.Seat;
import byElizavetaZhurenko.booking_service.entity.SeatStatus;
import byElizavetaZhurenko.booking_service.repository.BookingRepository;
import byElizavetaZhurenko.booking_service.repository.SeatRepository;
import com.rabbitmq.client.Channel;
import io.micrometer.core.instrument.MeterRegistry;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.concurrent.TimeUnit;

@Service
@RequiredArgsConstructor
@Slf4j
public class BookingProcessor {
    private final BookingRepository bookingRepository;
    private final SeatRepository seatRepository;
    private final MeterRegistry meterRegistry;

    @RabbitListener(queues = RabbitConfig.BOOKING_QUEUE, ackMode = "MANUAL")
    @Transactional
    public void processBooking(BookingMessage message, Channel channel, Message amqpMessage) throws IOException {
        long start = System.currentTimeMillis();
        String bookingId = message.getTempBookingId();
        log.info("Начало обработки брони: bookingId={}, expiresAt={}", bookingId, message.getExpiresAt());

        try {
            log.info("Получено сообщение: bookingId={}, expiresAt={}", bookingId, message.getExpiresAt());
            Booking booking = bookingRepository.findById(bookingId).orElseThrow(
                    () -> new IllegalStateException("Бронь не найдена: " + bookingId));
            Seat seat = booking.getSeat();
            log.info("Текущее состояние: bookingStatus={}, seatStatus={}", booking.getStatus(), seat.getStatus());

            if (seat.getStatus() != SeatStatus.FREE || LocalDateTime.now().isAfter(booking.getExpiresAt())) {
                booking.setStatus(BookingStatus.EXPIRED);
                bookingRepository.save(booking);
                log.info("Бронь {} истекла или место занято", bookingId);
            } else {
                seat.setStatus(SeatStatus.BOOKED);
                seatRepository.save(seat);
                booking.setStatus(BookingStatus.CONFIRMED);
                bookingRepository.save(booking);
                log.info("Бронь {} успешно подтверждена", bookingId);
            }

            meterRegistry.counter("booking_processed_total").increment();
            long duration = System.currentTimeMillis() - start;
            meterRegistry.timer("booking_processing_latency_ms").record(duration - start, TimeUnit.MILLISECONDS);
            log.info("Обработка брони {} завершена за {} мс", bookingId, duration);
            channel.basicAck(amqpMessage.getMessageProperties().getDeliveryTag(), false);
        } catch (Exception ex) {
            log.error("Ошибка обработки брони {}: {}", message.getTempBookingId(), ex.getMessage(), ex);
            meterRegistry.counter("booking_processing_errors_total").increment();
            channel.basicNack(amqpMessage.getMessageProperties().getDeliveryTag(), false, true);
        }
    }
}
