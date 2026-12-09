package com.example.tutoring.dto;

import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlElementWrapper;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlProperty;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlRootElement;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.util.List;

@JacksonXmlRootElement(localName = "tutor")
public record TutorData(
        Long id, String fullName, String subject, BigDecimal hourlyRate, Integer experienceYears,
        @JacksonXmlElementWrapper(localName = "studentIds")
        @JacksonXmlProperty(localName = "studentId")
        List<Long> studentIds) {

    @JacksonXmlRootElement(localName = "tutor")
    public record Input(
            @NotBlank @Size(max = 255) String fullName,
            @NotBlank @Size(max = 255) String subject,
            @NotNull @PositiveOrZero @Digits(integer = 10, fraction = 2) BigDecimal hourlyRate,
            @NotNull @PositiveOrZero Integer experienceYears) {
    }

    @JacksonXmlRootElement(localName = "tutors")
    public record Collection(
            @JacksonXmlElementWrapper(useWrapping = false)
            @JacksonXmlProperty(localName = "tutor")
            List<TutorData> tutors) {
    }
}
