package byElizavetaZhurenko.booking_service.dto.response;

import byElizavetaZhurenko.booking_service.entity.BookingStatus;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
public class BookingStatusResponse {
    private String bookingId;
    private BookingStatus status;
}
