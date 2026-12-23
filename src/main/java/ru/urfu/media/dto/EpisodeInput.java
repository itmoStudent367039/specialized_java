package ru.urfu.media.dto;

import jakarta.validation.constraints.*;

public record EpisodeInput(
        @NotNull @Positive Integer number,
        @NotBlank String title,
        @HttpUrl String audioUrl,
        @NotNull @Positive Integer durationSeconds) {}
