package database;

public class Answer {
    private int answerId;
    private int questionId;
    private String answerText;
    private boolean correct;

    public Answer(int answerId, int questionId, String answerText, boolean correct) {
        this.answerId = answerId;
        this.questionId = questionId;
        this.answerText = answerText;
        this.correct = correct;
    }

    public int getAnswerId() {
        return answerId;
    }

    public int getQuestionId() {
        return questionId;
    }

    public String getAnswerText() {
        return answerText;
    }

    public boolean isCorrect() {
        return correct;
    }
}
