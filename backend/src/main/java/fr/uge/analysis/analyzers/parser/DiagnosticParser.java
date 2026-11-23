package fr.uge.analysis.analyzers.parser;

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
    public List<Diagnostic> parseSarif(String report) throws IOException {
        Objects.requireNonNull(report);
        var diagnostics = new ArrayList<Diagnostic>();
        var sarifReport = mapper.readValue(report, SarifsReport.class);
        if(sarifReport == null){
            return  List.of();
        }
        for(var run : sarifReport.runs()){
            for(var elem : run.results()){
                var message = elem.message().get("text");
                for(var location : elem.locations()){
                    var line = location.get("physicalLocation").get("region").get("startLine");
                    var fileName = location.get("physicalLocation").get("artifactLocation").get("uri");
                    var diagnostic = new Diagnostic(fileName, Integer.parseInt(line), Severity.WARNING,message);
                    diagnostics.add(diagnostic);
                }
            }

        }
        return diagnostics;
    }

}

