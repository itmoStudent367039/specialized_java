package ru.urfu.media;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.*;
import org.springframework.jdbc.core.JdbcTemplate;
import java.util.concurrent.CyclicBarrier;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.stream.Stream;
import java.util.stream.StreamSupport;
import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class CatalogHttpTest extends PostgresTest {
    @Autowired TestRestTemplate client;
    @Autowired ObjectMapper mapper;
    @Autowired JdbcTemplate jdbc;

    static final String ARTICLE = """
            {"title":"News","text":"Story","author":"Editor","publicationDate":"2026-01-01"}
            """;
    static final String VIDEO = """
            {"title":"News","url":"https://example.org/video","durationSeconds":60}
            """;
    static final String PODCAST = """
            {"title":"News","episodes":[
              {"number":2,"title":"Second","audioUrl":"https://example.org/2","durationSeconds":2},
              {"number":1,"title":"First","audioUrl":"https://example.org/1","durationSeconds":1}]}
            """;

    JsonNode request(HttpMethod method, String path, String body, int status) {
        var headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        var result = client.exchange("/api/" + path, method, new HttpEntity<>(body, headers), JsonNode.class);
        assertEquals(status, result.getStatusCode().value(), () -> String.valueOf(result.getBody()));
        if (status >= 400) {
            assertEquals(status, result.getBody().path("status").asInt());
            assertFalse(result.getBody().path("message").asText().isBlank());
        }
        return result.getBody();
    }

    static Stream<Arguments> materials() {
        return Stream.of(Arguments.of("articles", ARTICLE), Arguments.of("videos", VIDEO),
                Arguments.of("podcasts", PODCAST));
    }

    @ParameterizedTest
    @MethodSource("materials")
    void lifecycle(String collection, String body) throws Exception {
        var created = request(HttpMethod.POST, collection, body, 201);
        var path = collection + "/" + created.required("id").asLong();
        assertEquals(created, request(HttpMethod.GET, path, null, 200));
        assertTrue(request(HttpMethod.GET, collection, null, 200).findValues("id").contains(created.get("id")));
        var update = (ObjectNode) mapper.readTree(body);
        update.put("title", "Edited");
        var edited = request(HttpMethod.PUT, path, update.toString(), 200);
        assertEquals("Edited", edited.path("title").asText());
        assertEquals(edited, request(HttpMethod.GET, path, null, 200));
        update.put("title", "  ");
        request(HttpMethod.PUT, path, update.toString(), 400);
        assertEquals(edited, request(HttpMethod.GET, path, null, 200));
        assertNull(request(HttpMethod.DELETE, path, null, 204));
        assertFalse(request(HttpMethod.GET, collection, null, 200).findValues("id").contains(created.get("id")));
        request(HttpMethod.GET, path, null, 404);
        request(HttpMethod.PUT, path, body, 404);
        request(HttpMethod.DELETE, path, null, 404);
    }

    @Test
    void replacesClearsAndDeletesEpisodes() throws Exception {
        var podcast = request(HttpMethod.POST, "podcasts", PODCAST, 201);
        long id = podcast.get("id").asLong();
        String path = "podcasts/" + id;
        assertEquals(1, podcast.at("/episodes/0/number").asInt());
        var input = (ObjectNode) mapper.readTree(PODCAST);
        var episodes = input.withArray("episodes");
        ((ObjectNode) episodes.get(1)).put("number", 2);
        request(HttpMethod.PUT, path, input.toString(), 400);
        assertEquals(podcast, request(HttpMethod.GET, path, null, 200));
        ((ObjectNode) episodes.get(1)).put("number", 3);
        ((ObjectNode) episodes.get(0)).put("title", "Edited");
        var edited = request(HttpMethod.PUT, path, input.toString(), 200);
        assertEquals("Edited", edited.at("/episodes/0/title").asText());
        assertEquals(3, edited.at("/episodes/1/number").asInt());
        assertEquals(edited, request(HttpMethod.GET, path, null, 200));
        episodes.removeAll();
        request(HttpMethod.PUT, path, input.toString(), 200);
        assertEquals(0, request(HttpMethod.GET, path, null, 200).get("episodes").size());
        request(HttpMethod.PUT, path, PODCAST, 200);
        request(HttpMethod.DELETE, path, null, 204);
        assertEquals(0, jdbc.queryForObject("select count(*) from episodes where podcast_id=?", Integer.class, id));
    }

    @Test
    void concurrentPodcastUpdatesEachReplaceTheWholeEpisodeList() throws Exception {
        var podcast = request(HttpMethod.POST, "podcasts", """
                {"title":"News","episodes":[]}
                """, 201);
        String path = "podcasts/" + podcast.required("id").asLong();
        var first = (ObjectNode) mapper.readTree(PODCAST);
        first.withArray("episodes").remove(0);
        var second = (ObjectNode) mapper.readTree(PODCAST);
        second.withArray("episodes").remove(1);
        var start = new CyclicBarrier(2);
        try (var executor = Executors.newFixedThreadPool(2)) {
            var firstUpdate = executor.submit(() -> {
                start.await(5, TimeUnit.SECONDS);
                return request(HttpMethod.PUT, path, first.toString(), 200);
            });
            var secondUpdate = executor.submit(() -> {
                start.await(5, TimeUnit.SECONDS);
                return request(HttpMethod.PUT, path, second.toString(), 200);
            });
            var firstResponse = firstUpdate.get(10, TimeUnit.SECONDS);
            var secondResponse = secondUpdate.get(10, TimeUnit.SECONDS);
            assertEquals(first.get("episodes"), firstResponse.get("episodes"));
            assertEquals(second.get("episodes"), secondResponse.get("episodes"));
            var stored = request(HttpMethod.GET, path, null, 200);
            assertTrue(stored.equals(firstResponse) || stored.equals(secondResponse));
        }
    }

    @Test
    void listsPodcastsWithEmptyAndOrderedEpisodeLists() {
        var empty = request(HttpMethod.POST, "podcasts", """
                {"title":"Empty","episodes":[]}
                """, 201);
        var populated = request(HttpMethod.POST, "podcasts", PODCAST, 201);
        var list = request(HttpMethod.GET, "podcasts", null, 200);
        var created = StreamSupport.stream(list.spliterator(), false)
                .filter(item -> item.get("id").equals(empty.get("id")) || item.get("id").equals(populated.get("id")))
                .toList();
        assertEquals(2, created.size());
        assertTrue(created.contains(empty));
        assertTrue(created.contains(populated));
        assertEquals(1, populated.at("/episodes/0/number").asInt());
    }

    @ParameterizedTest
    @ValueSource(strings = {" {}", " invalid"})
    void rejectsTrailingContentWithoutUpdatingArticle(String suffix) {
        var article = request(HttpMethod.POST, "articles", ARTICLE, 201);
        String path = "articles/" + article.required("id").asLong();
        request(HttpMethod.PUT, path, ARTICLE.replace("News", "Edited") + suffix, 400);
        assertEquals(article, request(HttpMethod.GET, path, null, 200));
    }

    @ParameterizedTest
    @ValueSource(strings = {"123", "1.5", "true"})
    void rejectsNonStringTextFields(String value) {
        request(HttpMethod.POST, "articles", ARTICLE.replace("\"News\"", value), 400);
        request(HttpMethod.POST, "podcasts", PODCAST.replace("\"Second\"", value), 400);
    }

    @ParameterizedTest
    @ValueSource(strings = {"[2026,1,1]", "\"2026-01-01T00:00:00\"", "\"2026-1-1\"", "\" 2026-01-01\""})
    void rejectsDatesOutsideThePublicationDateFormat(String value) {
        request(HttpMethod.POST, "articles", ARTICLE.replace("\"2026-01-01\"", value), 400);
    }

    @Test
    void returnsCommonErrorsAndHeadersForUnsupportedRequests() {
        var headers = new HttpHeaders();
        headers.setContentType(MediaType.TEXT_PLAIN);
        var unsupportedMedia = client.exchange("/api/articles", HttpMethod.POST,
                new HttpEntity<>(ARTICLE, headers), JsonNode.class);
        assertEquals(HttpStatus.UNSUPPORTED_MEDIA_TYPE, unsupportedMedia.getStatusCode());
        assertTrue(unsupportedMedia.getHeaders().getAccept().contains(MediaType.APPLICATION_JSON));
        assertEquals(415, unsupportedMedia.getBody().path("status").asInt());
        assertFalse(unsupportedMedia.getBody().path("message").asText().isBlank());

        var unsupportedMethod = client.exchange("/api/articles", HttpMethod.DELETE, HttpEntity.EMPTY, JsonNode.class);
        assertEquals(HttpStatus.METHOD_NOT_ALLOWED, unsupportedMethod.getStatusCode());
        assertTrue(unsupportedMethod.getHeaders().getAllow().contains(HttpMethod.POST));
        assertEquals(405, unsupportedMethod.getBody().path("status").asInt());
        assertFalse(unsupportedMethod.getBody().path("message").asText().isBlank());
    }

    @Test
    void rejectsMalformedAndInvalidFields() {
        request(HttpMethod.POST, "articles", "{", 400);
        request(HttpMethod.POST, "articles", "{}", 400);
        request(HttpMethod.POST, "articles", ARTICLE.replace("2026-01-01", "2026-02-30"), 400);
        request(HttpMethod.POST, "videos", VIDEO.replace("https://example.org/video", "/video"), 400);
        request(HttpMethod.POST, "videos", VIDEO.replace("60", "0"), 400);
        request(HttpMethod.POST, "videos", VIDEO.replace("60", "1.5"), 400);
        request(HttpMethod.POST, "podcasts", PODCAST.replace("\"number\":2", "\"number\":0"), 400);
        request(HttpMethod.POST, "podcasts", PODCAST.replace("https:", "ftp:"), 400);
    }
}
