package ru.malov.labs.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record MovieRequest(
        @NotBlank @Size(max = 255) String title,
        @NotNull Double rating
) {
}
