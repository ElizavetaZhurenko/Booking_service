package byElizavetaZhurenko.booking_service.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
public class CancelBookingRequest {
    @NotBlank(message = "bookingId не может быть пустым")
    private String bookingId;
}
