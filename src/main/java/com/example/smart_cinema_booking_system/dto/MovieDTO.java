package com.example.smart_cinema_booking_system.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;
import java.util.List;

@Getter
@Setter
public class MovieDTO {

    private Integer movieId;

    @NotBlank(message = "Tên phim không được để trống")
    private String movieTitle;

    @NotNull(message = "Thời lượng không được để trống")
    @Min(value = 1, message = "Thời lượng phải lớn hơn 0")
    private Integer duration;

    private String description;

    private String posterUrl;

    private String trailerUrl;

    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private LocalDate releasedDate;

    private String status;

    @NotNull(message = "Phải chọn ít nhất một thể loại")
    private List<Integer> genreIds;
}