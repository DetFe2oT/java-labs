package ru.malov.labs.entity;

import java.util.Objects;

public final class MovieEntity {

    private final Integer id;
    private final String title;
    private final double rating;

    public MovieEntity(String title, double rating) {
        this(null, title, rating);
    }

    public MovieEntity(Integer id, String title, double rating) {
        if (id != null && id <= 0) {
            throw new IllegalArgumentException("Id фильма должен быть положительным");
        }
        if (Objects.requireNonNull(title, "Название фильма не должно быть null").isBlank()) {
            throw new IllegalArgumentException("Название фильма не должно быть пустым");
        }
        if (!Double.isFinite(rating)) {
            throw new IllegalArgumentException("Рейтинг должен быть конечным числом");
        }
        this.id = id;
        this.title = title;
        this.rating = rating;
    }

    public Integer getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public double getRating() {
        return rating;
    }

    @Override
    public String toString() {
        return "MovieEntity{id=" + id + ", title='" + title + "', rating=" + rating + "}";
    }
}
