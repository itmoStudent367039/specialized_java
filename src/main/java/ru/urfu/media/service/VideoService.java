package ru.urfu.media.service;

import org.springframework.stereotype.Service;
import ru.urfu.media.dto.*;
import ru.urfu.media.model.*;
import ru.urfu.media.repository.VideoRepository;

@Service
public class VideoService extends MaterialService<Video, VideoInput, VideoResponse> {
    public VideoService(VideoRepository repository) {
        super(repository);
    }

    @Override
    protected Video newMaterial() {
        return new Video();
    }

    @Override
    protected void apply(Video entity, VideoInput input) {
        entity.setTitle(input.title());
        entity.setUrl(input.url());
        entity.setDurationSeconds(input.durationSeconds());
    }

    @Override
    protected VideoResponse response(Video entity) {
        return new VideoResponse(entity.getId(), entity.getTitle(), entity.getUrl(), entity.getDurationSeconds());
    }
}
