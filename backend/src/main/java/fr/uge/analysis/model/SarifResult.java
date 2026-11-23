package fr.uge.analysis.model;

import io.micronaut.serde.annotation.Serdeable;

import java.util.List;
import java.util.Map;
import java.util.Objects;

@Serdeable
public record SarifResult(Map<String, String> message, List<Map<String, Map<String, Map<String, String>>> > locations) {
    public SarifResult {
        Objects.requireNonNull(message);
        Objects.requireNonNull(locations);
    }
}
