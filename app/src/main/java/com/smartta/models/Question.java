package com.smartta.models;

import java.io.Serializable;
import java.util.List;

public class Question implements Serializable {
    private String questionText;
    private String text;  // Alternative field name
    private List<String> options;
    private int correctAnswer;

    public Question() {}

    public String getQuestionText() {
        // Return questionText if available, otherwise return text
        if (questionText != null && !questionText.isEmpty()) {
            return questionText;
        }
        if (text != null && !text.isEmpty()) {
            return text;
        }
        return "";
    }

    public void setQuestionText(String questionText) {
        this.questionText = questionText;
        this.text = questionText;
    }

    public String getText() {
        return text;
    }

    public void setText(String text) {
        this.text = text;
        this.questionText = text;
    }

    public List<String> getOptions() {
        return options;
    }

    public void setOptions(List<String> options) {
        this.options = options;
    }

    public int getCorrectAnswer() {
        return correctAnswer;
    }

    public void setCorrectAnswer(int correctAnswer) {
        this.correctAnswer = correctAnswer;
    }
}