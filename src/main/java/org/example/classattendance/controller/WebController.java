package org.example.classattendance.controller;

import org.example.classattendance.entity.Course;
import org.example.classattendance.repository.CourseRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

@Controller
public class WebController {

    private final CourseRepository courseRepository;

    public WebController(CourseRepository courseRepository) {
        this.courseRepository = courseRepository;
    }

    @GetMapping("/")
    public String index() {
        return "index";
    }

    @GetMapping("/professor")
    public String professorDashboard(Model model) {
        List<Course> courses = courseRepository.findAll();
        model.addAttribute("courses", courses);
        return "professor-dashboard";
    }

    @GetMapping("/professor/session/{sessionId}")
    public String professorSession(@PathVariable Long sessionId, Model model) {
        model.addAttribute("sessionId", sessionId);
        return "professor-session";
    }

    @GetMapping("/student")
    public String studentDashboard(@RequestParam(name = "session", required = false) String sessionCode,
                                   Model model) {
        model.addAttribute("prefillSession", sessionCode);
        return "student-dashboard";
    }

    @GetMapping("/student/history/{studentEmail}")
    public String studentHistory(@PathVariable String studentEmail, Model model) {
        model.addAttribute("studentId", studentEmail);
        return "student-history";
    }
}
