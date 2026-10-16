package ru.malov.labs.exception;

public class CharacterFileException extends RuntimeException {

    public CharacterFileException(String message) {
        super(message);
    }

    public CharacterFileException(String message, Throwable cause) {
        super(message, cause);
    }
}
