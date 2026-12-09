package com.example.tutoring.controller;

import com.example.tutoring.model.Tutor;
import com.example.tutoring.service.TutorService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/tutors")
public class TutorController {
    private final TutorService tutorService;

    public TutorController(TutorService tutorService) {
        this.tutorService = tutorService;
    }

    @GetMapping
    public String listTutors(Model model) {
        model.addAttribute("tutors", tutorService.findAll());
        return "tutors/list";
    }

    @GetMapping("/new")
    public String showCreateForm(Model model) {
        model.addAttribute("tutor", new Tutor());
        return "tutors/form";
    }

    @GetMapping("/edit/{id}")
    public String showEditForm(@PathVariable Long id, Model model) {
        model.addAttribute("tutor", tutorService.findById(id));
        return "tutors/form";
    }

    @PostMapping("/save")
    public String saveTutor(@ModelAttribute("tutor") Tutor tutor) {
        tutorService.save(tutor);
        return "redirect:/tutors";
    }

    @PostMapping("/delete/{id}")
    public String deleteTutor(@PathVariable Long id) {
        tutorService.deleteById(id);
        return "redirect:/tutors";
    }
}
