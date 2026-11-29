package fr.uge.analysis.analyzers.parser.model;

import io.micronaut.serde.annotation.Serdeable;

import java.util.List;
import java.util.Map;
import java.util.Objects;

@Serdeable
public record SarifLocations(Map<String, Map<String, String>> physicalLocation, List<Map<String, String>> logicalLocations) {


}
