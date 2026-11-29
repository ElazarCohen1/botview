package fr.uge.analysis.analyzers.parser;

import fr.uge.analysis.analyzers.parser.model.SarifLocations;
import fr.uge.analysis.analyzers.parser.model.SarifsReport;
import fr.uge.analysis.model.*;
import io.micronaut.serde.ObjectMapper;
import jakarta.inject.Singleton;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Singleton
public class DiagnosticParser {

    private  final ObjectMapper mapper;


    public  DiagnosticParser(ObjectMapper mapper){
        Objects.requireNonNull(mapper);
        this.mapper = mapper;
        super();
    }


    private Diagnostic getDiagnostic(SarifLocations location, String message){
        var physicalLocation = location.physicalLocation();
        Diagnostic diagnostic = null;
        if(physicalLocation != null){
            var line = physicalLocation.get("region").get("startLine");
            var fileName = physicalLocation.get("artifactLocation").get("uri");
            diagnostic = new Diagnostic(fileName, Integer.parseInt(line), Severity.WARNING,message);
        }else if(location.logicalLocations() != null && !location.logicalLocations().isEmpty()){
            var name = location.logicalLocations().getFirst().get("fullyQualifiedName");
            diagnostic = new Diagnostic("", -1, Severity.WARNING, name+" :  "+ message);
        }
        return diagnostic;
    }
    public List<Diagnostic> parseSarif(String report) throws IOException {
        Objects.requireNonNull(report);
        var diagnostics = new ArrayList<Diagnostic>();
        var sarifReport = mapper.readValue(report, SarifsReport.class);
        if(sarifReport == null || sarifReport.runs().isEmpty()){
            return  List.of();
        }
        var run = sarifReport.runs().getFirst();
        for(var elem : run.results()){
            var message = elem.message().text();
            for(var location : elem.locations()){
            var diagnostic = getDiagnostic(location, message);
            if(diagnostic != null){
                diagnostics.add(diagnostic);
            }
            }

        }
        return diagnostics;
    }
}

