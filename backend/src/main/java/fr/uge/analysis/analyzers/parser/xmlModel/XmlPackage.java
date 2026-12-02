package fr.uge.analysis.analyzers.parser.xmlModel;

import io.micronaut.core.annotation.Introspected;
import tools.jackson.dataformat.xml.annotation.JacksonXmlProperty;
import java.util.List;
import java.util.Objects;

@Introspected
public record XmlPackage(
        @JacksonXmlProperty(localName = "class") List<XmlClasse> classes
) {

    public  XmlPackage{
        Objects.requireNonNull(classes);
    }
}
