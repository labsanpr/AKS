package com.example.tutoring.service;

import com.example.tutoring.dto.StudentData;
import com.example.tutoring.model.Student;
import com.example.tutoring.model.Tutor;
import com.example.tutoring.repository.StudentRepository;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class StudentService {
    private final StudentRepository studentRepository;
    private final TutorService tutorService;

    public StudentService(StudentRepository studentRepository, TutorService tutorService) {
        this.studentRepository = studentRepository;
        this.tutorService = tutorService;
    }

    public List<Student> findAll() {
        return studentRepository.findAll(Sort.by("id"));
    }

    public Student findById(Long id) {
        return studentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Ученик не найден: " + id));
    }

    @Transactional
    public void save(Student student) {
        studentRepository.save(student);
    }

    @Transactional
    public void deleteById(Long id) {
        studentRepository.delete(findById(id));
    }

    @Transactional(readOnly = true)
    public StudentData.Collection listData() {
        return new StudentData.Collection(findAll().stream().map(StudentService::toData).toList());
    }

    @Transactional(readOnly = true)
    public StudentData getData(Long id) {
        return toData(findById(id));
    }

    @Transactional
    public StudentData create(StudentData.Input input) {
        return toData(studentRepository.save(apply(new Student(), input)));
    }

    @Transactional
    public StudentData update(Long id, StudentData.Input input) {
        return toData(apply(findById(id), input));
    }

    private Student apply(Student student, StudentData.Input input) {
        Tutor tutor = input.tutorId() == null ? null : tutorService.findById(input.tutorId());
        student.setFullName(input.fullName());
        student.setGrade(input.grade());
        student.setTargetExam(input.targetExam());
        student.setTutor(tutor);
        return student;
    }

    private static StudentData toData(Student student) {
        Tutor tutor = student.getTutor();
        return new StudentData(student.getId(), student.getFullName(), student.getGrade(),
                student.getTargetExam(), tutor == null ? null : tutor.getId());
    }
}
