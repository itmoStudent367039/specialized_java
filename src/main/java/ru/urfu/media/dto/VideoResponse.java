package ru.urfu.media.dto;


public record VideoResponse(
        Long id,
        String title,
        String url,
        Integer durationSeconds) {}
