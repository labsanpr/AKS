package com.example.tutoring.repository;

import com.example.tutoring.model.Tutor;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TutorRepository extends JpaRepository<Tutor, Long> {
    @EntityGraph(attributePaths = "students")
    List<Tutor> findAllByOrderByIdAsc();
}
