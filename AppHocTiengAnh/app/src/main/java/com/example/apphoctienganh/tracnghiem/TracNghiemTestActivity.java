package com.example.apphoctienganh.tracnghiem;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import com.example.apphoctienganh.MainActivity;

import java.util.Arrays;
import java.util.List;

public class TracNghiemTestActivity extends AppCompatActivity {

    private List<QuizQuestion> quizQuestions;
    private int currentQuestionIndex = 0;
    private int score = 0;
    private TextView questionText;
    private RadioGroup optionsGroup;
    private Button submitButton, nextButton;
    private TextView scoreText, progressText;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        try {
            setTitle("Trắc nghiệm tiếng Anh");

            // Khởi tạo dữ liệu câu hỏi
            initQuizData();

            // Tạo layout
            createLayout();

            // Hiển thị câu hỏi đầu tiên
            displayCurrentQuestion();

            Toast.makeText(this, "Bắt đầu bài trắc nghiệm!", Toast.LENGTH_SHORT).show();

        } catch (Exception e) {
            Toast.makeText(this, "Lỗi: " + e.getMessage(), Toast.LENGTH_LONG).show();
            finish();
        }
    }

    private void initQuizData() {
        quizQuestions = Arrays.asList(
            new QuizQuestion("What does 'Hello' mean in Vietnamese?",
                Arrays.asList("Tạm biệt", "Xin chào", "Cảm ơn", "Xin lỗi"), 1),
            new QuizQuestion("Choose the correct translation for 'Thank you':",
                Arrays.asList("Xin lỗi", "Làm ơn", "Cảm ơn", "Tạm biệt"), 2),
            new QuizQuestion("What is the English word for 'Nước'?",
                Arrays.asList("Water", "Food", "House", "Car"), 0),
            new QuizQuestion("'Good morning' means:",
                Arrays.asList("Chúc ngủ ngon", "Chào buổi sáng", "Chào buổi chiều", "Chúc may mắn"), 1),
            new QuizQuestion("Which word means 'Không' in English?",
                Arrays.asList("Yes", "Maybe", "No", "Please"), 2),
            new QuizQuestion("'Sorry' in Vietnamese is:",
                Arrays.asList("Cảm ơn", "Xin lỗi", "Xin chào", "Tạm biệt"), 1),
            new QuizQuestion("What does 'Please' mean?",
                Arrays.asList("Cảm ơn", "Xin lỗi", "Làm ơn", "Tạm biệt"), 2),
            new QuizQuestion("The English word for 'Thức ăn' is:",
                Arrays.asList("Water", "Food", "Home", "School"), 1)
        );
    }

    private void createLayout() {
        LinearLayout mainLayout = new LinearLayout(this);
        mainLayout.setOrientation(LinearLayout.VERTICAL);
        mainLayout.setPadding(24, 24, 24, 24);
        mainLayout.setBackgroundColor(0xFFF5F5F5);

        // Header
        TextView headerTitle = new TextView(this);
        headerTitle.setText("🎯 TRẮC NGHIỆM TIẾNG ANH");
        headerTitle.setTextSize(20);
        headerTitle.setTextColor(0xFFD32F2F);
        headerTitle.setPadding(0, 0, 0, 16);
        headerTitle.setGravity(android.view.Gravity.CENTER);
        headerTitle.setTypeface(null, android.graphics.Typeface.BOLD);
        mainLayout.addView(headerTitle);

        // Progress
        progressText = new TextView(this);
        progressText.setTextSize(14);
        progressText.setTextColor(0xFF666666);
        progressText.setGravity(android.view.Gravity.CENTER);
        progressText.setPadding(0, 0, 0, 16);
        mainLayout.addView(progressText);

        // Score
        scoreText = new TextView(this);
        scoreText.setTextSize(16);
        scoreText.setTextColor(0xFF1976D2);
        scoreText.setGravity(android.view.Gravity.CENTER);
        scoreText.setPadding(16, 16, 16, 16);
        scoreText.setBackgroundColor(0xFFE3F2FD);
        scoreText.setTypeface(null, android.graphics.Typeface.BOLD);
        mainLayout.addView(scoreText);

        // Question Card
        CardView questionCard = new CardView(this);
        LinearLayout.LayoutParams cardParams = new LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        );
        cardParams.setMargins(0, 24, 0, 24);
        questionCard.setLayoutParams(cardParams);
        questionCard.setCardElevation(6);
        questionCard.setRadius(16);
        questionCard.setCardBackgroundColor(0xFFFFFFFF);

        LinearLayout questionLayout = new LinearLayout(this);
        questionLayout.setOrientation(LinearLayout.VERTICAL);
        questionLayout.setPadding(24, 24, 24, 24);

        questionText = new TextView(this);
        questionText.setTextSize(18);
        questionText.setTextColor(0xFF212121);
        questionText.setTypeface(null, android.graphics.Typeface.BOLD);
        questionText.setPadding(0, 0, 0, 24);
        questionLayout.addView(questionText);

        optionsGroup = new RadioGroup(this);
        optionsGroup.setOrientation(RadioGroup.VERTICAL);
        questionLayout.addView(optionsGroup);

        questionCard.addView(questionLayout);
        mainLayout.addView(questionCard);

        // Buttons
        LinearLayout buttonLayout = new LinearLayout(this);
        buttonLayout.setOrientation(LinearLayout.HORIZONTAL);
        buttonLayout.setPadding(0, 16, 0, 16);
        buttonLayout.setGravity(android.view.Gravity.CENTER);

        submitButton = createButton("✅ Trả lời", 0xFF4CAF50);
        submitButton.setOnClickListener(v -> checkAnswer());

        nextButton = createButton("➡️ Câu tiếp", 0xFF2196F3);
        nextButton.setOnClickListener(v -> nextQuestion());
        nextButton.setEnabled(false);

        buttonLayout.addView(submitButton);

        View spacer = new View(this);
        LinearLayout.LayoutParams spacerParams = new LinearLayout.LayoutParams(32, 0);
        spacer.setLayoutParams(spacerParams);
        buttonLayout.addView(spacer);

        buttonLayout.addView(nextButton);
        mainLayout.addView(buttonLayout);

        // Back button
        Button backButton = createButton("🏠 Quay về trang chủ", 0xFF616161);
        LinearLayout.LayoutParams backParams = new LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        );
        backParams.setMargins(32, 24, 32, 0);
        backButton.setLayoutParams(backParams);
        backButton.setOnClickListener(v -> {
            Intent intent = new Intent(this, MainActivity.class);
            startActivity(intent);
            finish();
        });
        mainLayout.addView(backButton);

        setContentView(mainLayout);
    }

    private void displayCurrentQuestion() {
        if (currentQuestionIndex < quizQuestions.size()) {
            QuizQuestion question = quizQuestions.get(currentQuestionIndex);

            questionText.setText("Câu " + (currentQuestionIndex + 1) + ": " + question.question);
            progressText.setText("Tiến độ: " + (currentQuestionIndex + 1) + "/" + quizQuestions.size());
            scoreText.setText("🏆 Điểm số: " + score + "/" + quizQuestions.size());

            optionsGroup.removeAllViews();

            for (int i = 0; i < question.options.size(); i++) {
                RadioButton radioButton = new RadioButton(this);
                radioButton.setText((char)('A' + i) + ". " + question.options.get(i));
                radioButton.setTextSize(16);
                radioButton.setPadding(16, 12, 16, 12);
                radioButton.setId(i);
                optionsGroup.addView(radioButton);
            }

            submitButton.setEnabled(true);
            nextButton.setEnabled(false);
        } else {
            showFinalResult();
        }
    }

    private void checkAnswer() {
        int selectedId = optionsGroup.getCheckedRadioButtonId();
        if (selectedId == -1) {
            Toast.makeText(this, "Vui lòng chọn một đáp án!", Toast.LENGTH_SHORT).show();
            return;
        }

        QuizQuestion currentQuestion = quizQuestions.get(currentQuestionIndex);
        boolean isCorrect = selectedId == currentQuestion.correctAnswer;

        if (isCorrect) {
            score++;
            Toast.makeText(this, "🎉 Chính xác! +1 điểm", Toast.LENGTH_SHORT).show();
        } else {
            String correctOption = (char)('A' + currentQuestion.correctAnswer) + ". " +
                currentQuestion.options.get(currentQuestion.correctAnswer);
            Toast.makeText(this, "❌ Sai rồi! Đáp án đúng: " + correctOption, Toast.LENGTH_LONG).show();
        }

        // Highlight correct answer
        for (int i = 0; i < optionsGroup.getChildCount(); i++) {
            RadioButton rb = (RadioButton) optionsGroup.getChildAt(i);
            if (i == currentQuestion.correctAnswer) {
                rb.setTextColor(0xFF4CAF50); // Green for correct
                rb.setTypeface(null, android.graphics.Typeface.BOLD);
            } else if (i == selectedId && !isCorrect) {
                rb.setTextColor(0xFFD32F2F); // Red for wrong selection
            }
            rb.setEnabled(false);
        }

        scoreText.setText("🏆 Điểm số: " + score + "/" + quizQuestions.size());
        submitButton.setEnabled(false);
        nextButton.setEnabled(true);
    }

    private void nextQuestion() {
        currentQuestionIndex++;
        displayCurrentQuestion();
    }

    private void showFinalResult() {
        double percentage = (double) score / quizQuestions.size() * 100;
        String grade;
        String emoji;

        if (percentage >= 90) {
            grade = "Xuất sắc";
            emoji = "🏆";
        } else if (percentage >= 80) {
            grade = "Giỏi";
            emoji = "🥇";
        } else if (percentage >= 70) {
            grade = "Khá";
            emoji = "🥈";
        } else if (percentage >= 60) {
            grade = "Trung bình";
            emoji = "🥉";
        } else {
            grade = "Cần cố gắng thêm";
            emoji = "📚";
        }

        LinearLayout resultLayout = new LinearLayout(this);
        resultLayout.setOrientation(LinearLayout.VERTICAL);
        resultLayout.setPadding(32, 32, 32, 32);
        resultLayout.setGravity(android.view.Gravity.CENTER);
        resultLayout.setBackgroundColor(0xFFF5F5F5);

        TextView resultTitle = new TextView(this);
        resultTitle.setText(emoji + " KẾT QUẢ TRẮC NGHIỆM");
        resultTitle.setTextSize(22);
        resultTitle.setTextColor(0xFF1976D2);
        resultTitle.setGravity(android.view.Gravity.CENTER);
        resultTitle.setTypeface(null, android.graphics.Typeface.BOLD);
        resultTitle.setPadding(0, 0, 0, 32);
        resultLayout.addView(resultTitle);

        TextView finalScore = new TextView(this);
        finalScore.setText("Điểm số: " + score + "/" + quizQuestions.size() + "\n" +
                          "Phần trăm: " + String.format("%.1f", percentage) + "%\n" +
                          "Xếp loại: " + grade);
        finalScore.setTextSize(18);
        finalScore.setTextColor(0xFF212121);
        finalScore.setGravity(android.view.Gravity.CENTER);
        finalScore.setPadding(24, 24, 24, 32);
        finalScore.setBackgroundColor(0xFFFFFFFF);
        resultLayout.addView(finalScore);

        Button restartButton = createButton("🔄 Làm lại", 0xFF4CAF50);
        restartButton.setOnClickListener(v -> {
            currentQuestionIndex = 0;
            score = 0;
            createLayout();
            displayCurrentQuestion();
        });

        Button backButton = createButton("🏠 Về trang chủ", 0xFF2196F3);
        backButton.setOnClickListener(v -> {
            Intent intent = new Intent(this, MainActivity.class);
            startActivity(intent);
            finish();
        });

        LinearLayout.LayoutParams buttonParams = new LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        );
        buttonParams.setMargins(0, 16, 0, 8);

        restartButton.setLayoutParams(buttonParams);
        backButton.setLayoutParams(buttonParams);

        resultLayout.addView(restartButton);
        resultLayout.addView(backButton);

        setContentView(resultLayout);
    }

    private Button createButton(String text, int backgroundColor) {
        Button button = new Button(this);
        button.setText(text);
        button.setTextSize(14);
        button.setTextColor(0xFFFFFFFF);
        button.setBackgroundColor(backgroundColor);
        button.setPadding(24, 16, 24, 16);
        button.setAllCaps(false);

        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
            0,
            LinearLayout.LayoutParams.WRAP_CONTENT,
            1.0f
        );
        button.setLayoutParams(params);

        return button;
    }

    private static class QuizQuestion {
        String question;
        List<String> options;
        int correctAnswer;

        QuizQuestion(String question, List<String> options, int correctAnswer) {
            this.question = question;
            this.options = options;
            this.correctAnswer = correctAnswer;
        }
    }
}
