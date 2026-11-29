package fr.uge.analysis.analyzers.parser.model;

import io.micronaut.serde.annotation.Serdeable;

import java.util.List;
import java.util.Map;
import java.util.Objects;

@Serdeable
public record SarifResult(SarifMessage message, List<SarifLocations> locations) {
    public SarifResult {
        Objects.requireNonNull(message);
        Objects.requireNonNull(locations);
    }
}
