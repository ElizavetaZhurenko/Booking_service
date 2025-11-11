package byElizavetaZhurenko.booking_service.service;

import byElizavetaZhurenko.booking_service.dto.request.CreateEventRequest;
import byElizavetaZhurenko.booking_service.dto.response.EventResponse;
import byElizavetaZhurenko.booking_service.dto.response.SeatsListResponse;

public interface EventService {
    EventResponse createEvent (CreateEventRequest request);
    SeatsListResponse getSeatsForEvent (String eventId);
}
