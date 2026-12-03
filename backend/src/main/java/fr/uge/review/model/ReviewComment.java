package fr.uge.review.model;

import io.micronaut.serde.annotation.Serdeable;

@Serdeable
public record ReviewComment(int id, String message, boolean humanFlag) {
}
