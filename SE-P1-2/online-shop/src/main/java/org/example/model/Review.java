package org.example.model;

import java.time.LocalDateTime;
import java.util.Objects;

public class Review {

    private static final int MAX_TEXT_LENGTH = 500;

    private final long id;
    private final long authorId;
    private final String authorName;
    private final String text;
    private final LocalDateTime createdAt;

    public Review(long id, User author, String text) {
        String reviewText = Validation.requireNonBlank(text, "Review text");
        if (reviewText.length() > MAX_TEXT_LENGTH) {
            throw new IllegalArgumentException(
                    "Review text cannot be longer than " + MAX_TEXT_LENGTH + " characters");
        }
        this.id = id;
        this.authorId = author.getId();
        this.authorName = author.getPublicName();
        this.text = reviewText;
        this.createdAt = LocalDateTime.now();
    }

    public long getId() {
        return id;
    }

    public long getAuthorId() {
        return authorId;
    }

    public String getAuthorName() {
        return authorName;
    }

    public String getText() {
        return text;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    @Override
    public boolean equals(Object other) {
        return other instanceof Review review && id == review.id;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}
