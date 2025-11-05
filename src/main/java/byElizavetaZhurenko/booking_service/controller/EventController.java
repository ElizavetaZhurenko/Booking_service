package byElizavetaZhurenko.booking_service.controller;

import byElizavetaZhurenko.booking_service.dto.request.CreateEventRequest;
import byElizavetaZhurenko.booking_service.dto.response.EventResponse;
import byElizavetaZhurenko.booking_service.dto.response.SeatsListResponse;
import byElizavetaZhurenko.booking_service.service.EventService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/events")
@RequiredArgsConstructor
public class EventController {
    private final EventService eventService;

    @GetMapping
    public ResponseEntity<String> testGet() {
        return ResponseEntity.ok("Запрос успешно выполнен");
    }

    @PostMapping
    public ResponseEntity<EventResponse> createEvent(@Valid @RequestBody CreateEventRequest request) {
        EventResponse eventResponse = eventService.createEvent(request);
        return ResponseEntity.status(201).body(eventResponse);
    }

    @GetMapping("/{eventId}/seats")
    public ResponseEntity<SeatsListResponse> getSeats(@Valid @PathVariable String eventId) {
        SeatsListResponse response = eventService.getSeatsForEvent(eventId);
        if (response == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(response);
    }
}
