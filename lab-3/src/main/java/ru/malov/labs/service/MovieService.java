package ru.malov.labs.service;

import ru.malov.labs.dto.MovieEntity;

import java.util.List;

public interface MovieService {

    int save(String title, double rating);

    MovieEntity findById(int id);

    MovieEntity findByTitle(String title);

    List<MovieEntity> findAll();

    void update(MovieEntity movie);

    void deleteById(int id);
}
