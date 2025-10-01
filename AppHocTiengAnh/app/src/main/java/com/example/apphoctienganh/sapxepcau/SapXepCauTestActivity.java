package com.example.apphoctienganh.sapxepcau;

import android.content.Intent;
import android.graphics.Typeface;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import com.example.apphoctienganh.MainActivity;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.ArrayList;

public class SapXepCauTestActivity extends AppCompatActivity {

    private List<SentenceExercise> exercises;
    private int currentExerciseIndex = 0;
    private int score = 0;
    private TextView questionText, targetText, scoreText, progressText;
    private LinearLayout wordButtonsLayout, selectedWordsLayout;
    private Button checkButton, nextButton, resetButton;
    private List<String> selectedWords;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        try {
            setTitle("Sắp xếp câu tiếng Anh");

            // Khởi tạo dữ liệu bài tập
            initExerciseData();

            // Tạo layout
            createLayout();

            // Hiển thị bài tập đầu tiên
            displayCurrentExercise();

            Toast.makeText(this, "Sắp xếp các từ thành câu hoàn chỉnh!", Toast.LENGTH_SHORT).show();

        } catch (Exception e) {
            Toast.makeText(this, "Lỗi: " + e.getMessage(), Toast.LENGTH_LONG).show();
            finish();
        }
    }

    private void initExerciseData() {
        exercises = Arrays.asList(
            new SentenceExercise(
                "Sắp xếp thành câu: 'Tôi là học sinh'",
                Arrays.asList("I", "am", "a", "student"),
                "I am a student"
            ),
            new SentenceExercise(
                "Sắp xếp thành câu: 'Anh ấy thích đọc sách'",
                Arrays.asList("He", "likes", "reading", "books"),
                "He likes reading books"
            ),
            new SentenceExercise(
                "Sắp xếp thành câu: 'Chúng tôi đang học tiếng Anh'",
                Arrays.asList("We", "are", "learning", "English"),
                "We are learning English"
            ),
            new SentenceExercise(
                "Sắp xếp thành câu: 'Cô ấy có một chiếc xe đạp màu đỏ'",
                Arrays.asList("She", "has", "a", "red", "bicycle"),
                "She has a red bicycle"
            ),
            new SentenceExercise(
                "Sắp xếp thành câu: 'Họ đang chơi bóng đá trong công viên'",
                Arrays.asList("They", "are", "playing", "football", "in", "the", "park"),
                "They are playing football in the park"
            ),
            new SentenceExercise(
                "Sắp xếp thành câu: 'Tôi thích ăn pizza'",
                Arrays.asList("I", "like", "eating", "pizza"),
                "I like eating pizza"
            )
        );
        selectedWords = new ArrayList<>();
    }

    private void createLayout() {
        LinearLayout mainLayout = new LinearLayout(this);
        mainLayout.setOrientation(LinearLayout.VERTICAL);
        mainLayout.setPadding(20, 20, 20, 20);
        mainLayout.setBackgroundColor(0xFFF5F5F5);

        // Header
        TextView headerTitle = new TextView(this);
        headerTitle.setText("🔤 SẮP XẾP CÂU TIẾNG ANH");
        headerTitle.setTextSize(20);
        headerTitle.setTextColor(0xFFFF6F00);
        headerTitle.setPadding(0, 0, 0, 16);
        headerTitle.setGravity(android.view.Gravity.CENTER);
        headerTitle.setTypeface(null, android.graphics.Typeface.BOLD);
        mainLayout.addView(headerTitle);

        // Progress and Score
        LinearLayout statsLayout = new LinearLayout(this);
        statsLayout.setOrientation(LinearLayout.HORIZONTAL);
        statsLayout.setGravity(android.view.Gravity.CENTER);

        progressText = new TextView(this);
        progressText.setTextSize(14);
        progressText.setTextColor(0xFF666666);
        progressText.setPadding(16, 8, 16, 8);

        scoreText = new TextView(this);
        scoreText.setTextSize(14);
        scoreText.setTextColor(0xFF1976D2);
        scoreText.setTypeface(null, android.graphics.Typeface.BOLD);
        scoreText.setPadding(16, 8, 16, 8);
        scoreText.setBackgroundColor(0xFFE3F2FD);

        statsLayout.addView(progressText);
        statsLayout.addView(scoreText);
        mainLayout.addView(statsLayout);

        // Question Card
        CardView questionCard = new CardView(this);
        LinearLayout.LayoutParams cardParams = new LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        );
        cardParams.setMargins(0, 20, 0, 20);
        questionCard.setLayoutParams(cardParams);
        questionCard.setCardElevation(4);
        questionCard.setRadius(12);
        questionCard.setCardBackgroundColor(0xFFFFFFFF);

        LinearLayout questionLayout = new LinearLayout(this);
        questionLayout.setOrientation(LinearLayout.VERTICAL);
        questionLayout.setPadding(20, 20, 20, 20);

        questionText = new TextView(this);
        questionText.setTextSize(16);
        questionText.setTextColor(0xFF212121);
        questionText.setTypeface(null, android.graphics.Typeface.BOLD);
        questionText.setPadding(0, 0, 0, 16);
        questionLayout.addView(questionText);

        TextView instructionText = new TextView(this);
        instructionText.setText("📝 Nhấn vào các từ để sắp xếp thành câu:");
        instructionText.setTextSize(14);
        instructionText.setTextColor(0xFF666666);
        instructionText.setPadding(0, 0, 0, 16);
        questionLayout.addView(instructionText);

        questionCard.addView(questionLayout);
        mainLayout.addView(questionCard);

        // Selected words area
        CardView selectedCard = new CardView(this);
        LinearLayout.LayoutParams selectedCardParams = new LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        );
        selectedCardParams.setMargins(0, 0, 0, 16);
        selectedCard.setLayoutParams(selectedCardParams);
        selectedCard.setCardElevation(2);
        selectedCard.setRadius(8);
        selectedCard.setCardBackgroundColor(0xFFF0F0F0);

        LinearLayout selectedLayout = new LinearLayout(this);
        selectedLayout.setOrientation(LinearLayout.VERTICAL);
        selectedLayout.setPadding(16, 16, 16, 16);

        TextView selectedLabel = new TextView(this);
        selectedLabel.setText("📄 Câu của bạn:");
        selectedLabel.setTextSize(14);
        selectedLabel.setTextColor(0xFF333333);
        selectedLabel.setTypeface(null, android.graphics.Typeface.BOLD);
        selectedLayout.addView(selectedLabel);

        selectedWordsLayout = new LinearLayout(this);
        selectedWordsLayout.setOrientation(LinearLayout.HORIZONTAL);
        selectedWordsLayout.setPadding(0, 8, 0, 0);
        selectedLayout.addView(selectedWordsLayout);

        selectedCard.addView(selectedLayout);
        mainLayout.addView(selectedCard);

        // Word buttons area
        TextView wordsLabel = new TextView(this);
        wordsLabel.setText("🔤 Các từ cần sắp xếp:");
        wordsLabel.setTextSize(14);
        wordsLabel.setTextColor(0xFF333333);
        wordsLabel.setTypeface(null, android.graphics.Typeface.BOLD);
        wordsLabel.setPadding(0, 0, 0, 8);
        mainLayout.addView(wordsLabel);

        wordButtonsLayout = new LinearLayout(this);
        wordButtonsLayout.setOrientation(LinearLayout.VERTICAL);
        mainLayout.addView(wordButtonsLayout);

        // Control buttons
        LinearLayout buttonLayout = new LinearLayout(this);
        buttonLayout.setOrientation(LinearLayout.HORIZONTAL);
        buttonLayout.setPadding(0, 20, 0, 16);
        buttonLayout.setGravity(android.view.Gravity.CENTER);

        resetButton = createControlButton("🔄 Làm lại", 0xFFFF9800);
        resetButton.setOnClickListener(v -> resetExercise());

        checkButton = createControlButton("✅ Kiểm tra", 0xFF4CAF50);
        checkButton.setOnClickListener(v -> checkAnswer());

        nextButton = createControlButton("➡️ Tiếp theo", 0xFF2196F3);
        nextButton.setOnClickListener(v -> nextExercise());
        nextButton.setEnabled(false);

        buttonLayout.addView(resetButton);
        addSpacer(buttonLayout, 16);
        buttonLayout.addView(checkButton);
        addSpacer(buttonLayout, 16);
        buttonLayout.addView(nextButton);

        mainLayout.addView(buttonLayout);

        // Back button
        Button backButton = createControlButton("🏠 Quay về trang chủ", 0xFF616161);
        LinearLayout.LayoutParams backParams = new LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        );
        backParams.setMargins(20, 16, 20, 0);
        backButton.setLayoutParams(backParams);
        backButton.setOnClickListener(v -> {
            Intent intent = new Intent(this, MainActivity.class);
            startActivity(intent);
            finish();
        });
        mainLayout.addView(backButton);

        setContentView(mainLayout);
    }

    private void displayCurrentExercise() {
        if (currentExerciseIndex < exercises.size()) {
            SentenceExercise exercise = exercises.get(currentExerciseIndex);

            questionText.setText(exercise.question);
            progressText.setText("Bài " + (currentExerciseIndex + 1) + "/" + exercises.size());
            scoreText.setText("🏆 " + score + "/" + exercises.size());

            selectedWords.clear();
            updateSelectedWordsDisplay();
            createWordButtons(exercise.scrambledWords);

            checkButton.setEnabled(true);
            nextButton.setEnabled(false);
        } else {
            showFinalResult();
        }
    }

    private void createWordButtons(List<String> words) {
        wordButtonsLayout.removeAllViews();

        // Shuffle words để tạo độ khó
        List<String> shuffledWords = new ArrayList<>(words);
        Collections.shuffle(shuffledWords);

        // Tạo các hàng button (3 buttons mỗi hàng)
        LinearLayout currentRow = null;
        for (int i = 0; i < shuffledWords.size(); i++) {
            if (i % 3 == 0) {
                currentRow = new LinearLayout(this);
                currentRow.setOrientation(LinearLayout.HORIZONTAL);
                currentRow.setGravity(android.view.Gravity.CENTER);
                currentRow.setPadding(0, 8, 0, 8);
                wordButtonsLayout.addView(currentRow);
            }

            Button wordButton = createWordButton(shuffledWords.get(i));
            currentRow.addView(wordButton);

            if (i % 3 < 2 && i < shuffledWords.size() - 1) {
                addSpacer(currentRow, 12);
            }
        }
    }

    private Button createWordButton(String word) {
        Button button = new Button(this);
        button.setText(word);
        button.setTextSize(14);
        button.setTextColor(0xFF1976D2);
        button.setBackgroundColor(0xFFE3F2FD);
        button.setPadding(20, 12, 20, 12);
        button.setAllCaps(false);

        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
            0,
            LinearLayout.LayoutParams.WRAP_CONTENT,
            1.0f
        );
        button.setLayoutParams(params);

        button.setOnClickListener(v -> {
            selectedWords.add(word);
            updateSelectedWordsDisplay();
            button.setEnabled(false);
            button.setBackgroundColor(0xFFBDBDBD);
            button.setTextColor(0xFF616161);
        });

        return button;
    }

    private void updateSelectedWordsDisplay() {
        selectedWordsLayout.removeAllViews();

        if (selectedWords.isEmpty()) {
            TextView emptyText = new TextView(this);
            emptyText.setText("(Chọn từ để tạo câu)");
            emptyText.setTextColor(0xFF999999);
            emptyText.setTextSize(Typeface.ITALIC);
            selectedWordsLayout.addView(emptyText);
        } else {
            for (int i = 0; i < selectedWords.size(); i++) {
                TextView wordText = new TextView(this);
                wordText.setText(selectedWords.get(i));
                wordText.setTextSize(16);
                wordText.setTextColor(0xFF2E7D32);
                wordText.setTypeface(null, Typeface.BOLD);
                wordText.setPadding(8, 4, 8, 4);
                wordText.setBackgroundColor(0xFFE8F5E8);

                selectedWordsLayout.addView(wordText);

                if (i < selectedWords.size() - 1) {
                    addSpacer(selectedWordsLayout, 8);
                }
            }
        }
    }

    private void checkAnswer() {
        if (selectedWords.isEmpty()) {
            Toast.makeText(this, "Vui lòng chọn ít nhất một từ!", Toast.LENGTH_SHORT).show();
            return;
        }

        String userAnswer = String.join(" ", selectedWords);
        String correctAnswer = exercises.get(currentExerciseIndex).correctSentence;

        boolean isCorrect = userAnswer.equals(correctAnswer);

        if (isCorrect) {
            score++;
            Toast.makeText(this, "🎉 Chính xác! '" + correctAnswer + "'", Toast.LENGTH_LONG).show();
        } else {
            Toast.makeText(this, "❌ Sai rồi!\nĐáp án đúng: '" + correctAnswer + "'", Toast.LENGTH_LONG).show();
        }

        scoreText.setText("🏆 " + score + "/" + exercises.size());
        checkButton.setEnabled(false);
        nextButton.setEnabled(true);

        // Disable all word buttons
        disableAllWordButtons();
    }

    private void resetExercise() {
        selectedWords.clear();
        updateSelectedWordsDisplay();
        displayCurrentExercise();
    }

    private void nextExercise() {
        currentExerciseIndex++;
        displayCurrentExercise();
    }

    private void disableAllWordButtons() {
        for (int i = 0; i < wordButtonsLayout.getChildCount(); i++) {
            View row = wordButtonsLayout.getChildAt(i);
            if (row instanceof LinearLayout) {
                LinearLayout rowLayout = (LinearLayout) row;
                for (int j = 0; j < rowLayout.getChildCount(); j++) {
                    View child = rowLayout.getChildAt(j);
                    if (child instanceof Button) {
                        child.setEnabled(false);
                    }
                }
            }
        }
    }

    private void showFinalResult() {
        double percentage = (double) score / exercises.size() * 100;
        String grade = percentage >= 80 ? "Xuất sắc" :
                      percentage >= 60 ? "Khá" : "Cần luyện tập thêm";

        LinearLayout resultLayout = new LinearLayout(this);
        resultLayout.setOrientation(LinearLayout.VERTICAL);
        resultLayout.setPadding(32, 32, 32, 32);
        resultLayout.setGravity(android.view.Gravity.CENTER);
        resultLayout.setBackgroundColor(0xFFF5F5F5);

        TextView resultTitle = new TextView(this);
        resultTitle.setText("🏆 KẾT QUẢ SẮP XẾP CÂU");
        resultTitle.setTextSize(20);
        resultTitle.setTextColor(0xFFFF6F00);
        resultTitle.setGravity(android.view.Gravity.CENTER);
        resultTitle.setTypeface(null, android.graphics.Typeface.BOLD);
        resultTitle.setPadding(0, 0, 0, 24);
        resultLayout.addView(resultTitle);

        TextView finalScore = new TextView(this);
        finalScore.setText("Điểm số: " + score + "/" + exercises.size() + "\n" +
                          String.format("%.1f", percentage) + "% - " + grade);
        finalScore.setTextSize(18);
        finalScore.setTextColor(0xFF212121);
        finalScore.setGravity(android.view.Gravity.CENTER);
        finalScore.setPadding(20, 20, 20, 24);
        finalScore.setBackgroundColor(0xFFFFFFFF);
        resultLayout.addView(finalScore);

        Button restartButton = createControlButton("🔄 Làm lại", 0xFF4CAF50);
        Button backButton = createControlButton("🏠 Về trang chủ", 0xFF2196F3);

        LinearLayout.LayoutParams buttonParams = new LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT
        );
        buttonParams.setMargins(0, 8, 0, 8);

        restartButton.setLayoutParams(buttonParams);
        backButton.setLayoutParams(buttonParams);

        restartButton.setOnClickListener(v -> {
            currentExerciseIndex = 0;
            score = 0;
            createLayout();
            displayCurrentExercise();
        });

        backButton.setOnClickListener(v -> {
            Intent intent = new Intent(this, MainActivity.class);
            startActivity(intent);
            finish();
        });

        resultLayout.addView(restartButton);
        resultLayout.addView(backButton);
        setContentView(resultLayout);
    }

    private Button createControlButton(String text, int backgroundColor) {
        Button button = new Button(this);
        button.setText(text);
        button.setTextSize(13);
        button.setTextColor(0xFFFFFFFF);
        button.setBackgroundColor(backgroundColor);
        button.setPadding(16, 12, 16, 12);
        button.setAllCaps(false);

        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
            0, LinearLayout.LayoutParams.WRAP_CONTENT, 1.0f
        );
        button.setLayoutParams(params);

        return button;
    }

    private void addSpacer(LinearLayout layout, int width) {
        View spacer = new View(this);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(width, 0);
        spacer.setLayoutParams(params);
        layout.addView(spacer);
    }

    private static class SentenceExercise {
        String question;
        List<String> scrambledWords;
        String correctSentence;

        SentenceExercise(String question, List<String> scrambledWords, String correctSentence) {
            this.question = question;
            this.scrambledWords = scrambledWords;
            this.correctSentence = correctSentence;
        }
    }
}
