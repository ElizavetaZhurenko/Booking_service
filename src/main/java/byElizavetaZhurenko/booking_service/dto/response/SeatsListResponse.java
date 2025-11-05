package byElizavetaZhurenko.booking_service.dto.response;

import byElizavetaZhurenko.booking_service.entity.SeatStatus;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
public class SeatsListResponse {
    private String eventId;
    private List<SeatInfo> list;

    @Setter
    @Getter
    @AllArgsConstructor
    @NoArgsConstructor
    public static class SeatInfo{
        private String id;
        private SeatStatus status;
        private double price;
    }
}
