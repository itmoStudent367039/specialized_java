package ru.urfu.media;

import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.Test;
import ru.urfu.media.dto.*;
import ru.urfu.media.model.*;
import ru.urfu.media.repository.*;
import ru.urfu.media.service.*;
import java.time.LocalDate;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class MaterialServiceTest {
    @Test
    void updatesArticleAndReportsMissingId() {
        var repo = mock(ArticleRepository.class);
        var service = new ArticleService(repo);
        when(repo.findById(7L)).thenReturn(Optional.of(new Article()));
        var input = new ArticleInput("Edited", "Text", "Author", LocalDate.of(2026, 1, 1));
        assertEquals(input.publicationDate(), service.update(7, input).publicationDate());
        assertThrows(EntityNotFoundException.class, () -> service.update(8, input));
    }

    @Test
    void updatesVideoAndReportsMissingId() {
        var repo = mock(VideoRepository.class);
        var service = new VideoService(repo);
        when(repo.findById(7L)).thenReturn(Optional.of(new Video()));
        var input = new VideoInput("Edited", "https://example.org/video", 120);
        assertEquals(120, service.update(7, input).durationSeconds());
        assertThrows(EntityNotFoundException.class, () -> service.delete(8));
    }

    @Test
    void podcastUsesNumbersToOrderAndReconcileEpisodes() {
        var repo = mock(PodcastRepository.class);
        var service = new PodcastService(repo);
        var podcast = new Podcast();
        when(repo.findByIdForUpdate(7L)).thenReturn(Optional.of(podcast));
        var first = new EpisodeInput(1, "Pilot", "https://example.org/1", 60);
        var second = new EpisodeInput(2, "News", "https://example.org/2", 120);
        var result = service.update(7, new PodcastInput("Season", List.of(second, first)));
        assertEquals(List.of(1, 2), result.episodes().stream().map(EpisodeResponse::number).toList());
        Episode retained = podcast.getEpisodes().get(1);
        assertThrows(IllegalArgumentException.class, () ->
                service.update(7, new PodcastInput("Duplicate", List.of(first, first))));
        assertEquals("Season", podcast.getTitle());
        service.update(7, new PodcastInput("Season", List.of(second)));
        assertSame(retained, podcast.getEpisodes().getFirst());
    }
}
