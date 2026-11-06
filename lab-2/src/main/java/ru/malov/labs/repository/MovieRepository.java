package ru.malov.labs.repository;

import ru.malov.labs.entity.MovieEntity;

import java.util.List;

public interface MovieRepository {

    int save(MovieEntity movie);

    MovieEntity findById(int id);

    MovieEntity findByTitle(String title);

    List<MovieEntity> findAll();

    boolean update(MovieEntity movie);

    void deleteById(int id);
}
