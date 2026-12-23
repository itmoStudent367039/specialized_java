package ru.urfu.media.service;

import org.springframework.stereotype.Service;
import ru.urfu.media.dto.*;
import ru.urfu.media.model.*;
import ru.urfu.media.repository.PodcastRepository;
import java.util.*;

@Service
public class PodcastService extends MaterialService<Podcast, PodcastInput, PodcastResponse> {
    private final PodcastRepository repository;

    public PodcastService(PodcastRepository repository) {
        super(repository);
        this.repository = repository;
    }

    @Override
    protected Optional<Podcast> findForUpdate(long id) {
        return repository.findByIdForUpdate(id);
    }

    @Override
    protected Podcast newMaterial() {
        return new Podcast();
    }

    @Override
    protected void apply(Podcast entity, PodcastInput input) {
        Set<Integer> numbers = new HashSet<>();
        for (EpisodeInput episode : input.episodes()) {
            if (!numbers.add(episode.number())) {
                throw new IllegalArgumentException("Duplicate episode number: " + episode.number());
            }
        }

        entity.setTitle(input.title());
        var episodes = entity.getEpisodes();
        episodes.removeIf(episode -> !numbers.contains(episode.getNumber()));
        Map<Integer, Episode> existing = new HashMap<>();
        episodes.forEach(episode -> existing.put(episode.getNumber(), episode));
        for (EpisodeInput item : input.episodes()) {
            Episode episode = existing.get(item.number());
            if (episode == null) {
                episode = new Episode();
                episode.setPodcast(entity);
                episode.setNumber(item.number());
                episodes.add(episode);
            }
            episode.setTitle(item.title());
            episode.setAudioUrl(item.audioUrl());
            episode.setDurationSeconds(item.durationSeconds());
        }
        episodes.sort(Comparator.comparingInt(Episode::getNumber));
    }

    @Override
    protected PodcastResponse response(Podcast entity) {
        var episodes = entity.getEpisodes().stream()
                .map(e -> new EpisodeResponse(e.getNumber(), e.getTitle(), e.getAudioUrl(), e.getDurationSeconds()))
                .toList();
        return new PodcastResponse(entity.getId(), entity.getTitle(), episodes);
    }
}
