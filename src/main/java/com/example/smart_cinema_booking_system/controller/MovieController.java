package com.example.smart_cinema_booking_system.controller;

import com.example.smart_cinema_booking_system.dto.MovieDTO;
import com.example.smart_cinema_booking_system.model.Movie;
import com.example.smart_cinema_booking_system.service.MovieService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.List;

@Controller
@RequestMapping("/admin/movies")
public class MovieController {

    @Autowired
    private MovieService movieService;

    @GetMapping
    public String listMovies(Model model) {
        List<Movie> movies = movieService.getAllMovies();
        model.addAttribute("movies", movies);
        return "movie_list";
    }

    @GetMapping("/add")
    public String showAddMovieForm(Model model) {
        model.addAttribute("movieDTO", new MovieDTO());
        model.addAttribute("genres", movieService.getAllGenres());
        return "movie_add";
    }

    @PostMapping("/add")
    public String processAddMovie(@Valid @ModelAttribute("movieDTO") MovieDTO movieDTO, BindingResult bindingResult, Model model) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("genres", movieService.getAllGenres());
            return "movie_add";
        }

        try {
            movieService.addMovie(movieDTO);
            return "redirect:/admin/movies?success";
        } catch (Exception e) {
            model.addAttribute("errorMessage", e.getMessage());
            model.addAttribute("genres", movieService.getAllGenres());
            return "movie_add";
        }
    }


    @GetMapping("/delete/{id}")
    public String deleteMovie(@PathVariable("id") Integer id) {
        movieService.deleteMovie(id);
        return "redirect:/admin/movies";
    }

    @GetMapping("/edit/{id}")
    public String showEditMovieForm(@PathVariable("id") Integer id, Model model) {
        try {
            model.addAttribute("movieDTO", movieService.getMovieForEdit(id));
            model.addAttribute("genres", movieService.getAllGenres());
            return "movie_edit";
        } catch (Exception e) {
            return "redirect:/admin/movies";
        }
    }

    @PostMapping("/edit/{id}")
    public String processEditMovie(
            @PathVariable("id") Integer id,
            @Valid @ModelAttribute("movieDTO") MovieDTO movieDTO,
            BindingResult bindingResult,
            Model model) {

        if (bindingResult.hasErrors()) {
            model.addAttribute("genres", movieService.getAllGenres());
            return "movie_edit";
        }

        try {
            movieService.updateMovie(id, movieDTO);
            return "redirect:/admin/movies";
        } catch (Exception e) {
            model.addAttribute("errorMessage", e.getMessage());
            model.addAttribute("genres", movieService.getAllGenres());
            return "movie_edit";
        }
    }
}