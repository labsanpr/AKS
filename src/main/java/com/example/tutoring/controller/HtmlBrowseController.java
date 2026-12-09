package com.example.tutoring.controller;

import com.example.tutoring.service.ResourceNotFoundException;
import com.example.tutoring.service.StudentService;
import com.example.tutoring.service.TutorService;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.core.io.ClassPathResource;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.converter.xml.MappingJackson2XmlHttpMessageConverter;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import javax.xml.XMLConstants;
import javax.xml.transform.Templates;
import javax.xml.transform.TransformerException;
import javax.xml.transform.TransformerFactory;
import javax.xml.transform.stream.StreamResult;
import javax.xml.transform.stream.StreamSource;
import java.io.IOException;
import java.io.StringReader;
import java.io.StringWriter;

@RestController
@RequestMapping(path = "/browse", produces = MediaType.TEXT_HTML_VALUE + ";charset=UTF-8")
public class HtmlBrowseController {
    private final StudentService students;
    private final TutorService tutors;
    private final ObjectMapper xml;
    private final Templates stylesheet;

    public HtmlBrowseController(StudentService students, TutorService tutors,
                                MappingJackson2XmlHttpMessageConverter converter)
            throws IOException, TransformerException {
        this.students = students;
        this.tutors = tutors;
        this.xml = converter.getObjectMapper();

        TransformerFactory factory = TransformerFactory.newInstance();
        factory.setFeature(XMLConstants.FEATURE_SECURE_PROCESSING, true);
        factory.setAttribute(XMLConstants.ACCESS_EXTERNAL_DTD, "");
        factory.setAttribute(XMLConstants.ACCESS_EXTERNAL_STYLESHEET, "");
        try (var source = new ClassPathResource("static/xsl/tutoring.xsl").getInputStream()) {
            stylesheet = factory.newTemplates(new StreamSource(source));
        }
    }

    @GetMapping("/students")
    public String students(HttpServletRequest request) throws IOException, TransformerException {
        return render(students.listData(), request);
    }

    @GetMapping("/students/{id}")
    public String student(@PathVariable Long id, HttpServletRequest request) throws IOException, TransformerException {
        try {
            return render(students.getData(id), request);
        } catch (ResourceNotFoundException ex) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, ex.getMessage());
        }
    }

    @GetMapping("/tutors")
    public String tutors(HttpServletRequest request) throws IOException, TransformerException {
        return render(tutors.listData(), request);
    }

    @GetMapping("/tutors/{id}")
    public String tutor(@PathVariable Long id, HttpServletRequest request) throws IOException, TransformerException {
        try {
            return render(tutors.getData(id), request);
        } catch (ResourceNotFoundException ex) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, ex.getMessage());
        }
    }

    private String render(Object data, HttpServletRequest request) throws IOException, TransformerException {
        var output = new StringWriter();
        var transformer = stylesheet.newTransformer();
        transformer.setParameter("base", request.getContextPath() + "/browse");
        transformer.setParameter("suffix", "");
        transformer.transform(new StreamSource(new StringReader(xml.writeValueAsString(data))), new StreamResult(output));
        return output.toString();
    }
}
