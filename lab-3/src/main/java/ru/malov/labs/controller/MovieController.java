package ru.malov.labs.controller;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.*;
import ru.malov.labs.dto.MovieEntity;
import ru.malov.labs.dto.MovieRequest;
import ru.malov.labs.exception.MovieNotFoundException;
import ru.malov.labs.service.MovieService;

import java.util.List;

@RestController
@RequestMapping("/movies")
public class MovieController {

    private final MovieService service;

    public MovieController(MovieService service) {
        this.service = service;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public int save(@Valid @RequestBody MovieRequest request) {
        return service.save(request.title(), request.rating());
    }

    @GetMapping("/{id}")
    public MovieEntity findById(@PathVariable("id") int id) {
        return service.findById(id);
    }

    @GetMapping(params = "title")
    public MovieEntity findByTitle(@RequestParam("title") String title) {
        return service.findByTitle(title);
    }

    @GetMapping
    public List<MovieEntity> findAll() {
        return service.findAll();
    }

    @PutMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void update(@PathVariable("id") int id, @Valid @RequestBody MovieRequest request) {
        service.update(new MovieEntity(id, request.title(), request.rating()));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteById(@PathVariable("id") int id) {
        service.deleteById(id);
    }

    @ExceptionHandler(MovieNotFoundException.class)
    public ProblemDetail handleMovieNotFound(MovieNotFoundException exception) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, exception.getMessage());
    }
}
