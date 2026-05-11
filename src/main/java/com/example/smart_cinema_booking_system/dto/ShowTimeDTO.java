package com.example.smart_cinema_booking_system.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.FutureOrPresent;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class ShowTimeDTO {

    private Integer showId;

    @NotNull(message = "Vui lòng chọn phim")
    private Integer movieId;

    @NotNull(message = "Vui lòng chọn phòng chiếu")
    private Integer roomId;

    @NotNull(message = "Vui lòng chọn thời gian bắt đầu")
    @FutureOrPresent(message = "Thời gian chiếu không được nằm trong quá khứ")
    @DateTimeFormat(pattern = "yyyy-MM-dd'T'HH:mm")
    private LocalDateTime startAt;

    @NotNull(message = "Vui lòng nhập giá vé cơ bản")
    @Min(value = 0, message = "Giá vé không hợp lệ")
    private BigDecimal basePrice;
}