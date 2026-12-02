package com.exam.onlineexam.dto;

import java.util.Map;

public class SubmitExamRequest {

    private Long examId;

    private Map<Long, String> answers;

    public SubmitExamRequest() {
    }

    public Long getExamId() {
        return examId;
    }

    public void setExamId(Long examId) {
        this.examId = examId;
    }

    public Map<Long, String> getAnswers() {
        return answers;
    }

    public void setAnswers(Map<Long, String> answers) {
        this.answers = answers;
    }
}