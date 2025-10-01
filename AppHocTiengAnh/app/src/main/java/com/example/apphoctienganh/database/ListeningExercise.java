package com.example.apphoctienganh.database;

public class ListeningExercise {
    private long id;
    private String instruction;
    private String audioText;
    private String question;
    private String optionA;
    private String optionB;
    private String optionC;
    private String optionD;
    private int correctAnswer;
    private String difficulty;
    private String category;
    private String createdAt;

    // Constructor mặc định
    public ListeningExercise() {
    }

    // Constructor đầy đủ
    public ListeningExercise(long id, String instruction, String audioText, String question,
                           String optionA, String optionB, String optionC, String optionD,
                           int correctAnswer, String difficulty, String category, String createdAt) {
        this.id = id;
        this.instruction = instruction;
        this.audioText = audioText;
        this.question = question;
        this.optionA = optionA;
        this.optionB = optionB;
        this.optionC = optionC;
        this.optionD = optionD;
        this.correctAnswer = correctAnswer;
        this.difficulty = difficulty;
        this.category = category;
        this.createdAt = createdAt;
    }

    // Constructor không có ID (cho việc tạo mới)
    public ListeningExercise(String instruction, String audioText, String question,
                           String optionA, String optionB, String optionC, String optionD,
                           int correctAnswer, String difficulty, String category) {
        this.instruction = instruction;
        this.audioText = audioText;
        this.question = question;
        this.optionA = optionA;
        this.optionB = optionB;
        this.optionC = optionC;
        this.optionD = optionD;
        this.correctAnswer = correctAnswer;
        this.difficulty = difficulty;
        this.category = category;
    }

    // Getter methods
    public long getId() {
        return id;
    }

    public String getInstruction() {
        return instruction;
    }

    public String getAudioText() {
        return audioText;
    }

    public String getQuestion() {
        return question;
    }

    public String getOptionA() {
        return optionA;
    }

    public String getOptionB() {
        return optionB;
    }

    public String getOptionC() {
        return optionC;
    }

    public String getOptionD() {
        return optionD;
    }

    public int getCorrectAnswer() {
        return correctAnswer;
    }

    public String getDifficulty() {
        return difficulty;
    }

    public String getCategory() {
        return category;
    }

    public String getCreatedAt() {
        return createdAt;
    }

    // Setter methods
    public void setId(long id) {
        this.id = id;
    }

    public void setInstruction(String instruction) {
        this.instruction = instruction;
    }

    public void setAudioText(String audioText) {
        this.audioText = audioText;
    }

    public void setQuestion(String question) {
        this.question = question;
    }

    public void setOptionA(String optionA) {
        this.optionA = optionA;
    }

    public void setOptionB(String optionB) {
        this.optionB = optionB;
    }

    public void setOptionC(String optionC) {
        this.optionC = optionC;
    }

    public void setOptionD(String optionD) {
        this.optionD = optionD;
    }

    public void setCorrectAnswer(int correctAnswer) {
        this.correctAnswer = correctAnswer;
    }

    public void setDifficulty(String difficulty) {
        this.difficulty = difficulty;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public void setCreatedAt(String createdAt) {
        this.createdAt = createdAt;
    }

    // Phương thức tiện ích
    @Override
    public String toString() {
        return "ListeningExercise{" +
                "id=" + id +
                ", instruction='" + instruction + '\'' +
                ", audioText='" + audioText + '\'' +
                ", question='" + question + '\'' +
                ", optionA='" + optionA + '\'' +
                ", optionB='" + optionB + '\'' +
                ", optionC='" + optionC + '\'' +
                ", optionD='" + optionD + '\'' +
                ", correctAnswer=" + correctAnswer +
                ", difficulty='" + difficulty + '\'' +
                ", category='" + category + '\'' +
                ", createdAt='" + createdAt + '\'' +
                '}';
    }

    // Phương thức để lấy option theo index
    public String getOptionByIndex(int index) {
        switch (index) {
            case 0: return optionA;
            case 1: return optionB;
            case 2: return optionC;
            case 3: return optionD;
            default: return "";
        }
    }

    // Phương thức để kiểm tra câu trả lời có đúng không
    public boolean isCorrectAnswer(int userAnswer) {
        return userAnswer == correctAnswer;
    }

    // Phương thức để lấy câu trả lời đúng dưới dạng text
    public String getCorrectAnswerText() {
        return getOptionByIndex(correctAnswer);
    }
}
