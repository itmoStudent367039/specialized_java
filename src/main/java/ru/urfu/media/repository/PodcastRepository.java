package ru.urfu.media.repository;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import ru.urfu.media.model.Podcast;

import java.util.List;
import java.util.Optional;

public interface PodcastRepository extends JpaRepository<Podcast, Long> {
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select p from Podcast p where p.id = :id")
    Optional<Podcast> findByIdForUpdate(@Param("id") long id);

    @Override
    @Query("select distinct p from Podcast p left join fetch p.episodes")
    List<Podcast> findAll();
}
