package fr.uge.analysis.analyzers.parser.satifModel;

import io.micronaut.serde.annotation.Serdeable;

import java.util.List;
import java.util.Objects;

@Serdeable
public record SarifResult(SarifMessage message, List<SarifLocations> locations) {
    public SarifResult {
        Objects.requireNonNull(message);
        Objects.requireNonNull(locations);
    }
}
