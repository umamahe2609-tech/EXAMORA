package com.exam.onlineexam.service;

import com.exam.onlineexam.entity.Exam;
import com.exam.onlineexam.repository.ExamRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ExamService {

    private final ExamRepository examRepository;

    public ExamService(ExamRepository examRepository) {
        this.examRepository = examRepository;
    }

    public Exam createExam(Exam exam) {
        return examRepository.save(exam);
    }

    public List<Exam> getAllExams() {
        return examRepository.findAll();
    }

    public Exam getExamById(Long id) {
        return examRepository.findById(id).orElse(null);
    }

    public void deleteExam(Long id) {
        examRepository.deleteById(id);
    }

    public long countExams() {
        return examRepository.count();
    }
}
