package ru.malov.labs.repository;

import ru.malov.labs.dto.MovieEntity;

import java.util.List;
import java.util.Optional;

public interface MovieRepository {

    int save(MovieEntity movie);

    Optional<MovieEntity> findById(int id);

    Optional<MovieEntity> findByTitle(String title);

    List<MovieEntity> findAll();

    boolean update(MovieEntity movie);

    boolean deleteById(int id);
}
