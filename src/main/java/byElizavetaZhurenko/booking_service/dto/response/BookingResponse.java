package byElizavetaZhurenko.booking_service.dto.response;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
public class BookingResponse {
    private BookingResultStatus status;
    private String bookingId;
    private LocalDateTime expiresAt;
}
