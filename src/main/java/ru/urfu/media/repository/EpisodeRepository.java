package ru.urfu.media.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.urfu.media.model.Episode;

public interface EpisodeRepository extends JpaRepository<Episode, Long> {
}
