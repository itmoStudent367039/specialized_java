package ru.urfu.media.dto;

import jakarta.validation.constraints.*;
import java.util.List;
import jakarta.validation.Valid;

public record PodcastInput(
        @NotBlank String title,
        @NotNull List<@NotNull @Valid EpisodeInput> episodes) {}
