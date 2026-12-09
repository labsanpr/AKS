package com.example.tutoring.repository;

import com.example.tutoring.model.Student;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

public interface StudentRepository extends JpaRepository<Student, Long> {

    @Modifying
    @Query("update Student s set s.tutor = null where s.tutor.id = :tutorId")
    void clearTutor(Long tutorId);
}
