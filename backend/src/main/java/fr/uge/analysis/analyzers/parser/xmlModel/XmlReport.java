package fr.uge.analysis.analyzers.parser.xmlModel;

import io.micronaut.core.annotation.Introspected;
import tools.jackson.dataformat.xml.annotation.JacksonXmlProperty;
import tools.jackson.dataformat.xml.annotation.JacksonXmlRootElement;

import java.util.List;
import java.util.Objects;

@Introspected
@JacksonXmlRootElement(localName = "report")
public record XmlReport(
        @JacksonXmlProperty(localName = "package")List<XmlPackage> packages
        ) {

    public XmlReport{
        Objects.requireNonNull(packages);
    }
}
