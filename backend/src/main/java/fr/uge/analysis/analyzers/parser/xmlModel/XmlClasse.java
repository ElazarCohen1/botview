package fr.uge.analysis.analyzers.parser.xmlModel;

import io.micronaut.core.annotation.Introspected;
import tools.jackson.dataformat.xml.annotation.JacksonXmlProperty;

import java.util.List;
import java.util.Objects;

@Introspected
public record XmlClasse(
        @JacksonXmlProperty(isAttribute = true)
        String name,

        @JacksonXmlProperty(localName = "method")
        List<XmlMethod> methodes
) {

    public XmlClasse{
        Objects.requireNonNull(name);
    }

}
