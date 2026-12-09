package com.example.tutoring.rest;

import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.dataformat.xml.XmlFactory;
import com.fasterxml.jackson.dataformat.xml.XmlMapper;
import com.fasterxml.jackson.dataformat.xml.ser.ToXmlGenerator;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.converter.xml.MappingJackson2XmlHttpMessageConverter;
import org.springframework.http.converter.json.Jackson2ObjectMapperBuilder;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import javax.xml.stream.XMLInputFactory;
import javax.xml.stream.XMLStreamException;
import java.io.IOException;

@Configuration(proxyBeanMethods = false)
public class XmlConfiguration {
    @Bean
    MappingJackson2XmlHttpMessageConverter xmlConverter() {
        XMLInputFactory input = XMLInputFactory.newFactory();
        input.setProperty(XMLInputFactory.SUPPORT_DTD, false);
        input.setProperty(XMLInputFactory.IS_SUPPORTING_EXTERNAL_ENTITIES, false);

        XmlMapper mapper = Jackson2ObjectMapperBuilder.xml()
                .factory(XmlFactory.builder().xmlInputFactory(input).build())
                .build();
        return new MappingJackson2XmlHttpMessageConverter(mapper) {
            @Override
            protected void writePrefix(JsonGenerator generator, Object value) throws IOException {
                String contextPath = "";
                if (RequestContextHolder.getRequestAttributes() instanceof ServletRequestAttributes attributes) {
                    contextPath = attributes.getRequest().getContextPath();
                }

                ToXmlGenerator xml = (ToXmlGenerator) generator;
                try {
                    xml.getStaxWriter().writeProcessingInstruction("xml-stylesheet",
                            "type=\"text/xsl\" href=\"" + contextPath + "/xsl/tutoring.xsl\"");
                } catch (XMLStreamException ex) {
                    throw new IOException("Unable to write the stylesheet instruction", ex);
                }
            }
        };
    }
}
