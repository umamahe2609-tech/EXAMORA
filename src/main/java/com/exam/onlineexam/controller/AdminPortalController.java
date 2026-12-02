
package com.exam.onlineexam.controller;

import com.exam.onlineexam.entity.Exam;
import com.exam.onlineexam.entity.Question;
import com.exam.onlineexam.service.ExamService;
import com.exam.onlineexam.service.QuestionService;
import com.exam.onlineexam.service.ResultDetails;
import com.exam.onlineexam.service.ResultService;
import com.exam.onlineexam.service.UserService;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/admin")
public class AdminPortalController {

    private final ExamService examService;
    private final QuestionService questionService;
    private final ResultService resultService;
    private final UserService userService;

    public AdminPortalController(
            ExamService examService,
            QuestionService questionService,
            ResultService resultService,
            UserService userService) {

        this.examService = examService;
        this.questionService = questionService;
        this.resultService = resultService;
        this.userService = userService;
    }

    // ==========================================
    // 1. ADMIN DASHBOARD
    // ==========================================

    @GetMapping("/dashboard")
    public String dashboard(Model model) {

        model.addAttribute("totalExams", examService.countExams());
        model.addAttribute("totalQuestions", questionService.countQuestions());
        model.addAttribute("totalStudents", userService.countUsers());
        model.addAttribute("totalResults", resultService.countResults());

        List<Exam> exams = examService.getAllExams();

        List<ResultDetails> recentResults =
                resultService.getAllResultDetails();

        model.addAttribute("exams", exams);
        model.addAttribute("recentResults", recentResults);

        return "admin/dashboard";
    }

    // ==========================================
    // 2. ADMIN MANAGE EXAMS
    // ==========================================

    @GetMapping("/exams")
    public String manageExams(
            @RequestParam(value = "success", required = false)
            String success,

            @RequestParam(value = "error", required = false)
            String error,

            Model model) {

        List<Exam> exams = examService.getAllExams();

        Map<Long, Long> questionCounts = new HashMap<>();

        for (Exam exam : exams) {
            questionCounts.put(
                    exam.getId(),
                    questionService.countByExamId(exam.getId())
            );
        }

        if ("added".equals(success)) {
            model.addAttribute(
                    "success",
                    "Exam created successfully!"
            );

        } else if ("deleted".equals(success)) {
            model.addAttribute(
                    "success",
                    "Exam deleted successfully!"
            );
        }

        // Exam validation messages
        if ("title".equals(error)) {
            model.addAttribute(
                    "error",
                    "Exam title cannot be empty."
            );

        } else if ("description".equals(error)) {
            model.addAttribute(
                    "error",
                    "Exam description cannot be empty."
            );

        } else if ("duration".equals(error)) {
            model.addAttribute(
                    "error",
                    "Duration must be between 1 and 180 minutes."
            );
        }

        model.addAttribute("exams", exams);
        model.addAttribute("questionCounts", questionCounts);

        return "admin/exams";
    }

    // ==========================================
    // 3. ADD EXAM WITH VALIDATION
    // ==========================================

    @PostMapping("/exams/add")
    public String addExam(
            @RequestParam("title") String title,
            @RequestParam("description") String description,
            @RequestParam("duration") Integer duration) {

        if (title == null || title.trim().isEmpty()) {
            return "redirect:/admin/exams?error=title";
        }

        if (description == null
                || description.trim().isEmpty()) {

            return "redirect:/admin/exams?error=description";
        }

        if (duration == null
                || duration < 1
                || duration > 180) {

            return "redirect:/admin/exams?error=duration";
        }

        Exam newExam = new Exam(
                title.trim(),
                description.trim(),
                duration
        );

        examService.createExam(newExam);

        return "redirect:/admin/exams?success=added";
    }

    // ==========================================
    // 4. DELETE EXAM
    // ==========================================

    @PostMapping("/exams/delete/{id}")
    public String deleteExam(
            @PathVariable("id") Long id) {

        // Delete associated questions first
        List<Question> questions =
                questionService.getQuestionsByExamId(id);

        for (Question question : questions) {
            questionService.deleteQuestion(
                    question.getId()
            );
        }

        examService.deleteExam(id);

        return "redirect:/admin/exams?success=deleted";
    }

