package com.example.tutoring.dto;

import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlElementWrapper;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlProperty;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlRootElement;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.util.List;

@JacksonXmlRootElement(localName = "student")
public record StudentData(Long id, String fullName, Integer grade, String targetExam, Long tutorId) {

    @JacksonXmlRootElement(localName = "student")
    public record Input(
            @NotBlank @Size(max = 255) String fullName,
            @NotNull @Positive Integer grade,
            @Size(max = 255) String targetExam,
            @Positive Long tutorId) {
    }

    @JacksonXmlRootElement(localName = "students")
    public record Collection(
            @JacksonXmlElementWrapper(useWrapping = false)
            @JacksonXmlProperty(localName = "student")
            List<StudentData> students) {
    }
}
