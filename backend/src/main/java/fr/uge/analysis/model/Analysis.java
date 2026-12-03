package fr.uge.analysis.model;

import jakarta.validation.constraints.NotNull;

public record Analysis(int id,
                       @NotNull String tool,
                       @NotNull String result,
                       @NotNull AnalysisStatus status) {
}
