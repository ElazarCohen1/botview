package fr.uge.analysis.analyzers.parser.xmlModel;

import io.micronaut.core.annotation.Introspected;
import tools.jackson.dataformat.xml.annotation.JacksonXmlProperty;

import java.util.List;
import java.util.Objects;

@Introspected
public record XmlMethod(
        @JacksonXmlProperty(isAttribute = true)
        int line,

        @JacksonXmlProperty(localName = "counter")
        List<XmlCounter> counters
) {

    public  XmlMethod{

    }
}
