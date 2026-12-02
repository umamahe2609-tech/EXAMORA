package com.exam.onlineexam.controller;

import com.exam.onlineexam.dto.SubmitExamRequest;
import com.exam.onlineexam.entity.Result;
import com.exam.onlineexam.entity.User;
import com.exam.onlineexam.repository.UserRepository;
import com.exam.onlineexam.service.ResultDetails;
import com.exam.onlineexam.service.ResultService;

import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/results")
public class ResultController {

    private final ResultService resultService;
    private final UserRepository userRepository;

    public ResultController(
            ResultService resultService,
            UserRepository userRepository) {

        this.resultService = resultService;
        this.userRepository = userRepository;
    }

    // --------------------------------------------------
    // ADMIN ONLY - Manually save a result
    // --------------------------------------------------

    @PostMapping
    public Result saveResult(
            @RequestBody Result result,
            Authentication authentication) {

        checkAdmin(authentication);

        return resultService.saveResult(result);
    }

    // --------------------------------------------------
    // STUDENT - Submit exam
    // --------------------------------------------------

    @PostMapping("/submit")
    public Result submitExam(
            @RequestBody SubmitExamRequest request,
            Authentication authentication) {

        checkStudent(authentication);

        return resultService.submitExam(request);
    }

    // --------------------------------------------------
    // ADMIN ONLY - Get all results
    // --------------------------------------------------

    @GetMapping
    public List<Result> getAllResults(
            Authentication authentication) {

        checkAdmin(authentication);

        return resultService.getAllResults();
    }

    // --------------------------------------------------
    // ADMIN ONLY - Get detailed results
    // --------------------------------------------------

    @GetMapping("/details")
    public List<ResultDetails> getAllResultDetails(
            Authentication authentication) {

        checkAdmin(authentication);

        return resultService.getAllResultDetails();
    }

    // --------------------------------------------------
    // ADMIN OR OWN STUDENT RESULT
    // --------------------------------------------------

    @GetMapping("/my")
    public List<ResultDetails> getMyResultDetails() {
        return resultService.getMyResultDetails();
    }

    @GetMapping("/{id}")
    public Result getResultById(
            @PathVariable Long id,
            Authentication authentication) {

        Result result =
                resultService.getResultById(id);

        if (result == null) {
            return null;
        }

        // Admin can view any result
        if (isAdmin(authentication)) {
            return result;
        }

        // Student can view only their own result
        User loggedInUser =
                getLoggedInUser(authentication);

        if (!result.getUserId()
                .equals(loggedInUser.getId())) {

            throw new RuntimeException(
                    "You are not allowed to view this result."
            );
        }

        return result;
    }

    // --------------------------------------------------
    // ADMIN OR OWN STUDENT RESULTS
    // --------------------------------------------------

    @GetMapping("/user/{userId}")
    public List<Result> getResultsByUserId(
            @PathVariable Long userId,
            Authentication authentication) {

        // Admin can view any student's results
        if (isAdmin(authentication)) {
            return resultService.getResultsByUserId(userId);
        }

        // Student can view only their own results
        User loggedInUser =
                getLoggedInUser(authentication);

        if (!loggedInUser.getId().equals(userId)) {

            throw new RuntimeException(
                    "You are not allowed to view another student's results."
            );
        }

        return resultService.getResultsByUserId(userId);
    }

    // --------------------------------------------------
    // ADMIN ONLY - Results for an exam
    // --------------------------------------------------

    @GetMapping("/exam/{examId}")
    public List<Result> getResultsByExamId(
            @PathVariable Long examId,
            Authentication authentication) {

        checkAdmin(authentication);

        return resultService.getResultsByExamId(examId);
    }

    // ==================================================
    // HELPER METHODS
    // ==================================================

    private boolean isAdmin(
            Authentication authentication) {

        return authentication != null
                && authentication.getAuthorities()
                .stream()
                .anyMatch(authority ->
                        authority
                                .getAuthority()
                                .equals("ROLE_ADMIN")
                );
    }

    private boolean isStudent(
            Authentication authentication) {

        return authentication != null
                && authentication.getAuthorities()
                .stream()
                .anyMatch(authority ->
                        authority
                                .getAuthority()
                                .equals("ROLE_STUDENT")
                );
    }

    private void checkAdmin(
            Authentication authentication) {

        if (!isAdmin(authentication)) {

            throw new RuntimeException(
                    "Admin access required."
            );
        }
    }

    private void checkStudent(
            Authentication authentication) {

        if (!isStudent(authentication)) {

            throw new RuntimeException(
                    "Student login required."
            );
        }
    }

    private User getLoggedInUser(
            Authentication authentication) {

        if (authentication == null) {

            throw new RuntimeException(
                    "User is not authenticated."
            );
        }

        String email =
                authentication.getName();

        return userRepository
                .findByEmail(email)
                .orElseThrow(
                        () -> new RuntimeException(
                                "Logged-in user not found."
                        )
                );
    }
}