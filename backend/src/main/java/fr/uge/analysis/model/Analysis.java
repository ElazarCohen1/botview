package fr.uge.analysis.model;

import io.micronaut.serde.annotation.Serdeable;
import jakarta.validation.constraints.NotNull;

@Serdeable
public record Analysis(int id,
                       @NotNull String tool,
                       @NotNull String result,
                       @NotNull AnalysisStatus status) {
}
