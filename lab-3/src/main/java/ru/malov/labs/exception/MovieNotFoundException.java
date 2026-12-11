package ru.malov.labs.exception;

public class MovieNotFoundException extends RuntimeException {

    public MovieNotFoundException(int id) {
        super("Фильм с id " + id + " не найден");
    }

    public MovieNotFoundException(String title) {
        super("Фильм с названием " + title + " не найден");
    }
}
