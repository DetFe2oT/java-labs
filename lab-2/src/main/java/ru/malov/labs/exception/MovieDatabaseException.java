package ru.malov.labs.exception;

public class MovieDatabaseException extends RuntimeException {

    public MovieDatabaseException(String message, Throwable cause) {
        super(message, cause);
    }
}
