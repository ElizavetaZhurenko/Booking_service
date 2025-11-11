package byElizavetaZhurenko.booking_service.service;

import byElizavetaZhurenko.booking_service.dto.request.BookSeatRequest;
import byElizavetaZhurenko.booking_service.dto.request.CancelBookingRequest;
import byElizavetaZhurenko.booking_service.dto.response.BookingResponse;
import byElizavetaZhurenko.booking_service.dto.response.BookingStatusResponse;
import byElizavetaZhurenko.booking_service.dto.response.CancelResponse;

public interface BookingService {
    BookingResponse bookSeat (BookSeatRequest request);
    CancelResponse cancelBooking (CancelBookingRequest request);
    BookingStatusResponse getBookingStatus(String bookingId);
    void cancelExpiredBookings();
}
