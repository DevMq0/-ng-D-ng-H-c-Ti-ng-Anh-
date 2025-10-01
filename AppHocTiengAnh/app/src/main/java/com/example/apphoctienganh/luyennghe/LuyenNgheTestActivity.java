package com.example.apphoctienganh.luyennghe;

import android.content.Intent;
import android.os.Bundle;
import android.speech.tts.TextToSpeech;
import android.media.AudioManager;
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
import com.example.apphoctienganh.database.ComprehensiveDBHelper;

import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import android.content.ContentValues;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;

public class LuyenNgheTestActivity extends AppCompatActivity implements TextToSpeech.OnInitListener {

    private List<ListeningExercise> exercises;
    private int currentExerciseIndex = 0;
    private int score = 0;
    private TextView questionText, scoreText, progressText;
    private RadioGroup optionsGroup;
    private Button playButton, submitButton, nextButton;
    private TextToSpeech textToSpeech;
    private boolean hasPlayedAudio = false;
    private ComprehensiveDBHelper dbHelper;
    private long startTime;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        try {
            setTitle("Luyện nghe tiếng Anh");

            // Khởi tạo Database Helper - sử dụng getInstance() thay vì constructor
            dbHelper = ComprehensiveDBHelper.getInstance(this);

            // Khởi tạo TextToSpeech
            textToSpeech = new TextToSpeech(this, this);

            // Tải dữ liệu bài tập từ database
            loadExercisesFromDatabase();

            // Tạo layout
            createLayout();

            // Hiển thị bài tập đầu tiên
            displayCurrentExercise();

            // Ghi lại thời gian bắt đầu
            startTime = System.currentTimeMillis();

            Toast.makeText(this, "Hãy nghe kỹ và chọn đáp án đúng nhất!", Toast.LENGTH_SHORT).show();

        } catch (Exception e) {
            Toast.makeText(this, "Lỗi: " + e.getMessage(), Toast.LENGTH_LONG).show();
            finish();
        }
    }

    private void loadExercisesFromDatabase() {
        try {
            // Lấy bài tập từ database thông qua method trong class này
            exercises = getAllExercises();

            if (exercises.isEmpty()) {
                Toast.makeText(this, "Không có bài tập nào trong database!", Toast.LENGTH_LONG).show();
                // Sử dụng dữ liệu mẫu thay vì finish()
                initFallbackData();
                return;
            }

            Toast.makeText(this, "Đã tải " + exercises.size() + " bài tập từ database", Toast.LENGTH_SHORT).show();

        } catch (Exception e) {
            Toast.makeText(this, "Lỗi khi tải dữ liệu: " + e.getMessage(), Toast.LENGTH_LONG).show();
            // Fallback to hardcoded data nếu có lỗi
            initFallbackData();
        }
    }

    private void initFallbackData() {
        // Dữ liệu dự phòng nếu database có vấn đề
        exercises = java.util.Arrays.asList(
            new ListeningExercise(
                "Listen to the greeting:",
                "Hello! How are you today?",
                "What is the person saying?",
                java.util.Arrays.asList("Goodbye", "Hello! How are you today?", "Thank you", "Sorry"),
                1
            ),
            new ListeningExercise(
                "Listen to the introduction:",
                "My name is John. I am a student.",
                "What does John say about himself?",
                java.util.Arrays.asList("He is a teacher", "He is a student", "He is a doctor", "He is a worker"),
                1
            ),
            new ListeningExercise(
                "Listen to the time:",
                "It is eight o'clock in the morning.",
                "What time is it?",
                java.util.Arrays.asList("7:00 AM", "8:00 AM", "9:00 AM", "8:00 PM"),
                1
            ),
            new ListeningExercise(
                "Listen to the weather:",
                "Today is sunny and warm.",
                "How is the weather?",
                java.util.Arrays.asList("Cold and rainy", "Sunny and warm", "Cloudy", "Windy"),
                1
            ),
            new ListeningExercise(
                "Listen to the food order:",
                "I would like a pizza and a coke, please.",
                "What does the person want?",
                java.util.Arrays.asList("Burger and water", "Pizza and coke", "Sandwich and tea", "Salad and juice"),
                1
            ),
            new ListeningExercise(
                "Listen to the direction:",
                "Turn left at the traffic light, then go straight.",
                "What are the directions?",
                java.util.Arrays.asList("Turn right, then stop", "Turn left, then go straight", "Go back", "Turn around"),
                1
            )
        );
    }

    private void createLayout() {
        LinearLayout mainLayout = new LinearLayout(this);
        mainLayout.setOrientation(LinearLayout.VERTICAL);
        mainLayout.setPadding(20, 20, 20, 20);
        mainLayout.setBackgroundColor(0xFFF5F5F5);

        // Header
        TextView headerTitle = new TextView(this);
        headerTitle.setText("🎧 LUYỆN NGHE TIẾNG ANH");
        headerTitle.setTextSize(20);
        headerTitle.setTextColor(0xFF673AB7);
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

        // Audio Card
        CardView audioCard = new CardView(this);
        LinearLayout.LayoutParams audioCardParams = new LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        );
        audioCardParams.setMargins(0, 20, 0, 20);
        audioCard.setLayoutParams(audioCardParams);
        audioCard.setCardElevation(4);
        audioCard.setRadius(16);
        audioCard.setCardBackgroundColor(0xFFEDE7F6);

        LinearLayout audioLayout = new LinearLayout(this);
        audioLayout.setOrientation(LinearLayout.VERTICAL);
        audioLayout.setPadding(24, 24, 24, 24);
        audioLayout.setGravity(android.view.Gravity.CENTER);

        questionText = new TextView(this);
        questionText.setTextSize(16);
        questionText.setTextColor(0xFF512DA8);
        questionText.setTypeface(null, android.graphics.Typeface.BOLD);
        questionText.setGravity(android.view.Gravity.CENTER);
        questionText.setPadding(0, 0, 0, 16);
        audioLayout.addView(questionText);

        playButton = new Button(this);
        playButton.setText("🔊 Phát âm thanh");
        playButton.setTextSize(16);
        playButton.setTextColor(0xFFFFFFFF);
        playButton.setBackgroundColor(0xFF673AB7);
        playButton.setPadding(32, 16, 32, 16);
        playButton.setAllCaps(false);
        playButton.setOnClickListener(v -> playAudio());
        audioLayout.addView(playButton);

        audioCard.addView(audioLayout);
        mainLayout.addView(audioCard);

        // Question Card
        CardView questionCard = new CardView(this);
        LinearLayout.LayoutParams questionCardParams = new LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        );
        questionCardParams.setMargins(0, 0, 0, 20);
        questionCard.setLayoutParams(questionCardParams);
        questionCard.setCardElevation(4);
        questionCard.setRadius(12);
        questionCard.setCardBackgroundColor(0xFFFFFFFF);

        LinearLayout questionLayout = new LinearLayout(this);
        questionLayout.setOrientation(LinearLayout.VERTICAL);
        questionLayout.setPadding(20, 20, 20, 20);

        TextView questionLabel = new TextView(this);
        questionLabel.setText("❓ Câu hỏi:");
        questionLabel.setTextSize(16);
        questionLabel.setTextColor(0xFF212121);
        questionLabel.setTypeface(null, android.graphics.Typeface.BOLD);
        questionLabel.setPadding(0, 0, 0, 16);
        questionLayout.addView(questionLabel);

        optionsGroup = new RadioGroup(this);
        optionsGroup.setOrientation(RadioGroup.VERTICAL);
        questionLayout.addView(optionsGroup);

        questionCard.addView(questionLayout);
        mainLayout.addView(questionCard);

        // Control buttons
        LinearLayout buttonLayout = new LinearLayout(this);
        buttonLayout.setOrientation(LinearLayout.HORIZONTAL);
        buttonLayout.setPadding(0, 16, 0, 16);
        buttonLayout.setGravity(android.view.Gravity.CENTER);

        submitButton = createControlButton("✅ Trả lời", 0xFF4CAF50);
        submitButton.setOnClickListener(v -> checkAnswer());

        nextButton = createControlButton("➡️ Tiếp theo", 0xFF2196F3);
        nextButton.setOnClickListener(v -> nextExercise());
        nextButton.setEnabled(false);

        buttonLayout.addView(submitButton);

        View spacer = new View(this);
        LinearLayout.LayoutParams spacerParams = new LinearLayout.LayoutParams(32, 0);
        spacer.setLayoutParams(spacerParams);
        buttonLayout.addView(spacer);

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
            ListeningExercise exercise = exercises.get(currentExerciseIndex);

            questionText.setText((currentExerciseIndex + 1) + ". " + exercise.instruction);
            progressText.setText("Bài " + (currentExerciseIndex + 1) + "/" + exercises.size());
            scoreText.setText("🏆 " + score + "/" + exercises.size());

            // Reset audio display
            hasPlayedAudio = false;
            playButton.setText("🔊 Phát âm thanh");

            // Setup options
            optionsGroup.removeAllViews();
            TextView questionLabel = new TextView(this);
            questionLabel.setText(exercise.question);
            questionLabel.setTextSize(16);
            questionLabel.setTextColor(0xFF333333);
            questionLabel.setPadding(0, 0, 0, 16);
            optionsGroup.addView(questionLabel, 0);

            for (int i = 0; i < exercise.options.size(); i++) {
                RadioButton radioButton = new RadioButton(this);
                radioButton.setText((char)('A' + i) + ". " + exercise.options.get(i));
                radioButton.setTextSize(15);
                radioButton.setPadding(12, 12, 12, 12);
                radioButton.setId(i + 1); // +1 because questionLabel is at index 0
                optionsGroup.addView(radioButton);
            }

            submitButton.setEnabled(true);
            nextButton.setEnabled(false);
        } else {
            showFinalResult();
        }
    }

    private void playAudio() {
        if (!hasPlayedAudio) {
            ListeningExercise exercise = exercises.get(currentExerciseIndex);
            String textToRead = exercise.audioText;

            if (textToSpeech != null) {
                // Tăng âm lượng và cải thiện chất lượng âm thanh
                Bundle params = new Bundle();
                params.putFloat(TextToSpeech.Engine.KEY_PARAM_VOLUME, 1.0f); // Âm lượng tối đa
                params.putString(TextToSpeech.Engine.KEY_PARAM_STREAM,
                    String.valueOf(android.media.AudioManager.STREAM_MUSIC));

                // Cấu hình tốc độ và pitch để nghe rõ hơn
                textToSpeech.setSpeechRate(0.8f); // Chậm hơn một chút để nghe rõ
                textToSpeech.setPitch(1.0f); // Pitch bình thường

                // Phát âm thanh với âm lượng cao
                textToSpeech.speak(textToRead, TextToSpeech.QUEUE_FLUSH, params, "speaking_" + currentExerciseIndex);

                playButton.setText("🎵 Đang phát...");
                playButton.setEnabled(false);

                Toast.makeText(this, "🎵 Đang phát âm thanh với âm lượng cao...", Toast.LENGTH_LONG).show();

                // Kích hoạt lại nút sau 5 giây
                playButton.postDelayed(() -> {
                    playButton.setText("🔁 Phát lại");
                    playButton.setEnabled(true);
                    hasPlayedAudio = true;
                }, 5000);
            } else {
                Toast.makeText(this, "Lỗi: TextToSpeech chưa sẵn sàng", Toast.LENGTH_SHORT).show();
            }
        } else {
            // Phát lại âm thanh
            ListeningExercise exercise = exercises.get(currentExerciseIndex);
            String textToRead = exercise.audioText;

            Bundle params = new Bundle();
            params.putFloat(TextToSpeech.Engine.KEY_PARAM_VOLUME, 1.0f);
            params.putString(TextToSpeech.Engine.KEY_PARAM_STREAM,
                String.valueOf(android.media.AudioManager.STREAM_MUSIC));

            textToSpeech.speak(textToRead, TextToSpeech.QUEUE_FLUSH, params, "replay_" + currentExerciseIndex);
            Toast.makeText(this, "🔁 Phát lại âm thanh...", Toast.LENGTH_SHORT).show();
        }
    }

    private void checkAnswer() {
        int selectedId = optionsGroup.getCheckedRadioButtonId();
        if (selectedId == -1) {
            Toast.makeText(this, "Vui lòng chọn một đáp án!", Toast.LENGTH_SHORT).show();
            return;
        }

        ListeningExercise currentExercise = exercises.get(currentExerciseIndex);
        boolean isCorrect = (selectedId - 1) == currentExercise.correctAnswer;
        int userAnswer = selectedId - 1;

        // Lưu kết quả vào database
        try {
            long timeSpent = System.currentTimeMillis() - startTime;
            dbHelper.saveUserProgress(currentExercise.getId(), userAnswer, isCorrect, timeSpent);
        } catch (Exception e) {
            // Không hiển thị lỗi để không làm gián đoạn trải nghiệm người dùng
        }

        if (isCorrect) {
            score++;
            Toast.makeText(this, "🎉 Chính xác! Bạn nghe rất tốt!", Toast.LENGTH_SHORT).show();
        } else {
            String correctOption = (char)('A' + currentExercise.correctAnswer) + ". " +
                currentExercise.options.get(currentExercise.correctAnswer);
            Toast.makeText(this, "❌ Sai rồi! Đáp án đúng: " + correctOption, Toast.LENGTH_LONG).show();
        }

        // Show correct answer
        for (int i = 1; i < optionsGroup.getChildCount(); i++) {
            RadioButton rb = (RadioButton) optionsGroup.getChildAt(i);
            if (i - 1 == currentExercise.correctAnswer) {
                rb.setTextColor(0xFF4CAF50); // Green for correct
                rb.setTypeface(null, android.graphics.Typeface.BOLD);
            } else if (rb.getId() == selectedId && !isCorrect) {
                rb.setTextColor(0xFFD32F2F); // Red for wrong selection
            }
            rb.setEnabled(false);
        }

        // Always show the audio text after answering
        playButton.setText("📝 Văn bản: " + currentExercise.audioText);
        playButton.setEnabled(false);

        scoreText.setText("🏆 " + score + "/" + exercises.size());
        submitButton.setEnabled(false);
        nextButton.setEnabled(true);

        // Reset startTime cho câu hỏi tiếp theo
        startTime = System.currentTimeMillis();
    }

    private void nextExercise() {
        currentExerciseIndex++;
        playButton.setEnabled(true);
        displayCurrentExercise();
    }

    private void showFinalResult() {
        // Lưu thống kê học tập vào database
        try {
            long totalStudyTime = System.currentTimeMillis() - startTime;
            dbHelper.updateDailyStats(exercises.size(), score, (double) score / exercises.size() * 100, totalStudyTime);
        } catch (Exception e) {
            // Không hiển thị lỗi để không làm gián đoạn trải nghiệm
        }

        double percentage = (double) score / exercises.size() * 100;
        String grade;
        String emoji;

        if (percentage >= 90) {
            grade = "Xuất sắc - Khả năng nghe rất tốt!";
            emoji = "🏆";
        } else if (percentage >= 80) {
            grade = "Giỏi - Tiếp tục luyện tập!";
            emoji = "🥇";
        } else if (percentage >= 70) {
            grade = "Khá - Cần nghe nhiều hơn";
            emoji = "🥈";
        } else if (percentage >= 60) {
            grade = "Trung bình - Hãy luyện thêm";
            emoji = "🥉";
        } else {
            grade = "Cần cố gắng hơn nữa";
            emoji = "📚";
        }

        LinearLayout resultLayout = new LinearLayout(this);
        resultLayout.setOrientation(LinearLayout.VERTICAL);
        resultLayout.setPadding(32, 32, 32, 32);
        resultLayout.setGravity(android.view.Gravity.CENTER);
        resultLayout.setBackgroundColor(0xFFF5F5F5);

        TextView resultTitle = new TextView(this);
        resultTitle.setText(emoji + " KẾT QUẢ LUYỆN NGHE");
        resultTitle.setTextSize(20);
        resultTitle.setTextColor(0xFF673AB7);
        resultTitle.setGravity(android.view.Gravity.CENTER);
        resultTitle.setTypeface(null, android.graphics.Typeface.BOLD);
        resultTitle.setPadding(0, 0, 0, 24);
        resultLayout.addView(resultTitle);

        TextView finalScore = new TextView(this);
        finalScore.setText("Điểm số: " + score + "/" + exercises.size() + "\n" +
                          "Phần trăm: " + String.format("%.1f", percentage) + "%\n" +
                          "Đánh giá: " + grade + "\n" +
                          "📊 Kết quả đã được lưu vào lịch sử học tập!");
        finalScore.setTextSize(16);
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
            startTime = System.currentTimeMillis();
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
        button.setTextSize(14);
        button.setTextColor(0xFFFFFFFF);
        button.setBackgroundColor(backgroundColor);
        button.setPadding(20, 12, 20, 12);
        button.setAllCaps(false);

        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
            0, LinearLayout.LayoutParams.WRAP_CONTENT, 1.0f
        );
        button.setLayoutParams(params);

        return button;
    }

    @Override
    public void onInit(int status) {
        if (status == TextToSpeech.SUCCESS) {
            // Cấu hình ngôn ngữ
            int result = textToSpeech.setLanguage(Locale.US);
            if (result == TextToSpeech.LANG_MISSING_DATA || result == TextToSpeech.LANG_NOT_SUPPORTED) {
                Toast.makeText(this, "Ngôn ngữ không được hỗ trợ", Toast.LENGTH_SHORT).show();
            } else {
                // Cấu hình AudioManager để tăng âm lượng tối đa
                AudioManager audioManager = (AudioManager) getSystemService(AUDIO_SERVICE);
                if (audioManager != null) {
                    // Lấy âm lượng tối đa của stream music
                    int maxVolume = audioManager.getStreamMaxVolume(AudioManager.STREAM_MUSIC);
                    int currentVolume = audioManager.getStreamVolume(AudioManager.STREAM_MUSIC);

                    // Tự động tăng âm lượng thiết bị lên tối đa (nếu có thể)
                    try {
                        audioManager.setStreamVolume(AudioManager.STREAM_MUSIC, maxVolume, 0);
                        Toast.makeText(this, "✅ Đã tự động tăng âm lượng thiết bị lên tối đa!", Toast.LENGTH_SHORT).show();
                    } catch (Exception e) {
                        // Nếu không thể tự động tăng, hiển thị thông báo
                        if (currentVolume < maxVolume * 0.8) {
                            Toast.makeText(this,
                                "🔊 Hãy tăng âm lượng thiết bị lên tối đa để nghe rõ nhất!\n" +
                                "Âm lượng hiện tại: " + (currentVolume * 100 / maxVolume) + "%\n" +
                                "Âm lượng tối đa: 100%",
                                Toast.LENGTH_LONG).show();
                        }
                    }
                }

                // Cấu hình TextToSpeech cho âm thanh to và rõ nhất
                textToSpeech.setSpeechRate(0.7f); // Chậm hơn để nghe rõ và có cảm giác to hơn
                textToSpeech.setPitch(1.3f); // Pitch cao hơn để âm thanh rõ ràng và nổi bật hơn

                Toast.makeText(this, "🎵 Âm thanh đã được tối ưu hóa với âm lượng cao nhất!", Toast.LENGTH_SHORT).show();
            }
        } else {
            Toast.makeText(this, "❌ Khởi tạo TextToSpeech thất bại. Hãy thử khởi động lại ứng dụng.", Toast.LENGTH_LONG).show();
        }
    }

    // Thêm phương thức để lấy bài tập từ ComprehensiveDBHelper
    public List<ListeningExercise> getAllExercises() {
        List<ListeningExercise> exercises = new ArrayList<>();
        SQLiteDatabase db = null;
        Cursor cursor = null;

        try {
            db = dbHelper.getReadableDatabase();
            cursor = db.rawQuery("SELECT * FROM " + ComprehensiveDBHelper.TABLE_LISTENING +
                                " ORDER BY " + ComprehensiveDBHelper.COLUMN_ID, null);

            while (cursor.moveToNext()) {
                long id = cursor.getLong(cursor.getColumnIndexOrThrow(ComprehensiveDBHelper.COLUMN_ID));
                String instruction = cursor.getString(cursor.getColumnIndexOrThrow(ComprehensiveDBHelper.COLUMN_INSTRUCTION));
                String audioText = cursor.getString(cursor.getColumnIndexOrThrow(ComprehensiveDBHelper.COLUMN_AUDIO_TEXT));
                String question = cursor.getString(cursor.getColumnIndexOrThrow(ComprehensiveDBHelper.COLUMN_QUESTION));
                String optionA = cursor.getString(cursor.getColumnIndexOrThrow(ComprehensiveDBHelper.COLUMN_OPTION_A));
                String optionB = cursor.getString(cursor.getColumnIndexOrThrow(ComprehensiveDBHelper.COLUMN_OPTION_B));
                String optionC = cursor.getString(cursor.getColumnIndexOrThrow(ComprehensiveDBHelper.COLUMN_OPTION_C));
                String optionD = cursor.getString(cursor.getColumnIndexOrThrow(ComprehensiveDBHelper.COLUMN_OPTION_D));
                int correctAnswer = cursor.getInt(cursor.getColumnIndexOrThrow(ComprehensiveDBHelper.COLUMN_CORRECT_ANSWER));

                ListeningExercise exercise = new ListeningExercise(id, instruction, audioText, question,
                    Arrays.asList(optionA, optionB, optionC, optionD), correctAnswer);
                exercises.add(exercise);
            }
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            if (cursor != null) cursor.close();
        }

        return exercises;
    }

    // Thêm phương thức để lưu tiến độ người dùng
    public void saveUserProgress(long exerciseId, int userAnswer, boolean isCorrect, long timeSpent) {
        try {
            SQLiteDatabase db = dbHelper.getWritableDatabase();
            android.content.ContentValues values = new android.content.ContentValues();
            values.put(ComprehensiveDBHelper.COLUMN_EXERCISE_ID, exerciseId);
            values.put("exercise_type", "LISTENING");
            values.put(ComprehensiveDBHelper.COLUMN_USER_ANSWER, String.valueOf(userAnswer));
            values.put(ComprehensiveDBHelper.COLUMN_IS_CORRECT, isCorrect ? 1 : 0);
            values.put(ComprehensiveDBHelper.COLUMN_TIME_SPENT, timeSpent);

            db.insert(ComprehensiveDBHelper.TABLE_USER_PROGRESS, null, values);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // Thêm phương thức để cập nhật thống kê hàng ngày
    public void updateDailyStats(int totalExercises, int correctAnswers, double score, long studyTime) {
        // Implementation for updating daily stats
        // This is a placeholder for now
    }

    // Inner class ListeningExercise để tương thích
    public static class ListeningExercise {
        private long id;
        public String instruction;
        public String audioText;
        public String question;
        public List<String> options;
        public int correctAnswer;

        public ListeningExercise(long id, String instruction, String audioText, String question,
                               List<String> options, int correctAnswer) {
            this.id = id;
            this.instruction = instruction;
            this.audioText = audioText;
            this.question = question;
            this.options = options;
            this.correctAnswer = correctAnswer;
        }

        public ListeningExercise(String instruction, String audioText, String question,
                               List<String> options, int correctAnswer) {
            this.id = 0; // Default ID for fallback data
            this.instruction = instruction;
            this.audioText = audioText;
            this.question = question;
            this.options = options;
            this.correctAnswer = correctAnswer;
        }

        // Getters
        public long getId() { return id; }
        public String getInstruction() { return instruction; }
        public String getAudioText() { return audioText; }
        public String getQuestion() { return question; }
        public List<String> getOptions() { return options; }
        public int getCorrectAnswer() { return correctAnswer; }

        // Setters
        public void setId(long id) { this.id = id; }
        public void setInstruction(String instruction) { this.instruction = instruction; }
        public void setAudioText(String audioText) { this.audioText = audioText; }
        public void setQuestion(String question) { this.question = question; }
        public void setOptions(List<String> options) { this.options = options; }
        public void setCorrectAnswer(int correctAnswer) { this.correctAnswer = correctAnswer; }
    }

    @Override
    protected void onDestroy() {
        // Giải phóng tài nguyên TextToSpeech
        if (textToSpeech != null) {
            textToSpeech.stop();
            textToSpeech.shutdown();
        }
        // Đóng database khi activity bị hủy
        if (dbHelper != null) {
            dbHelper.close();
        }
        super.onDestroy();
    }
}
