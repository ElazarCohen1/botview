package fr.uge.analysis.analyzers.parser.model;

import io.micronaut.serde.annotation.Serdeable;

import java.util.Objects;

@Serdeable
public record SarifMessage(String text) {
    public SarifMessage{
        Objects.requireNonNull(text);
    }
}
