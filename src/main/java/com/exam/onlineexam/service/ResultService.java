package com.exam.onlineexam.service;

import com.exam.onlineexam.dto.SubmitExamRequest;
import com.exam.onlineexam.entity.Exam;
import com.exam.onlineexam.entity.Question;
import com.exam.onlineexam.entity.Result;
import com.exam.onlineexam.entity.User;
import com.exam.onlineexam.repository.ExamRepository;
import com.exam.onlineexam.repository.QuestionRepository;
import com.exam.onlineexam.repository.ResultRepository;
import com.exam.onlineexam.repository.UserRepository;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Service
public class ResultService {

    private final ResultRepository resultRepository;
    private final QuestionRepository questionRepository;
    private final UserRepository userRepository;
    private final ExamRepository examRepository;

    public ResultService(
            ResultRepository resultRepository,
            QuestionRepository questionRepository,
            UserRepository userRepository,
            ExamRepository examRepository) {

        this.resultRepository = resultRepository;
        this.questionRepository = questionRepository;
        this.userRepository = userRepository;
        this.examRepository = examRepository;
    }


    // =====================================================
    // SAVE RESULT
    // =====================================================

    public Result saveResult(Result result) {

        return resultRepository.save(result);
    }


    // =====================================================
    // GET ALL RESULTS
    // =====================================================

    public List<Result> getAllResults() {

        return resultRepository.findAll();
    }


    // =====================================================
    // GET RESULT BY ID
    // =====================================================

    public Result getResultById(Long id) {

        return resultRepository
                .findById(id)
                .orElse(null);
    }


    // =====================================================
    // GET RESULTS BY USER ID
    // =====================================================

    public List<Result> getResultsByUserId(Long userId) {

        return resultRepository.findByUserId(userId);
    }


    // =====================================================
    // GET RESULTS BY EXAM ID
    // =====================================================

    public List<Result> getResultsByExamId(Long examId) {

        return resultRepository.findByExamId(examId);
    }


    // =====================================================
    // SUBMIT EXAM
    // =====================================================

    public Result submitExam(
            SubmitExamRequest request) {

        /*
         * Get the currently authenticated student
         * from the Spring Security session.
         */

        Authentication authentication =
                SecurityContextHolder
                        .getContext()
                        .getAuthentication();


        if (authentication == null) {

            throw new RuntimeException(
                    "User is not authenticated"
            );
        }


        /*
         * Get the email of the logged-in student.
         */

        String email =
                authentication.getName();


        /*
         * Find that student in the database.
         */

        User loggedInUser =
                userRepository
                        .findByEmail(email)
                        .orElseThrow(
                                () -> new RuntimeException(
                                        "Logged-in user not found"
                                )
                        );


        /*
         * Get questions belonging to the exam.
         */

        List<Question> questions =
                questionRepository.findByExamId(
                        request.getExamId()
                );


        int score = 0;


        Map<Long, String> answers =
                request.getAnswers();


        /*
         * Calculate the score.
         */

        for (Question question : questions) {

            String studentAnswer =
                    answers.get(
                            question.getId()
                    );


            if (
                    studentAnswer != null
                    &&
                    studentAnswer.equalsIgnoreCase(
                            question.getCorrectAnswer()
                    )
            ) {

                score++;
            }
        }


        /*
         * Create the result using the ID
         * of the authenticated student.
         *
         * We do NOT take the user ID
         * from the browser.
         */

        Result result =
                new Result(
                        loggedInUser.getId(),
                        request.getExamId(),
                        score,
                        questions.size()
                );


        return resultRepository.save(result);
    }


    // =====================================================
    // GET MY RESULTS
    // =====================================================
    //
    // This method returns ONLY the results
    // of the currently logged-in student.
    //
    // It does NOT accept a userId from
    // the browser.
    //
    // =====================================================

