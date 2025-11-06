package com.BtechProject;

public class QnaEntry {
    private final String question;
    private final String answer; // for prototype; see BCrypt variant below

    public QnaEntry(String question, String answer) {
        this.question = question;
        this.answer = answer;
    }
    public String getQuestion() { return question; }
    public String getAnswer() { return answer; }
}
