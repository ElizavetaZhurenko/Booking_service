package byElizavetaZhurenko.booking_service.controller;

import byElizavetaZhurenko.booking_service.dto.request.BookSeatRequest;
import byElizavetaZhurenko.booking_service.dto.request.CancelBookingRequest;
import byElizavetaZhurenko.booking_service.dto.response.BookingResponse;
import byElizavetaZhurenko.booking_service.dto.response.BookingStatusResponse;
import byElizavetaZhurenko.booking_service.dto.response.CancelResponse;
import byElizavetaZhurenko.booking_service.service.BookingService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class BookingController {

    private final BookingService bookingService;

    @PostMapping("/book")
    public ResponseEntity<BookingResponse> bookSeat(@Valid @RequestBody BookSeatRequest request) {
        BookingResponse response = bookingService.bookSeat(request);
        return switch (response.getStatus()) {
            case SUCCESS -> ResponseEntity.ok(response);
            case PENDING -> ResponseEntity.status(HttpStatus.ACCEPTED).body(response);
            default -> ResponseEntity.badRequest().body(response);
        };
    }

    @PostMapping("/cancel")
    public ResponseEntity<CancelResponse> cancelBooking(@Valid @RequestBody CancelBookingRequest request) {
        CancelResponse response = bookingService.cancelBooking(request);
        return switch (response.getStatus()) {
            case ERROR -> ResponseEntity.badRequest().body(response);
            case NOT_FOUND -> ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
            case SUCCESS -> ResponseEntity.ok(response);
        };
    }

    @GetMapping("/{bookingId}/status")
    public ResponseEntity<BookingStatusResponse> getBookingStatus(@PathVariable String bookingId) {
        BookingStatusResponse response = bookingService.getBookingStatus(bookingId);
        if (response == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(response);
    }
}
