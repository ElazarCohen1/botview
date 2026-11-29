package fr.uge.analysis.analyzers.parser.model;

import io.micronaut.serde.annotation.Serdeable;

import java.util.List;
import java.util.Objects;
@Serdeable
public record SarifsReport(List<SarifRun> runs) {

    public SarifsReport {
        Objects.requireNonNull(runs);
    }
}
