package com.example.tutoring.service;

import com.example.tutoring.model.Tutor;
import com.example.tutoring.repository.TutorRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
public class TutorService {

    private final TutorRepository tutorRepository;

    public TutorService(TutorRepository tutorRepository) {
        this.tutorRepository = tutorRepository;
    }

    public List<Tutor> findAll() {
        return tutorRepository.findAll();
    }

    public Tutor findById(Long id) {
        return tutorRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Репетитор не найден: " + id));
    }

    @Transactional
    public void save(Tutor tutor) {
        tutorRepository.save(tutor);
    }

    @Transactional
    public void deleteById(Long id) {
        tutorRepository.deleteById(id);
    }
}