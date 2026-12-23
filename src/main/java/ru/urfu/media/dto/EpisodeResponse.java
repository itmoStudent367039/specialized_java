package ru.urfu.media.dto;


public record EpisodeResponse(
        Integer number,
        String title,
        String audioUrl,
        Integer durationSeconds) {}
