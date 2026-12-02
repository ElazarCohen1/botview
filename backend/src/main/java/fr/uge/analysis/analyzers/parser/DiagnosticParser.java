package fr.uge.analysis.analyzers.parser;


import fr.uge.analysis.model.Diagnostic;
import jakarta.inject.Singleton;

import java.io.IOException;
import java.util.List;
import java.util.Objects;

@Singleton
public class DiagnosticParser {
    private final SarifParser sarifParser;
    private final  XmlParser xmlParser;

    public DiagnosticParser(SarifParser sarifParse, XmlParser xmlParser){
        this.sarifParser = sarifParse;
        this.xmlParser = xmlParser;
        Objects.requireNonNull(sarifParse);
        Objects.requireNonNull(xmlParser);
        super();
    }

    public List<Diagnostic> parseSarif(String report) throws IOException {
        return  sarifParser.parseSarif(report);
    }

    public List<Diagnostic> parseXml(String report){
        return xmlParser.parseXml(report);
    }
}
