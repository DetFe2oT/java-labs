package ru.malov.labs.service;

import org.springframework.stereotype.Service;
import ru.malov.labs.dto.MovieEntity;
import ru.malov.labs.exception.MovieNotFoundException;
import ru.malov.labs.repository.MovieRepository;

import java.util.List;

@Service
public class DefaultMovieService implements MovieService {

    private final MovieRepository repository;

    public DefaultMovieService(MovieRepository repository) {
        this.repository = repository;
    }

    @Override
    public int save(String title, double rating) {
        return repository.save(new MovieEntity(title, rating));
    }

    @Override
    public MovieEntity findById(int id) {
        return repository.findById(id).orElseThrow(() -> new MovieNotFoundException(id));
    }

    @Override
    public MovieEntity findByTitle(String title) {
        return repository.findByTitle(title)
                .orElseThrow(() -> new MovieNotFoundException(title));
    }

    @Override
    public List<MovieEntity> findAll() {
        return repository.findAll();
    }

    @Override
    public void update(MovieEntity movie) {
        if (movie.getId() == null) {
            throw new IllegalArgumentException("Для обновления фильма требуется идентификатор");
        }
        if (!repository.update(movie)) {
            throw new MovieNotFoundException(movie.getId());
        }
    }

    @Override
    public void deleteById(int id) {
        if (!repository.deleteById(id)) {
            throw new MovieNotFoundException(id);
        }
    }
}
