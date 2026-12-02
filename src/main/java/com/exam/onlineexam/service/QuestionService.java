package com.exam.onlineexam.service;

import com.exam.onlineexam.entity.Question;
import com.exam.onlineexam.repository.QuestionRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class QuestionService {

    private final QuestionRepository questionRepository;

    public QuestionService(QuestionRepository questionRepository) {
        this.questionRepository = questionRepository;
    }

    public Question createQuestion(Question question) {
        return questionRepository.save(question);
    }

    public List<Question> getAllQuestions() {
        return questionRepository.findAll();
    }

    public List<Question> getQuestionsByExamId(Long examId) {
        return questionRepository.findByExamId(examId);
    }

    public Question getQuestionById(Long id) {
        return questionRepository.findById(id).orElse(null);
    }

    public void deleteQuestion(Long id) {
        questionRepository.deleteById(id);
    }

    public Question updateQuestion(Long id, Question updatedQuestion) {

        Question existingQuestion =
                questionRepository.findById(id).orElse(null);

        if (existingQuestion == null) {
            return null;
        }

        existingQuestion.setQuestionText(
                updatedQuestion.getQuestionText()
        );

        existingQuestion.setOptionA(
                updatedQuestion.getOptionA()
        );

        existingQuestion.setOptionB(
                updatedQuestion.getOptionB()
        );

        existingQuestion.setOptionC(
                updatedQuestion.getOptionC()
        );

        existingQuestion.setOptionD(
                updatedQuestion.getOptionD()
        );

        existingQuestion.setCorrectAnswer(
                updatedQuestion.getCorrectAnswer()
        );

        existingQuestion.setExam(
                updatedQuestion.getExam()
        );

        return questionRepository.save(existingQuestion);
    }

    public long countQuestions() {
        return questionRepository.count();
    }

    public long countByExamId(Long examId) {
        return questionRepository.countByExamId(examId);
    }
}