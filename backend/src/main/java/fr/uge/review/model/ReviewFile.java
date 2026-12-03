package fr.uge.review.model;

import io.micronaut.serde.annotation.Serdeable;

import java.util.List;

@Serdeable
public record ReviewFile(int id, String path, ChangeStatus status, List<ReviewLine> lines) {
}