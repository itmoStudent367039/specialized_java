package ru.urfu.media;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.jdbc.core.JdbcTemplate;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class SchemaTest extends PostgresTest {
    @Autowired JdbcTemplate jdbc;

    @Test
    void migratedDatabaseEnforcesEpisodeNumberPerPodcast() {
        assertEquals(1, jdbc.queryForObject(
                "select count(*) from flyway_schema_history where version = '1' and success", Integer.class));
        String create = "insert into podcasts(title) values ('Test') returning id";
        long first = jdbc.queryForObject(create, Long.class);
        long second = jdbc.queryForObject(create, Long.class);
        String episode = "insert into episodes(podcast_id, number, title, audio_url, duration_seconds) " +
                "values (?, 1, 'Pilot', 'https://example.org/pilot', 60)";
        jdbc.update(episode, first);
        jdbc.update(episode, second);
        assertThrows(DuplicateKeyException.class, () -> jdbc.update(episode, first));
    }
}
