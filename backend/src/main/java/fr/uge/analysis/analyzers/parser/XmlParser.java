package fr.uge.analysis.analyzers.parser;

import fr.uge.analysis.analyzers.parser.xmlModel.XmlReport;
import fr.uge.analysis.model.Diagnostic;
import fr.uge.analysis.model.Severity;
import jakarta.inject.Singleton;
import tools.jackson.dataformat.xml.XmlMapper;

import java.util.ArrayList;
import java.util.List;



@Singleton
public class XmlParser {

    private  List<Diagnostic> getDiagnostics(XmlReport xmlReport){
        var diagnostics = new ArrayList<Diagnostic>();
        for(var pack : xmlReport.packages()){
            for(var classe : pack.classes()){
                if(classe.methodes() != null){
                    for ( var methode : classe.methodes()){
                        for( var counter : methode.counters()){
                            if(counter.type().equals("METHOD") && counter.missed() == 1){
                                diagnostics.add(
                                        new Diagnostic(classe.name(), methode.line(), Severity.WARNING, "The method is not covered by tests")
                                );}
                        }
                    }
                }
            }
        }
        return diagnostics;
    }

    public List<Diagnostic> parseXml(String report){
        var mapper = XmlMapper.builder().defaultUseWrapper(false).build();
        var xmlReport = mapper.readValue(report, XmlReport.class);
        return getDiagnostics(xmlReport);
    }


}
