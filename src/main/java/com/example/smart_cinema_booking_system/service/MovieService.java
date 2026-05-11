package com.example.smart_cinema_booking_system.service;

import com.example.smart_cinema_booking_system.model.Genre;
import com.example.smart_cinema_booking_system.model.Movie;
import com.example.smart_cinema_booking_system.repository.GenreRepository;
import com.example.smart_cinema_booking_system.repository.MovieRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.stream.Collectors;

import java.util.List;

@Service
public class MovieService {

    @Autowired
    private MovieRepository movieRepository;

    @Autowired
    private GenreRepository genreRepository;
    public List<Movie> getAllMovies() {
        return movieRepository.findAll();
    }

    public List<Genre> getAllGenres() {
        return genreRepository.findAll();
    }

    public void addMovie(com.example.smart_cinema_booking_system.dto.MovieDTO dto) throws Exception {
        Movie movie = new Movie();
        movie.setMovieTitle(dto.getMovieTitle());
        movie.setDuration(dto.getDuration());
        movie.setDescription(dto.getDescription());
        movie.setPosterUrl(dto.getPosterUrl());
        movie.setTrailerUrl(dto.getTrailerUrl());
        movie.setReleasedDate(dto.getReleasedDate());
        movie.setStatus(dto.getStatus() != null ? dto.getStatus() : "Sắp chiếu");

        if (dto.getGenreIds() != null && !dto.getGenreIds().isEmpty()) {
            List<Genre> selectedGenres = genreRepository.findAllById(dto.getGenreIds());
            movie.setGenres(selectedGenres);
        } else {
            throw new Exception("Vui lòng chọn ít nhất 1 thể loại!");
        }

        movieRepository.save(movie);
    }

    public void deleteMovie(Integer movieId) {
        movieRepository.deleteById(movieId);
    }

    public com.example.smart_cinema_booking_system.dto.MovieDTO getMovieForEdit(Integer movieId) throws Exception {
        Movie movie = movieRepository.findById(movieId)
                .orElseThrow(() -> new Exception("Không tìm thấy phim!"));

        com.example.smart_cinema_booking_system.dto.MovieDTO dto = new com.example.smart_cinema_booking_system.dto.MovieDTO();
        dto.setMovieId(movie.getMovieId());
        dto.setMovieTitle(movie.getMovieTitle());
        dto.setDuration(movie.getDuration());
        dto.setDescription(movie.getDescription());
        dto.setPosterUrl(movie.getPosterUrl());
        dto.setTrailerUrl(movie.getTrailerUrl());
        dto.setReleasedDate(movie.getReleasedDate());
        dto.setStatus(movie.getStatus());

        List<Integer> genreIds = movie.getGenres().stream()
                .map(Genre::getGenreId)
                .collect(Collectors.toList());
        dto.setGenreIds(genreIds);

        return dto;
    }

    public void updateMovie(Integer movieId, com.example.smart_cinema_booking_system.dto.MovieDTO dto) throws Exception {
        Movie movie = movieRepository.findById(movieId)
                .orElseThrow(() -> new Exception("Không tìm thấy phim!"));

        movie.setMovieTitle(dto.getMovieTitle());
        movie.setDuration(dto.getDuration());
        movie.setDescription(dto.getDescription());
        movie.setPosterUrl(dto.getPosterUrl());
        movie.setTrailerUrl(dto.getTrailerUrl());
        movie.setReleasedDate(dto.getReleasedDate());
        movie.setStatus(dto.getStatus());

        if (dto.getGenreIds() != null && !dto.getGenreIds().isEmpty()) {
            List<Genre> selectedGenres = genreRepository.findAllById(dto.getGenreIds());
            movie.setGenres(selectedGenres);
        } else {
            throw new Exception("Vui lòng chọn ít nhất 1 thể loại!");
        }

        movieRepository.save(movie);
    }
}