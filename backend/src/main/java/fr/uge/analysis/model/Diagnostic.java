package fr.uge.analysis.model;

import io.micronaut.serde.annotation.Serdeable;
import jakarta.validation.constraints.NotNull;

@Serdeable
public record Diagnostic(
        @NotNull String file,
        int line,
        @NotNull Severity severity,
        @NotNull String message) {
}
