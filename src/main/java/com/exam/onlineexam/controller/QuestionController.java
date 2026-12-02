package com.exam.onlineexam.controller;

import com.exam.onlineexam.entity.Question;
import com.exam.onlineexam.service.QuestionService;

import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/questions")
public class QuestionController {

    private final QuestionService questionService;

    public QuestionController(QuestionService questionService) {
        this.questionService = questionService;
    }


    // =====================================================
    // CREATE QUESTION
    // ADMIN ONLY
    // =====================================================

    @PostMapping
    public Question createQuestion(
            @RequestBody Question question,
            Authentication authentication) {

        checkAdmin(authentication);

        return questionService.createQuestion(question);
    }


    // =====================================================
    // GET ALL QUESTIONS
    // ADMIN + STUDENT
    // =====================================================

    @GetMapping
    public List<Question> getAllQuestions(
            Authentication authentication) {

        checkLoggedIn(authentication);

        return questionService.getAllQuestions();
    }


    // =====================================================
    // GET QUESTIONS BY EXAM ID
    // ADMIN + STUDENT
    // =====================================================

    @GetMapping("/exam/{examId}")
    public List<Question> getQuestionsByExamId(
            @PathVariable Long examId,
            Authentication authentication) {

        checkLoggedIn(authentication);

        return questionService.getQuestionsByExamId(
                examId
        );
    }


    // =====================================================
    // GET QUESTION BY ID
    // ADMIN + STUDENT
    // =====================================================

    @GetMapping("/{id}")
    public Question getQuestionById(
            @PathVariable Long id,
            Authentication authentication) {

        checkLoggedIn(authentication);

        return questionService.getQuestionById(id);
    }


    // =====================================================
    // DELETE QUESTION
    // ADMIN ONLY
    // =====================================================

    @DeleteMapping("/{id}")
    public String deleteQuestion(
            @PathVariable Long id,
            Authentication authentication) {

        checkAdmin(authentication);

        questionService.deleteQuestion(id);

        return "Question deleted successfully";
    }


    // =====================================================
    // UPDATE QUESTION
    // ADMIN ONLY
    // =====================================================

    @PutMapping("/{id}")
    public Question updateQuestion(
            @PathVariable Long id,
            @RequestBody Question question,
            Authentication authentication) {

        checkAdmin(authentication);

        return questionService.updateQuestion(
                id,
                question
        );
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