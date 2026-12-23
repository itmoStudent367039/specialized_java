package ru.urfu.media.dto;

import jakarta.validation.constraints.*;

public record VideoInput(
        @NotBlank String title,
        @HttpUrl String url,
        @NotNull @Positive Integer durationSeconds) {}
