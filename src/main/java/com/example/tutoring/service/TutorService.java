package com.example.tutoring.service;

import com.example.tutoring.dto.TutorData;
import com.example.tutoring.model.Student;
import com.example.tutoring.model.Tutor;
import com.example.tutoring.repository.StudentRepository;
import com.example.tutoring.repository.TutorRepository;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class TutorService {
    private final TutorRepository tutorRepository;
    private final StudentRepository studentRepository;

    public TutorService(TutorRepository tutorRepository, StudentRepository studentRepository) {
        this.tutorRepository = tutorRepository;
        this.studentRepository = studentRepository;
    }

    public List<Tutor> findAll() {
        return tutorRepository.findAll(Sort.by("id"));
    }

    public Tutor findById(Long id) {
        return tutorRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Репетитор не найден: " + id));
    }

    @Transactional
    public void save(Tutor tutor) {
        tutorRepository.save(tutor);
    }

    @Transactional
    public void deleteById(Long id) {
        Tutor tutor = findById(id);
        studentRepository.clearTutor(id);
        tutorRepository.delete(tutor);
    }

    @Transactional(readOnly = true)
    public TutorData.Collection listData() {
        return new TutorData.Collection(tutorRepository.findAllByOrderByIdAsc()
                .stream().map(TutorService::toData).toList());
    }

    @Transactional(readOnly = true)
    public TutorData getData(Long id) {
        return toData(findById(id));
    }

    @Transactional
    public TutorData create(TutorData.Input input) {
        return toData(tutorRepository.save(apply(new Tutor(), input)));
    }

    @Transactional
    public TutorData update(Long id, TutorData.Input input) {
        return toData(apply(findById(id), input));
    }

    private static Tutor apply(Tutor tutor, TutorData.Input input) {
        tutor.setFullName(input.fullName());
        tutor.setSubject(input.subject());
        tutor.setHourlyRate(input.hourlyRate());
        tutor.setExperienceYears(input.experienceYears());
        return tutor;
    }

    private static TutorData toData(Tutor tutor) {
        List<Long> studentIds = tutor.getStudents().stream().map(Student::getId).sorted().toList();
        return new TutorData(tutor.getId(), tutor.getFullName(), tutor.getSubject(),
                tutor.getHourlyRate(), tutor.getExperienceYears(), studentIds);
    }
}
