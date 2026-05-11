package com.example.smart_cinema_booking_system.service;

import com.example.smart_cinema_booking_system.dto.ShowTimeDTO;
import com.example.smart_cinema_booking_system.model.Movie;
import com.example.smart_cinema_booking_system.model.Room;
import com.example.smart_cinema_booking_system.model.ShowTime;
import com.example.smart_cinema_booking_system.repository.MovieRepository;
import com.example.smart_cinema_booking_system.repository.RoomRepository;
import com.example.smart_cinema_booking_system.repository.ShowTimeRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class ShowTimeService {

    @Autowired
    private ShowTimeRepository showTimeRepository;

    @Autowired
    private MovieRepository movieRepository;

    @Autowired
    private RoomRepository roomRepository;

    public List<ShowTime> getAllShowTimes() {
        return showTimeRepository.findAll();
    }

    public List<ShowTime> getActiveShowTimes() {
        return showTimeRepository.findByStartAtAfterOrderByStartAtAsc(LocalDateTime.now());
    }

    public ShowTime getShowTimeById(Integer id) {
        return showTimeRepository.findById(id).orElse(null);
    }

    public void createShowTime(ShowTimeDTO dto) throws Exception {
        Movie movie = movieRepository.findById(dto.getMovieId())
                .orElseThrow(() -> new Exception("Phim không tồn tại!"));

        if (movie.getReleasedDate() != null) {
            java.time.LocalDate showDate = dto.getStartAt().toLocalDate();
            if (showDate.isBefore(movie.getReleasedDate())) {
                throw new Exception("Không thể xếp lịch chiếu trước ngày khởi chiếu của phim (" + movie.getReleasedDate() + ")!");
            }
        }

        Room room = roomRepository.findById(dto.getRoomId())
                .orElseThrow(() -> new Exception("Phòng chiếu không tồn tại!"));

        LocalDateTime startAt = dto.getStartAt();
        if (startAt.isBefore(LocalDateTime.now())) {
            throw new Exception("Thời gian bắt đầu phải ở trong tương lai!");
        }

        LocalDateTime endedAt = startAt.plusMinutes(movie.getDuration()).plusMinutes(15);

        long overlaps = showTimeRepository.countOverlappingShowTimes(room.getRoomId(), startAt, endedAt);
        if (overlaps > 0) {
            throw new Exception("Phòng chiếu đã có suất chiếu khác trong khoảng thời gian này");
        }

        ShowTime showTime = new ShowTime();
        showTime.setMovie(movie);
        showTime.setRoom(room);
        showTime.setStartAt(startAt);
        showTime.setEndedAt(endedAt);
        showTime.setBasePrice(dto.getBasePrice());
        showTimeRepository.save(showTime);
    }
}