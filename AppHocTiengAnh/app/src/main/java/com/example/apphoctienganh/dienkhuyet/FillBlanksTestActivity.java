package com.example.apphoctienganh.dienkhuyet;

import android.content.Intent;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.example.apphoctienganh.MainActivity;
import com.example.apphoctienganh.R;
import com.example.apphoctienganh.database.Database;

import java.util.ArrayList;
import java.util.List;

public class FillBlanksTestActivity extends AppCompatActivity {

    private static final String TAG = "FillBlanksTestActivity";

    private List<CauDienKhuyet> questions;
    private int currentQuestionIndex = 0;
    private int score = 0;
    private int totalQuestions = 0;

    private TextView tvTitle, tvProgress, tvScore, tvQuestion, tvTranslation, tvExplanation;
    private EditText etAnswer;
    private Button btnCheck, btnNext, btnHint, btnHome;

    private SQLiteDatabase database;
    private final String DATABASE_NAME = "HocNgonNgu.db";
    private int idbocauhoi;
    private String tenbo;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_fill_blanks_test);

        try {
            // Nhận dữ liệu từ Intent
            Intent intent = getIntent();
            idbocauhoi = intent.getIntExtra("idbocauhoi", -1);
            tenbo = intent.getStringExtra("tenbo");

            if (idbocauhoi == -1 || tenbo == null) {
                Toast.makeText(this, "Lỗi: Không nhận được thông tin bộ câu hỏi", Toast.LENGTH_SHORT).show();
                finish();
                return;
            }

            // Set title
            setTitle("Điền khuyết - " + tenbo);

            initViews();
            setupClickListeners();
            loadQuestions();

            if (!questions.isEmpty()) {
                showCurrentQuestion();
            } else {
                Toast.makeText(this, "Không có câu hỏi để làm bài", Toast.LENGTH_SHORT).show();
                finish();
            }

        } catch (Exception e) {
            Log.e(TAG, "Error in onCreate: ", e);
            Toast.makeText(this, "Lỗi khởi tạo: " + e.getMessage(), Toast.LENGTH_SHORT).show();
            finish();
        }
    }

    private void initViews() {
        try {
            tvTitle = findViewById(R.id.tvTitleFillBlanks);
            tvProgress = findViewById(R.id.tvProgressFillBlanks);
            tvScore = findViewById(R.id.tvScoreFillBlanks);
            tvQuestion = findViewById(R.id.tvQuestionFillBlanks);
            tvTranslation = findViewById(R.id.tvTranslationFillBlanks);
            tvExplanation = findViewById(R.id.tvExplanationFillBlanks);
            etAnswer = findViewById(R.id.etAnswerFillBlanks);
            btnCheck = findViewById(R.id.btnCheckFillBlanks);
            btnNext = findViewById(R.id.btnNextFillBlanks);
            btnHint = findViewById(R.id.btnHintFillBlanks);
            btnHome = findViewById(R.id.btnHomeFillBlanks);

            questions = new ArrayList<>();

            if (tvTitle != null && tenbo != null) {
                tvTitle.setText(tenbo);
            }

        } catch (Exception e) {
            Log.e(TAG, "Error in initViews: ", e);
            Toast.makeText(this, "Lỗi khởi tạo giao diện: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    private void setupClickListeners() {
        if (btnCheck != null) {
            btnCheck.setOnClickListener(v -> checkAnswer());
        }

        if (btnNext != null) {
            btnNext.setOnClickListener(v -> nextQuestion());
            btnNext.setEnabled(false);
        }

        if (btnHint != null) {
            btnHint.setOnClickListener(v -> showHint());
        }

        if (btnHome != null) {
            btnHome.setOnClickListener(v -> {
                Intent intent = new Intent(this, MainActivity.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
                startActivity(intent);
                finish();
            });
        }
    }

    private void loadQuestions() {
        try {
            database = Database.initDatabase(this, DATABASE_NAME);

            if (database == null) {
                Toast.makeText(this, "Không thể kết nối database", Toast.LENGTH_SHORT).show();
                loadDefaultQuestions();
                return;
            }

            // Kiểm tra bảng CauDienKhuyet có tồn tại không
            Cursor tableCheck = database.rawQuery(
                "SELECT name FROM sqlite_master WHERE type='table' AND name='CauDienKhuyet'", null);

            if (!tableCheck.moveToFirst()) {
                tableCheck.close();
                Toast.makeText(this, "Tạo dữ liệu câu hỏi mặc định", Toast.LENGTH_SHORT).show();
                loadDefaultQuestions();
                return;
            }
            tableCheck.close();

            // Truy vấn câu hỏi theo idbocauhoi
            String query = "SELECT * FROM CauDienKhuyet WHERE IDBo = ?";
            Cursor cursor = database.rawQuery(query, new String[]{String.valueOf(idbocauhoi)});

            questions.clear();

            if (cursor.moveToFirst()) {
                do {
                    try {
                        int idCauIndex = cursor.getColumnIndex("IDCau");
                        int idBoIndex = cursor.getColumnIndex("IDBo");
                        int cauHoiIndex = cursor.getColumnIndex("CauHoi");
                        int dapAnIndex = cursor.getColumnIndex("DapAn");
                        int giaiThichIndex = cursor.getColumnIndex("GiaiThich");
                        int dichNghiaIndex = cursor.getColumnIndex("DichNghia");

                        if (idCauIndex >= 0 && cauHoiIndex >= 0 && dapAnIndex >= 0) {
                            int idCau = cursor.getInt(idCauIndex);
                            int idBo = cursor.getInt(idBoIndex);
                            String cauHoi = cursor.getString(cauHoiIndex);
                            String dapAn = cursor.getString(dapAnIndex);
                            String giaiThich = giaiThichIndex >= 0 ? cursor.getString(giaiThichIndex) : "";
                            String dichNghia = dichNghiaIndex >= 0 ? cursor.getString(dichNghiaIndex) : "";

                            if (cauHoi != null && !cauHoi.trim().isEmpty() &&
                                dapAn != null && !dapAn.trim().isEmpty()) {
                                CauDienKhuyet question = new CauDienKhuyet(idCau, idBo, cauHoi, dapAn, giaiThich, dichNghia);
                                questions.add(question);
                            }
                        }
                    } catch (Exception e) {
                        Log.e(TAG, "Error processing question row: ", e);
                        continue;
                    }
                } while (cursor.moveToNext());
            }
            cursor.close();

            totalQuestions = questions.size();

            if (questions.isEmpty()) {
                Toast.makeText(this, "Bộ câu hỏi này chưa có dữ liệu", Toast.LENGTH_SHORT).show();
                loadDefaultQuestions();
            } else {
                Toast.makeText(this, "Đã tải " + questions.size() + " câu hỏi", Toast.LENGTH_SHORT).show();
            }

        } catch (Exception e) {
            Log.e(TAG, "Error loading questions: ", e);
            Toast.makeText(this, "Lỗi tải câu hỏi: " + e.getMessage(), Toast.LENGTH_LONG).show();
            loadDefaultQuestions();
        }
    }

    private void loadDefaultQuestions() {
        questions.clear();

        // Thêm câu hỏi mặc định dựa theo idbocauhoi
        switch (idbocauhoi) {
            case 1: // Ngữ pháp
                questions.add(new CauDienKhuyet(1, 1, "I ___ a student.", "am", "Sử dụng 'am' với chủ ngữ 'I'", "Tôi là một học sinh."));
                questions.add(new CauDienKhuyet(2, 1, "She ___ very beautiful.", "is", "Sử dụng 'is' với chủ ngữ số ít", "Cô ấy rất đẹp."));
                questions.add(new CauDienKhuyet(3, 1, "They ___ my friends.", "are", "Sử dụng 'are' với chủ ngữ số nhiều", "Họ là bạn của tôi."));
                break;
            case 2: // Thì động từ
                questions.add(new CauDienKhuyet(4, 2, "I ___ to school every day.", "go", "Thì hiện tại đơn với chủ ngữ 'I'", "Tôi đi học mỗi ngày."));
                questions.add(new CauDienKhuyet(5, 2, "She ___ English yesterday.", "studied", "Thì quá khứ đơn", "Cô ấy đã học tiếng Anh hôm qua."));
                questions.add(new CauDienKhuyet(6, 2, "They ___ playing football now.", "are", "Thì hiện tại tiếp diễn", "Họ đang chơi bóng đá."));
                break;
            default:
                questions.add(new CauDienKhuyet(1, idbocauhoi, "I ___ happy.", "am", "Sử dụng 'am' với chủ ngữ 'I'", "Tôi vui vẻ."));
                questions.add(new CauDienKhuyet(2, idbocauhoi, "This ___ a book.", "is", "Sử dụng 'is' với chủ ngữ 'this'", "Đây là một cuốn sách."));
                questions.add(new CauDienKhuyet(3, idbocauhoi, "We ___ students.", "are", "Sử dụng 'are' với chủ ngữ 'we'", "Chúng tôi là học sinh."));
                break;
        }

        totalQuestions = questions.size();
    }

    private void showCurrentQuestion() {
        if (currentQuestionIndex < questions.size()) {
            CauDienKhuyet currentQuestion = questions.get(currentQuestionIndex);

            if (tvQuestion != null) {
                tvQuestion.setText((currentQuestionIndex + 1) + ". " + currentQuestion.getCauHoi());
            }

            if (tvProgress != null) {
                tvProgress.setText("Câu " + (currentQuestionIndex + 1) + "/" + totalQuestions);
            }

            if (tvScore != null) {
                tvScore.setText("Điểm: " + score + "/" + totalQuestions);
            }

            if (tvTranslation != null && currentQuestion.getDichNghia() != null) {
                tvTranslation.setText("Nghĩa: " + currentQuestion.getDichNghia());
                tvTranslation.setVisibility(View.VISIBLE);
            }

            if (tvExplanation != null) {
                tvExplanation.setText("");
                tvExplanation.setVisibility(View.GONE);
            }

            if (etAnswer != null) {
                etAnswer.setText("");
                etAnswer.setEnabled(true);
            }

            if (btnCheck != null) {
                btnCheck.setEnabled(true);
            }

            if (btnNext != null) {
                btnNext.setEnabled(false);
            }

        } else {
            showFinalResult();
        }
    }

    private void checkAnswer() {
        if (etAnswer == null || currentQuestionIndex >= questions.size()) return;

        String userAnswer = etAnswer.getText().toString().trim();
        CauDienKhuyet currentQuestion = questions.get(currentQuestionIndex);
        String correctAnswer = currentQuestion.getDapAn().trim();

        boolean isCorrect = userAnswer.equalsIgnoreCase(correctAnswer);

        if (isCorrect) {
            score++;
            Toast.makeText(this, "✅ Chính xác!", Toast.LENGTH_SHORT).show();
        } else {
            Toast.makeText(this, "❌ Sai rồi! Đáp án đúng là: " + correctAnswer, Toast.LENGTH_SHORT).show();
        }

        // Hiển thị giải thích
        if (tvExplanation != null && currentQuestion.getGiaiThich() != null && !currentQuestion.getGiaiThich().isEmpty()) {
            tvExplanation.setText("Giải thích: " + currentQuestion.getGiaiThich());
            tvExplanation.setVisibility(View.VISIBLE);
        }

        // Cập nhật điểm số
        if (tvScore != null) {
            tvScore.setText("Điểm: " + score + "/" + totalQuestions);
        }

        if (etAnswer != null) {
            etAnswer.setEnabled(false);
        }

        if (btnCheck != null) {
            btnCheck.setEnabled(false);
        }

        if (btnNext != null) {
            btnNext.setEnabled(true);
        }
    }

    private void nextQuestion() {
        currentQuestionIndex++;
        showCurrentQuestion();
    }

    private void showHint() {
        if (currentQuestionIndex < questions.size()) {
            CauDienKhuyet currentQuestion = questions.get(currentQuestionIndex);
            String hint = "Gợi ý: " + (currentQuestion.getGiaiThich() != null ? currentQuestion.getGiaiThich() : "Hãy suy nghĩ kỹ!");
            Toast.makeText(this, hint, Toast.LENGTH_LONG).show();
        }
    }

    private void showFinalResult() {
        double percentage = (double) score / totalQuestions * 100;
        String resultMessage;

        if (percentage >= 80) {
            resultMessage = "🎉 Xuất sắc! ";
        } else if (percentage >= 60) {
            resultMessage = "👍 Tốt! ";
        } else if (percentage >= 40) {
            resultMessage = "😊 Khá! ";
        } else {
            resultMessage = "💪 Cố gắng lên! ";
        }

        resultMessage += "Bạn đã trả lời đúng " + score + "/" + totalQuestions + " câu (" + String.format("%.1f", percentage) + "%)";

        Toast.makeText(this, resultMessage, Toast.LENGTH_LONG).show();

        // Chuyển về màn hình kết quả hoặc trang chủ
        Intent intent = new Intent(this, MainActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
        startActivity(intent);
        finish();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (database != null && database.isOpen()) {
            database.close();
        }
    }
}
