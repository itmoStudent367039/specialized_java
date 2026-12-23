package ru.urfu.media.dto;

import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import jakarta.validation.constraints.*;
import java.time.LocalDate;

public record ArticleInput(
        @NotBlank String title,
        @NotBlank String text,
        @NotBlank String author,
        @NotNull @JsonDeserialize(using = PublicationDateDeserializer.class) LocalDate publicationDate) {}
