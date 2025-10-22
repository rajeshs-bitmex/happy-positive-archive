package com.hpsn.archive;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Service for archiving positive posts from the Happy Positive Social Network.
 * Preserves joyful content before it disappears from the live site.
 */
public class PostArchiver {

    private final List<ArchivedPost> archive;

    public PostArchiver() {
        this.archive = new ArrayList<>();
    }

    /**
     * Archives a post for permanent preservation.
     *
     * @param content the content of the post
     * @param author the author of the post
     * @return the archived post with metadata
     */
    public ArchivedPost archivePost(String content, String author) {
        if (content == null || content.trim().isEmpty()) {
            throw new IllegalArgumentException("Post content cannot be empty");
        }
        if (author == null || author.trim().isEmpty()) {
            throw new IllegalArgumentException("Author cannot be empty");
        }

        ArchivedPost post = new ArchivedPost(
            generateId(),
            content,
            author,
            LocalDateTime.now()
        );

        archive.add(post);
        return post;
    }

    /**
     * Retrieves all archived posts.
     *
     * @return list of all archived posts
     */
    public List<ArchivedPost> getAllPosts() {
        return new ArrayList<>(archive);
    }

    /**
     * Finds a post by its ID.
     *
     * @param id the post ID
     * @return the archived post if found
     */
    public Optional<ArchivedPost> findById(String id) {
        return archive.stream()
            .filter(post -> post.id().equals(id))
            .findFirst();
    }

    /**
     * Gets the total number of archived posts.
     *
     * @return the count of archived posts
     */
    public int getArchiveSize() {
        return archive.size();
    }

    private String generateId() {
        return "POST-" + System.currentTimeMillis() + "-" + archive.size();
    }

    /**
     * Record representing an archived post.
     */
    public record ArchivedPost(
        String id,
        String content,
        String author,
        LocalDateTime archivedAt
    ) {}
}
