package byElizavetaZhurenko.booking_service.dto.request;

import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import jakarta.validation.constraints.NotBlank;

import java.time.LocalDateTime;

@Setter
@Getter
@NoArgsConstructor
@AllArgsConstructor
public class BookSeatRequest {
    @NotBlank(message = "eventKey не может быть пустым")
    private String eventId;

    @NotBlank(message = "seatId не может быть пустым")
    private String seatId;

    @NotBlank(message = "userId не может быть пустым")
    private String userId;

    private String idempotencyKey;

    @JsonIgnore
    private String tempBookingId;

    @JsonIgnore
    private LocalDateTime expiresAt;
}
