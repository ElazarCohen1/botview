package fr.uge.analysis.analyzers.parser.xmlModel;

import tools.jackson.dataformat.xml.annotation.JacksonXmlProperty;

import java.util.Objects;

public record XmlCounter(
        @JacksonXmlProperty(isAttribute = true)
        String type,
        @JacksonXmlProperty(isAttribute = true)
        int missed

) {

    public  XmlCounter{
        Objects.requireNonNull(type);
    }
}
