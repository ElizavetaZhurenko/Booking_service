package byElizavetaZhurenko.booking_service.service;

import byElizavetaZhurenko.booking_service.dto.request.CreateEventRequest;
import byElizavetaZhurenko.booking_service.dto.response.EventResponse;
import byElizavetaZhurenko.booking_service.dto.response.SeatsListResponse;
import byElizavetaZhurenko.booking_service.entity.Event;
import byElizavetaZhurenko.booking_service.entity.Seat;
import byElizavetaZhurenko.booking_service.entity.SeatStatus;
import byElizavetaZhurenko.booking_service.repository.EventRepository;
import byElizavetaZhurenko.booking_service.repository.SeatRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class EventServiceImpl implements EventService{

    private final EventRepository eventRepository;
    private final SeatRepository seatRepository;

    @Override
    @Transactional
    public EventResponse createEvent(CreateEventRequest request) {
        long startTime = System.currentTimeMillis();
        log.info("Начало создания события: name='{}', date={}", request.getName(), request.getDate());

        Event event = new Event();
        event.setName(request.getName());
        event.setDate(request.getDate());
        eventRepository.save(event);
        log.info("Событие сохранено в БД с id={}", event.getId());

        List<Seat> seats = new ArrayList<>();
        for (char row = 'A'; row <= 'J'; row++) {
            for (int number = 1; number <= 50; number++) {
                Seat seat = new Seat();
                seat.setId("seat-" + event.getId() + "-" + row + number);
                seat.setEvent(event);
                seat.setRow(String.valueOf(row));
                seat.setNumber(number);
                seat.setStatus(SeatStatus.FREE);
                seats.add(seat);
            }
        }
        log.info("Сгенерировано {} мест для события {}", seats.size(), event.getName());
        seatRepository.saveAll(seats);
        log.debug("Финальный flush после вставки всех мест");

        long elapsed = System.currentTimeMillis() - startTime;
        log.info("Событие '{}' успешно создано с {} местами за {} мс",
                request.getName(), seats.size(), elapsed);
        return new EventResponse(event.getId(), event.getName(), event.getDate());
    }

    @Override
    public SeatsListResponse getSeatsForEvent(String eventId) {
        log.info("Получение списка мест для события eventId={}", eventId);
        List<Seat> seats = seatRepository.findByEventId(eventId);
        log.debug("Найдено {} мест для события {}", seats.size(), eventId);
        return new SeatsListResponse(eventId, seats.stream()
                .map(seat -> new SeatsListResponse.SeatInfo(
                        seat.getId(),
                        seat.getStatus(),
                        1000
                ))
                .collect(Collectors.toList())
        );
    }
}
