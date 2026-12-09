package com.example.tutoring.rest;

import com.example.tutoring.service.ResourceNotFoundException;
import com.fasterxml.jackson.dataformat.xml.annotation.JacksonXmlRootElement;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

@RestControllerAdvice(assignableTypes = {StudentRestController.class, TutorRestController.class})
public class ApiErrors {
    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ErrorData> missing(ResourceNotFoundException ex) {
        return error(HttpStatus.NOT_FOUND, ex.getMessage());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorData> invalid(MethodArgumentNotValidException ex) {
        var field = ex.getBindingResult().getFieldError();
        String message = field == null ? "Проверьте значения полей." : "Недопустимое значение поля " + field.getField();
        return error(HttpStatus.BAD_REQUEST, message);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErrorData> unreadable() {
        return error(HttpStatus.BAD_REQUEST, "Проверьте формат и типы полей в теле запроса.");
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ErrorData> invalidId() {
        return error(HttpStatus.BAD_REQUEST, "Идентификатор должен быть целым числом.");
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ErrorData> conflict() {
        return error(HttpStatus.CONFLICT, "Операция нарушает ограничение целостности базы данных.");
    }

    private ResponseEntity<ErrorData> error(HttpStatus status, String message) {
        return ResponseEntity.status(status).body(new ErrorData(status.value(), message));
    }

    @JacksonXmlRootElement(localName = "error")
    public record ErrorData(int status, String message) {
    }
}