    public List<ResultDetails> getMyResultDetails() {

        /*
         * Get the currently authenticated user.
         */

        Authentication authentication =
                SecurityContextHolder
                        .getContext()
                        .getAuthentication();


        if (authentication == null) {

            throw new RuntimeException(
                    "User is not authenticated"
            );
        }


        /*
         * Get the email from the
         * Spring Security session.
         */

        String email =
                authentication.getName();


        /*
         * Find the logged-in student.
         */

        User loggedInUser =
                userRepository
                        .findByEmail(email)
                        .orElseThrow(
                                () -> new RuntimeException(
                                        "Logged-in user not found"
                                )
                        );


        /*
         * Get ONLY this student's results.
         */

        List<Result> results =
                resultRepository.findByUserId(
                        loggedInUser.getId()
                );


        List<ResultDetails> resultDetailsList =
                new ArrayList<>();


        /*
         * Convert each result into
         * ResultDetails.
         */

        for (Result result : results) {

            Exam exam = null;


            /*
             * Get exam information.
             */

            if (result.getExamId() != null) {

                exam =
                        examRepository
                                .findById(
                                        result.getExamId()
                                )
                                .orElse(null);
            }


            /*
             * Calculate percentage.
             */

            double percentage = 0;


            if (
                    result.getTotalQuestions()
                    > 0
            ) {

                percentage =
                        (
                                (double)
                                result.getScore()
                                /
                                result.getTotalQuestions()
                        )
                        * 100;
            }


            /*
             * Calculate pass/fail status.
             */

            String status =
                    percentage >= 40
                            ? "Pass"
                            : "Fail";


            /*
             * Create ResultDetails object.
             */

            ResultDetails details =
                    new ResultDetails();


            details.setResultId(
                    result.getId()
            );


            details.setStudentName(
                    loggedInUser.getName()
            );


            details.setStudentEmail(
                    loggedInUser.getEmail()
            );


            details.setExamTitle(
                    exam != null
                            ? exam.getTitle()
                            : "Unknown"
            );


            details.setScore(
                    result.getScore()
            );


            details.setTotalQuestions(
                    result.getTotalQuestions()
            );


            details.setPercentage(
                    percentage
            );


            details.setStatus(
                    status
            );


            details.setResultDate(
                    result.getResultDate()
            );


            resultDetailsList.add(
                    details
            );
        }


        return resultDetailsList;
    }


    // =====================================================
    // GET ALL RESULT DETAILS
    // =====================================================
    //
    // This method is used by the ADMIN dashboard.
    //
    // It returns results belonging to ALL students.
    //
    // =====================================================

    public List<ResultDetails> getAllResultDetails() {

        List<Result> results =
                resultRepository.findAll();


        List<ResultDetails> resultDetailsList =
                new ArrayList<>();


        for (Result result : results) {

            User user = null;


            if (result.getUserId() != null) {

                user =
                        userRepository
                                .findById(
                                        result.getUserId()
                                )
                                .orElse(null);
            }


            Exam exam = null;


            if (result.getExamId() != null) {

                exam =
                        examRepository
                                .findById(
                                        result.getExamId()
                                )
                                .orElse(null);
            }


            double percentage = 0;


            if (
                    result.getTotalQuestions()
                    > 0
            ) {

                percentage =
                        (
                                (double)
                                result.getScore()
                                /
                                result.getTotalQuestions()
                        )
                        * 100;
            }


            String status =
                    percentage >= 40
                            ? "Pass"
                            : "Fail";


            ResultDetails details =
                    new ResultDetails();


            details.setResultId(
                    result.getId()
            );


            details.setStudentName(
                    user != null
                            ? user.getName()
                            : "Unknown"
            );


            details.setStudentEmail(
                    user != null
                            ? user.getEmail()
                            : "Unknown"
            );


            details.setExamTitle(
                    exam != null
                            ? exam.getTitle()
                            : "Unknown"
            );


            details.setScore(
                    result.getScore()
            );


            details.setTotalQuestions(
                    result.getTotalQuestions()
            );


            details.setPercentage(
                    percentage
            );


            details.setStatus(
                    status
            );


            details.setResultDate(
                    result.getResultDate()
            );


            resultDetailsList.add(
                    details
            );
        }

        return resultDetailsList;
    }

    public long countResults() {
        return resultRepository.count();
    }

    public ResultDetails getResultDetailsById(Long id) {
        Result result = resultRepository.findById(id).orElse(null);
        if (result == null) {
            return null;
        }

        User user = null;
        if (result.getUserId() != null) {
            user = userRepository.findById(result.getUserId()).orElse(null);
        }

        Exam exam = null;
        if (result.getExamId() != null) {
            exam = examRepository.findById(result.getExamId()).orElse(null);
        }

        double percentage = 0.0;
        if (result.getTotalQuestions() > 0) {
            percentage = ((double) result.getScore() / result.getTotalQuestions()) * 100;
        }

        String status = percentage >= 40 ? "Pass" : "Fail";

        ResultDetails details = new ResultDetails();
        details.setResultId(result.getId());
        details.setStudentName(user != null ? user.getName() : "Unknown");
        details.setStudentEmail(user != null ? user.getEmail() : "Unknown");
        details.setExamTitle(exam != null ? exam.getTitle() : "Unknown");
        details.setScore(result.getScore());
        details.setTotalQuestions(result.getTotalQuestions());
        details.setPercentage(percentage);
        details.setStatus(status);
        details.setResultDate(result.getResultDate());

        return details;
    }
}