package com.exam.onlineexam.controller;

import com.exam.onlineexam.dto.SubmitExamRequest;
import com.exam.onlineexam.entity.Exam;
import com.exam.onlineexam.entity.Question;
import com.exam.onlineexam.entity.Result;
import com.exam.onlineexam.entity.User;
import com.exam.onlineexam.service.ExamService;
import com.exam.onlineexam.service.QuestionService;
import com.exam.onlineexam.service.ResultDetails;
import com.exam.onlineexam.service.ResultService;
import com.exam.onlineexam.service.UserService;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Controller
public class StudentPortalController {

    private final ExamService examService;
    private final QuestionService questionService;
    private final ResultService resultService;
    private final UserService userService;

    public StudentPortalController(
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
    // 4. STUDENT DASHBOARD
    // ==========================================
    @GetMapping("/dashboard")
    public String dashboard(Model model, Authentication authentication) {
        String email = authentication.getName();
        User student = userService.findByEmail(email).orElse(null);

        List<Exam> exams = examService.getAllExams();
        List<ResultDetails> myResults = resultService.getMyResultDetails();

        double avgScore = 0;
        if (!myResults.isEmpty()) {
            double totalPercent = myResults.stream()
                    .mapToDouble(ResultDetails::getPercentage)
                    .sum();
            avgScore = Math.round((totalPercent / myResults.size()) * 10.0) / 10.0;
        }

        model.addAttribute("student", student);
        model.addAttribute("totalExams", exams.size());
        model.addAttribute("completedExams", myResults.size());
        model.addAttribute("averageScore", avgScore);
        model.addAttribute("recentResults", myResults);
        model.addAttribute("exams", exams);

        return "dashboard";
    }

    // ==========================================
    // 7. EXAM LIST
    // ==========================================
    @GetMapping("/exams")
    public String examList(Model model) {
        List<Exam> exams = examService.getAllExams();

        // Map question count per exam
        Map<Long, Long> questionCounts = new HashMap<>();
        for (Exam exam : exams) {
            questionCounts.put(exam.getId(), questionService.countByExamId(exam.getId()));
        }

        model.addAttribute("exams", exams);
        model.addAttribute("questionCounts", questionCounts);
        return "exams";
    }

    // ==========================================
    // 8, 9, 10. START EXAM PAGE (MCQs & Timer)
    // ==========================================
    @GetMapping("/exam/{id}")
    public String startExam(@PathVariable("id") Long id, Model model) {
        Exam exam = examService.getExamById(id);
        if (exam == null) {
            return "redirect:/exams";
        }

        List<Question> questions = questionService.getQuestionsByExamId(id);
        model.addAttribute("exam", exam);
        model.addAttribute("questions", questions);
        model.addAttribute("durationMinutes", exam.getDuration() != null ? exam.getDuration() : 15);

        return "exam";
    }

    // ==========================================
    // 11 & 12. SUBMIT EXAM & AUTOMATIC SCORE
    // ==========================================
    @PostMapping("/exam/{id}/submit")
    public String submitExam(
            @PathVariable("id") Long examId,
            @RequestParam Map<String, String> formParams) {

        Map<Long, String> answers = new HashMap<>();

        for (Map.Entry<String, String> entry : formParams.entrySet()) {
            String key = entry.getKey();
            if (key.startsWith("answer_")) {
                try {
                    Long questionId = Long.parseLong(key.substring("answer_".length()));
                    String answer = entry.getValue();
                    if (answer != null && !answer.trim().isEmpty()) {
                        answers.put(questionId, answer.trim());
                    }
                } catch (NumberFormatException ignored) {
                }
            }
        }

        SubmitExamRequest request = new SubmitExamRequest();
        request.setExamId(examId);
        request.setAnswers(answers);

        Result result = resultService.submitExam(request);
        return "redirect:/result/" + result.getId();
    }

    // ==========================================
    // 13. RESULT PAGE
    // ==========================================
    @GetMapping("/result/{id}")
    public String showResult(@PathVariable("id") Long id, Model model) {
        ResultDetails resultDetails = resultService.getResultDetailsById(id);
        if (resultDetails == null) {
            return "redirect:/dashboard";
        }

        model.addAttribute("result", resultDetails);
        return "result";
    }

    // ==========================================
    // 14. STUDENT PROFILE
    // ==========================================
    @GetMapping("/profile")
    public String studentProfile(Model model, Authentication authentication) {
        String email = authentication.getName();
        User student = userService.findByEmail(email).orElse(null);
        List<ResultDetails> myResults = resultService.getMyResultDetails();

        long passedCount = myResults.stream()
                .filter(r -> "Pass".equalsIgnoreCase(r.getStatus()))
                .count();

        double avgScore = 0;
        if (!myResults.isEmpty()) {
            double totalPercent = myResults.stream()
                    .mapToDouble(ResultDetails::getPercentage)
                    .sum();
            avgScore = Math.round((totalPercent / myResults.size()) * 10.0) / 10.0;
        }

        model.addAttribute("student", student);
        model.addAttribute("totalAttempts", myResults.size());
        model.addAttribute("passedAttempts", passedCount);
        model.addAttribute("averageScore", avgScore);
        model.addAttribute("results", myResults);

        return "profile";
    }
}