    // ==========================================
    // 5. ADMIN MANAGE QUESTIONS
    // ==========================================

    @GetMapping("/questions")
    public String manageQuestions(
            @RequestParam(value = "examId", required = false)
            Long examId,

            @RequestParam(value = "success", required = false)
            String success,

            @RequestParam(value = "error", required = false)
            String error,

            Model model) {

        List<Exam> exams = examService.getAllExams();

        List<Question> questions;

        if (examId != null) {

            questions =
                    questionService.getQuestionsByExamId(examId);

            model.addAttribute(
                    "selectedExamId",
                    examId
            );

        } else {

            questions = questionService.getAllQuestions();

            model.addAttribute(
                    "selectedExamId",
                    null
            );
        }

        if ("added".equals(success)) {
            model.addAttribute(
                    "success",
                    "Question added successfully!"
            );

        } else if ("deleted".equals(success)) {
            model.addAttribute(
                    "success",
                    "Question deleted successfully!"
            );
        }

        // Question validation messages
        if ("exam".equals(error)) {
            model.addAttribute(
                    "error",
                    "Please select a valid exam."
            );

        } else if ("question".equals(error)) {
            model.addAttribute(
                    "error",
                    "Question text cannot be empty."
            );

        } else if ("options".equals(error)) {
            model.addAttribute(
                    "error",
                    "All four options are required."
            );

        } else if ("answer".equals(error)) {
            model.addAttribute(
                    "error",
                    "Correct answer must be A, B, C, or D."
            );
        }

        model.addAttribute("exams", exams);
        model.addAttribute("questions", questions);

        return "admin/questions";
    }

    // ==========================================
    // 6. ADD QUESTION WITH VALIDATION
    // ==========================================

    @PostMapping("/questions/add")
    public String addQuestion(
            @RequestParam("examId") Long examId,
            @RequestParam("questionText") String questionText,
            @RequestParam("optionA") String optionA,
            @RequestParam("optionB") String optionB,
            @RequestParam("optionC") String optionC,
            @RequestParam("optionD") String optionD,
            @RequestParam("correctAnswer") String correctAnswer) {

        // Check selected exam
        Exam exam = examService.getExamById(examId);

        if (exam == null) {
            return "redirect:/admin/questions?error=exam";
        }

        // Check question text
        if (questionText == null
                || questionText.trim().isEmpty()) {

            return "redirect:/admin/questions?error=question&examId="
                    + examId;
        }

        // Check all options
        if (optionA == null || optionA.trim().isEmpty()
                || optionB == null || optionB.trim().isEmpty()
                || optionC == null || optionC.trim().isEmpty()
                || optionD == null || optionD.trim().isEmpty()) {

            return "redirect:/admin/questions?error=options&examId="
                    + examId;
        }

        // Check correct answer
        if (correctAnswer == null
                || !correctAnswer.trim().toUpperCase()
                        .matches("[ABCD]")) {

            return "redirect:/admin/questions?error=answer&examId="
                    + examId;
        }

        // Create and save question
        Question question = new Question(
                questionText.trim(),
                optionA.trim(),
                optionB.trim(),
                optionC.trim(),
                optionD.trim(),
                correctAnswer.trim().toUpperCase(),
                exam
        );

        questionService.createQuestion(question);

        return "redirect:/admin/questions?success=added&examId="
                + examId;
    }

    // ==========================================
    // 7. DELETE QUESTION
    // ==========================================

    @PostMapping("/questions/delete/{id}")
    public String deleteQuestion(
            @PathVariable("id") Long id,

            @RequestParam(value = "examId", required = false)
            Long examId) {

        questionService.deleteQuestion(id);

        String redirectUrl =
                "redirect:/admin/questions?success=deleted";

        if (examId != null) {
            redirectUrl += "&examId=" + examId;
        }

        return redirectUrl;
    }

    // ==========================================
    // 8. VIEW STUDENT RESULTS
    // ==========================================

    @GetMapping("/results")
    public String viewResults(Model model) {

        List<ResultDetails> allResults =
                resultService.getAllResultDetails();

        model.addAttribute("results", allResults);

        return "admin/results";
    }
}
