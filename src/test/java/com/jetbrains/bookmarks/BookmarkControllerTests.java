package com.jetbrains.bookmarks;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.resttestclient.autoconfigure.AutoConfigureRestTestClient;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.test.web.servlet.client.ExchangeResult;
import org.springframework.test.web.servlet.client.RestTestClient;

import java.time.Instant;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureRestTestClient
@Sql("/test-data.sql")
class BookmarkControllerTests {

    record BookmarkResponse(Long id, String title, String url, Instant createdAt) {}

    @Autowired
    RestTestClient restTestClient;

    @Test
    void shouldGetAllBookmarks() {
        BookmarkResponse[] bookmarks = restTestClient
                .get()
                .uri("/api/bookmarks")
                .exchange()
                .expectStatus()
                .isOk()
                .returnResult(BookmarkResponse[].class)
                .getResponseBody();

        assertThat(bookmarks).isNotNull();
        assertThat(bookmarks).hasSize(3);
    }

    @Test
    void shouldGetBookmarkById() {
        BookmarkResponse bookmark = restTestClient
                .get()
                .uri("/api/bookmarks/{id}", 1)
                .exchange()
                .expectStatus()
                .isOk()
                .returnResult(BookmarkResponse.class)
                .getResponseBody();

        assertThat(bookmark).isNotNull();
        assertThat(bookmark.id()).isEqualTo(1L);
        assertThat(bookmark.title()).isEqualTo("SivaLabs Blog");
        assertThat(bookmark.url()).isEqualTo("https://sivalabs.in");
    }

    @Test
    void shouldReturn404WhenBookmarkNotFound() {
        restTestClient
                .get()
                .uri("/api/bookmarks/{id}", 9999)
                .exchange()
                .expectStatus()
                .isNotFound();
    }

    @Test
    void shouldCreateBookmark() {
        restTestClient
                .post()
                .uri("/api/bookmarks")
                .contentType(MediaType.APPLICATION_JSON)
                .body("""
                        {
                          "title": "New Bookmark",
                          "url": "https://newbookmark.com"
                        }
                        """)
                .exchange()
                .expectStatus()
                .isCreated();
    }

    @Test
    void shouldNotCreateBookmarkWithoutTitle() {
        ExchangeResult result = restTestClient
                .post()
                .uri("/api/bookmarks")
                .contentType(MediaType.APPLICATION_JSON)
                .body("""
                        {
                          "title": "",
                          "url": "https://example.com"
                        }
                        """)
                .exchange()
                .expectStatus()
                .isBadRequest()
                .returnResult();

        String responseJson = new String(result.getResponseBodyContent());
        assertThat(responseJson).contains("Title is required");
    }

    @Test
    void shouldNotCreateBookmarkWithoutUrl() {
        ExchangeResult result = restTestClient
                .post()
                .uri("/api/bookmarks")
                .contentType(MediaType.APPLICATION_JSON)
                .body("""
                        {
                          "title": "Some Title",
                          "url": ""
                        }
                        """)
                .exchange()
                .expectStatus()
                .isBadRequest()
                .returnResult();

        String responseJson = new String(result.getResponseBodyContent());
        assertThat(responseJson).contains("Url is required");
    }

    @Test
    void shouldUpdateBookmark() {
        restTestClient
                .put()
                .uri("/api/bookmarks/{id}", 1)
                .contentType(MediaType.APPLICATION_JSON)
                .body("""
                        {
                          "title": "Updated Title",
                          "url": "https://updated.com"
                        }
                        """)
                .exchange()
                .expectStatus()
                .isNoContent();
    }

    @Test
    void shouldReturn404WhenUpdatingNonExistentBookmark() {
        restTestClient
                .put()
                .uri("/api/bookmarks/{id}", 9999)
                .contentType(MediaType.APPLICATION_JSON)
                .body("""
                        {
                          "title": "Updated Title",
                          "url": "https://updated.com"
                        }
                        """)
                .exchange()
                .expectStatus()
                .isNotFound();
    }

    @Test
    void shouldNotUpdateBookmarkWithoutTitle() {
        ExchangeResult result = restTestClient
                .put()
                .uri("/api/bookmarks/{id}", 1)
                .contentType(MediaType.APPLICATION_JSON)
                .body("""
                        {
                          "title": "",
                          "url": "https://updated.com"
                        }
                        """)
                .exchange()
                .expectStatus()
                .isBadRequest()
                .returnResult();

        String responseJson = new String(result.getResponseBodyContent());
        assertThat(responseJson).contains("Title is required");
    }

    @Test
    void shouldDeleteBookmark() {
        restTestClient
                .delete()
                .uri("/api/bookmarks/{id}", 1)
                .exchange()
                .expectStatus()
                .isOk();
    }

    @Test
    void shouldReturn404WhenDeletingNonExistentBookmark() {
        restTestClient
                .delete()
                .uri("/api/bookmarks/{id}", 9999)
                .exchange()
                .expectStatus()
                .isNotFound();
    }
}
