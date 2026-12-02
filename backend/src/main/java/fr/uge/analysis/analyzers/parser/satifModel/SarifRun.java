package fr.uge.analysis.analyzers.parser.satifModel;

import io.micronaut.serde.annotation.Serdeable;

import java.util.List;
import java.util.Objects;
@Serdeable
public record SarifRun(List<SarifResult> results) {
    public SarifRun {
        Objects.requireNonNull(results);
    }
}
