package com.exam.onlineexam.controller;

import com.exam.onlineexam.entity.Exam;
import com.exam.onlineexam.service.ExamService;

import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/exams")
public class ExamController {

    private final ExamService examService;

    public ExamController(ExamService examService) {
        this.examService = examService;
    }


    // =====================================================
    // CREATE EXAM
    // ADMIN ONLY
    // =====================================================

    @PostMapping
    public Exam createExam(
            @RequestBody Exam exam,
            Authentication authentication) {

        checkAdmin(authentication);

        return examService.createExam(exam);
    }


    // =====================================================
    // GET ALL EXAMS
    // ADMIN + STUDENT
    // =====================================================

    @GetMapping
    public List<Exam> getAllExams(
            Authentication authentication) {

        checkLoggedIn(authentication);

        return examService.getAllExams();
    }


    // =====================================================
    // GET EXAM BY ID
    // ADMIN + STUDENT
    // =====================================================

    @GetMapping("/{id}")
    public Exam getExamById(
            @PathVariable Long id,
            Authentication authentication) {

        checkLoggedIn(authentication);

        return examService.getExamById(id);
    }


    // =====================================================
    // DELETE EXAM
    // ADMIN ONLY
    // =====================================================

    @DeleteMapping("/{id}")
    public String deleteExam(
            @PathVariable Long id,
            Authentication authentication) {

        checkAdmin(authentication);

        examService.deleteExam(id);

        return "Exam deleted successfully";
    }


    // =====================================================
    // CHECK ADMIN
    // =====================================================

    private void checkAdmin(
            Authentication authentication) {

        if (
                authentication == null
                ||
                authentication.getAuthorities()
                        .stream()
                        .noneMatch(authority ->
                                authority
                                        .getAuthority()
                                        .equals("ROLE_ADMIN")
                        )
        ) {

            throw new RuntimeException(
                    "Admin access required."
            );
        }
    }


    // =====================================================
    // CHECK LOGGED-IN USER
    // =====================================================

    private void checkLoggedIn(
            Authentication authentication) {

        if (
                authentication == null
                ||
                !authentication.isAuthenticated()
        ) {

            throw new RuntimeException(
                    "Login required."
            );
        }
    }
}