package fr.uge.review.model;

import io.micronaut.serde.annotation.Serdeable;

import java.util.List;

@Serdeable
public record ReviewLine(int id, int lineNumber, ChangeStatus status,
                         String oldValue, String newValue,
                         List<ReviewComment> comments) {
}
