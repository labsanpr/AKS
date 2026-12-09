package com.example.tutoring.rest;

import com.example.tutoring.dto.StudentData;
import com.example.tutoring.service.StudentService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;

import static org.springframework.http.MediaType.APPLICATION_JSON_VALUE;
import static org.springframework.http.MediaType.APPLICATION_XML_VALUE;

@RestController
@RequestMapping(path = "/api/students", produces = {APPLICATION_JSON_VALUE, APPLICATION_XML_VALUE})
public class StudentRestController {
    private final StudentService service;

    public StudentRestController(StudentService service) {
        this.service = service;
    }

    @GetMapping
    public StudentData.Collection list() {
        return service.listData();
    }

    @GetMapping("/{id}")
    public StudentData get(@PathVariable Long id) {
        return service.getData(id);
    }

    @PostMapping(consumes = {APPLICATION_JSON_VALUE, APPLICATION_XML_VALUE})
    public ResponseEntity<StudentData> create(@Valid @RequestBody StudentData.Input body) {
        StudentData created = service.create(body);
        URI location = ServletUriComponentsBuilder.fromCurrentRequestUri()
                .pathSegment(created.id().toString()).build().toUri();
        return ResponseEntity.created(location).body(created);
    }

    @PutMapping(path = "/{id}", consumes = {APPLICATION_JSON_VALUE, APPLICATION_XML_VALUE})
    public StudentData update(@PathVariable Long id, @Valid @RequestBody StudentData.Input body) {
        return service.update(id, body);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        service.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}
