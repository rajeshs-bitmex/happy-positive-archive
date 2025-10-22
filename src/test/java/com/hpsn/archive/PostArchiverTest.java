package com.hpsn.archive;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.*;

import java.util.List;
import java.util.Optional;

/**
 * Test suite for PostArchiver using JUnit Jupiter.
 * Demonstrates various JUnit 5 features including nested tests,
 * parameterized tests, and display names.
 */
@DisplayName("PostArchiver Test Suite")
class PostArchiverTest {

    private PostArchiver archiver;

    @BeforeEach
    void setUp() {
        archiver = new PostArchiver();
    }

    @Nested
    @DisplayName("When archiving posts")
    class ArchivingPosts {

        @Test
        @DisplayName("should successfully archive a valid post")
        void shouldArchiveValidPost() {
            // Given
            String content = "What a beautiful day! Feeling grateful!";
            String author = "happyuser123";

            // When
            PostArchiver.ArchivedPost post = archiver.archivePost(content, author);

            // Then
            assertNotNull(post);
            assertEquals(content, post.content());
            assertEquals(author, post.author());
            assertNotNull(post.id());
            assertNotNull(post.archivedAt());
        }

        @Test
        @DisplayName("should increment archive size when posts are added")
        void shouldIncrementArchiveSize() {
            // Given
            assertEquals(0, archiver.getArchiveSize());

            // When
            archiver.archivePost("Happy post 1", "user1");
            archiver.archivePost("Happy post 2", "user2");

            // Then
            assertEquals(2, archiver.getArchiveSize());
        }

        @Test
        @DisplayName("should generate unique IDs for each post")
        void shouldGenerateUniqueIds() {
            // When
            PostArchiver.ArchivedPost post1 = archiver.archivePost("First post", "user1");
            PostArchiver.ArchivedPost post2 = archiver.archivePost("Second post", "user2");

            // Then
            assertNotEquals(post1.id(), post2.id());
        }
    }

    @Nested
    @DisplayName("When validating input")
    class InputValidation {

        @ParameterizedTest
        @NullAndEmptySource
        @ValueSource(strings = {"  ", "\t", "\n"})
        @DisplayName("should throw exception for invalid content")
        void shouldThrowExceptionForInvalidContent(String invalidContent) {
            // When & Then
            IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> archiver.archivePost(invalidContent, "validAuthor")
            );

            assertTrue(exception.getMessage().contains("content"));
        }

        @ParameterizedTest
        @NullAndEmptySource
        @ValueSource(strings = {"  ", "\t", "\n"})
        @DisplayName("should throw exception for invalid author")
        void shouldThrowExceptionForInvalidAuthor(String invalidAuthor) {
            // When & Then
            IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> archiver.archivePost("Valid content", invalidAuthor)
            );

            assertTrue(exception.getMessage().contains("Author"));
        }
    }

    @Nested
    @DisplayName("When retrieving posts")
    class RetrievingPosts {

        @Test
        @DisplayName("should return empty list when archive is empty")
        void shouldReturnEmptyListWhenEmpty() {
            // When
            List<PostArchiver.ArchivedPost> posts = archiver.getAllPosts();

            // Then
            assertNotNull(posts);
            assertTrue(posts.isEmpty());
        }

        @Test
        @DisplayName("should return all archived posts")
        void shouldReturnAllArchivedPosts() {
            // Given
            archiver.archivePost("Post 1", "user1");
            archiver.archivePost("Post 2", "user2");
            archiver.archivePost("Post 3", "user3");

            // When
            List<PostArchiver.ArchivedPost> posts = archiver.getAllPosts();

            // Then
            assertEquals(3, posts.size());
        }

        @Test
        @DisplayName("should find post by ID when it exists")
        void shouldFindPostById() {
            // Given
            PostArchiver.ArchivedPost archived = archiver.archivePost("Test post", "testuser");

            // When
            Optional<PostArchiver.ArchivedPost> found = archiver.findById(archived.id());

            // Then
            assertTrue(found.isPresent());
            assertEquals(archived.id(), found.get().id());
            assertEquals(archived.content(), found.get().content());
        }

        @Test
        @DisplayName("should return empty when post ID does not exist")
        void shouldReturnEmptyWhenIdNotFound() {
            // Given
            archiver.archivePost("Test post", "testuser");

            // When
            Optional<PostArchiver.ArchivedPost> found = archiver.findById("NON-EXISTENT-ID");

            // Then
            assertFalse(found.isPresent());
        }
    }

    @Test
    @DisplayName("Archive should preserve post immutability")
    void shouldPreservePostImmutability() {
        // Given
        PostArchiver.ArchivedPost post = archiver.archivePost("Original content", "author");

        // When - get posts from archive
        List<PostArchiver.ArchivedPost> posts = archiver.getAllPosts();

        // Then - returned list should be independent
        posts.clear();
        assertEquals(1, archiver.getArchiveSize(),
            "Archive should not be affected by modifications to returned list");
    }
}
