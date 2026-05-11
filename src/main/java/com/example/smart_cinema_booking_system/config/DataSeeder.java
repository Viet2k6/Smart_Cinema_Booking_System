package com.example.smart_cinema_booking_system.config;

import com.example.smart_cinema_booking_system.model.*;
import com.example.smart_cinema_booking_system.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Component
public class DataSeeder implements ApplicationRunner {

    @Autowired
    private RoomRepository roomRepository;

    @Autowired
    private SeatRepository seatRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private MovieRepository movieRepository;

    @Autowired
    private GenreRepository genreRepository;

    @Autowired
    private ShowTimeRepository showTimeRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Override
    public void run(ApplicationArguments args) throws Exception {
        if (!userRepository.existsByUsername("Viet2k6")) {
            User admin = new User();
            admin.setUsername("Viet2k6");
            admin.setPassword(passwordEncoder.encode("123456"));
            admin.setFullName("Quản Trị Viên");
            admin.setEmail("admin@smartcinema.com");
            admin.setPhone("0123456789");
            admin.setRole(Role.ADMIN);
            admin.setStatus(true);
            userRepository.save(admin);
        }

        List<Room> rooms = roomRepository.findAll();
        for (Room room : rooms) {
            List<Seat> existingSeats = seatRepository.findByRoomRoomId(room.getRoomId());
            if (existingSeats.size() < room.getTotalSeat()) {
                generateMissingSeats(room, existingSeats);
            }
        }

        if (movieRepository.count() == 0 && genreRepository.count() > 0) {
            List<Genre> allGenres = genreRepository.findAll();
            Movie movie1 = new Movie();
            movie1.setMovieTitle("Avengers: Endgame");
            movie1.setDuration(138);
            movie1.setDescription("Hồi kết của cuộc chiến giữa Avengers và Thanos");
            movie1.setPosterUrl("https://m.media-amazon.com/images/M/MV5BMTc5MDE2ODcwNV5BMl5BanBnXkFtZTgwMzI2NzQ2NzM@._V1_FMjpg_UX1000_.jpg");
            movie1.setTrailerUrl("https://www.youtube.com/watch?v=TcMBFSGVi1c");
            movie1.setReleasedDate(LocalDate.now().minusDays(5));
            movie1.setStatus("Đang chiếu");
            movie1.setGenres(allGenres.subList(0, 2));
            movieRepository.save(movie1);

            Movie movie2 = new Movie();
            movie2.setMovieTitle("Avenger: Infinity War");
            movie2.setDuration(115);
            movie2.setDescription("Mở đầu cuộc chiến giữa Avengers và thanos");
            movie2.setPosterUrl("https://m.media-amazon.com/images/M/MV5BMjMxNjY2MDU1OV5BMl5BanBnXkFtZTgwNzY1MTUwNTM@._V1_FMjpg_UX1000_.jpg");
            movie2.setTrailerUrl("https://www.youtube.com/watch?v=6ZfuNTqbHE8");
            movie2.setReleasedDate(LocalDate.now().minusDays(10));
            movie2.setStatus("Đang chiếu");
            movie2.setGenres(allGenres.subList(0, 2));
            movieRepository.save(movie2);
        }


        if (showTimeRepository.count() == 0 && movieRepository.count() > 0 && !rooms.isEmpty()) {
            List<Movie> movies = movieRepository.findAll();

            ShowTime st1 = new ShowTime();
            st1.setMovie(movies.get(0));
            st1.setRoom(rooms.get(0));
            st1.setStartAt(LocalDateTime.now().plusDays(1).withHour(18).withMinute(0).withSecond(0));
            st1.setEndedAt(st1.getStartAt().plusMinutes(movies.get(0).getDuration()).plusMinutes(15));
            st1.setBasePrice(new BigDecimal("80000"));
            showTimeRepository.save(st1);


            if(movies.size() > 1 && rooms.size() > 1) {
                ShowTime st2 = new ShowTime();
                st2.setMovie(movies.get(1));
                st2.setRoom(rooms.get(1));
                st2.setStartAt(LocalDateTime.now().plusDays(2).withHour(20).withMinute(0).withSecond(0));
                st2.setEndedAt(st2.getStartAt().plusMinutes(movies.get(1).getDuration()).plusMinutes(15));
                st2.setBasePrice(new BigDecimal("100000"));
                showTimeRepository.save(st2);
            }
        }
    }

    private void generateMissingSeats(Room room, List<Seat> existingSeats) {
        int totalNeeded = room.getTotalSeat();
        int currentCount = existingSeats.size();
        int toGenerate = totalNeeded - currentCount;

        if (toGenerate <= 0) return;
        List<Seat> newSeats = new ArrayList<>();
        char rowChar = 'A';
        int seatNum = 1;
        if (!existingSeats.isEmpty()) {
            Seat lastSeat = existingSeats.get(existingSeats.size() - 1);
            String lastSeatName = lastSeat.getSeatName();
            if (lastSeatName.length() >= 2) {
                rowChar = lastSeatName.charAt(0);
                seatNum = Integer.parseInt(lastSeatName.substring(1)) + 1;
                if (seatNum > 10) {
                    seatNum = 1;
                    rowChar++;
                }
            }
        }

        for (int i = 0; i < toGenerate; i++) {
            Seat seat = new Seat();
            seat.setRoom(room);
            seat.setSeatName(String.valueOf(rowChar) + seatNum);
            if (rowChar == 'E' || rowChar == 'F') {
                seat.setSeatLevel(SeatLevel.VIP);
            } else {
                seat.setSeatLevel(SeatLevel.NORMAL);
            }

            newSeats.add(seat);
            seatNum++;
            if (seatNum > 10) {
                seatNum = 1;
                rowChar++;
            }
        }
        seatRepository.saveAll(newSeats);
    }
}
