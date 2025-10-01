package com.example.apphoctienganh.tracnghiem;

import android.content.Intent;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.apphoctienganh.R;
import com.example.apphoctienganh.taikhoan.DatabaseAccess;
import com.example.apphoctienganh.database.Database;
import com.google.android.material.button.MaterialButton;

import java.util.ArrayList;

public class QuizActivity extends AppCompatActivity {
    final String DATABASE_NAME = "HocNgonNgu.db";
    SQLiteDatabase database;
    DatabaseAccess DB;

    TextView txtscore, txtquestcount, txtquestion, txttime;
    MaterialButton btnop1, btnop2, btnop3, btnop4;
    Button btnconfirm, btnquit;
    private ArrayList<CauTracNghiem> cauTracNghiems;
    int questioncurrent = 0;
    int questiontrue = 0;
    int answer = 0;
    int score = 0;
    int idbo;
    String user; // Thay đổi từ User thành String
    CountDownTimer countDownTimer;

    // Track selected answer
    private int selectedAnswer = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_quiz);
        DB = DatabaseAccess.getInstance(getApplicationContext());

        Anhxa();
        LayUser();
        setupClickListeners();

        Intent intent = getIntent();
        idbo = intent.getIntExtra("Bo", 0);

        loadQuestions();
        if (cauTracNghiems.size() > 0) {
            showNextQuestion(questioncurrent);
        }
    }

    private void Anhxa() {
        txtscore = findViewById(R.id.txtscore);
        txtquestcount = findViewById(R.id.txtquestcount);
        txtquestion = findViewById(R.id.txtquestion);
        txttime = findViewById(R.id.txttime);
        btnop1 = findViewById(R.id.btnop1);
        btnop2 = findViewById(R.id.btnop2);
        btnop3 = findViewById(R.id.btnop3);
        btnop4 = findViewById(R.id.btnop4);
        btnconfirm = findViewById(R.id.btnconfirm);
        btnquit = findViewById(R.id.btnquit);

        cauTracNghiems = new ArrayList<>();
    }

    private void setupClickListeners() {
        btnop1.setOnClickListener(v -> selectAnswer(1));
        btnop2.setOnClickListener(v -> selectAnswer(2));
        btnop3.setOnClickListener(v -> selectAnswer(3));
        btnop4.setOnClickListener(v -> selectAnswer(4));

        btnconfirm.setOnClickListener(v -> confirmAnswer());

        btnquit.setOnClickListener(v -> {
            if (countDownTimer != null) {
                countDownTimer.cancel();
            }
            finish();
        });
    }

    private void selectAnswer(int answerSelected) {
        selectedAnswer = answerSelected;

        // Reset all button colors
        btnop1.setBackgroundColor(getResources().getColor(android.R.color.white));
        btnop2.setBackgroundColor(getResources().getColor(android.R.color.white));
        btnop3.setBackgroundColor(getResources().getColor(android.R.color.white));
        btnop4.setBackgroundColor(getResources().getColor(android.R.color.white));

        // Highlight selected button
        switch (answerSelected) {
            case 1:
                btnop1.setBackgroundColor(getResources().getColor(R.color.colorAccent));
                break;
            case 2:
                btnop2.setBackgroundColor(getResources().getColor(R.color.colorAccent));
                break;
            case 3:
                btnop3.setBackgroundColor(getResources().getColor(R.color.colorAccent));
                break;
            case 4:
                btnop4.setBackgroundColor(getResources().getColor(R.color.colorAccent));
                break;
        }
    }

    private void confirmAnswer() {
        if (selectedAnswer == 0) {
            Toast.makeText(this, "Vui lòng chọn một đáp án", Toast.LENGTH_SHORT).show();
            return;
        }

        CauTracNghiem currentQuestion = cauTracNghiems.get(questioncurrent);
        if (selectedAnswer == currentQuestion.getDapAnDung()) {
            questiontrue++;
            score += 10;
            Toast.makeText(this, "Đúng rồi!", Toast.LENGTH_SHORT).show();
        } else {
            Toast.makeText(this, "Sai rồi! Đáp án đúng là: " + getAnswerText(currentQuestion.getDapAnDung()), Toast.LENGTH_LONG).show();
        }

        questioncurrent++;
        if (questioncurrent < cauTracNghiems.size()) {
            showNextQuestion(questioncurrent);
        } else {
            finishQuiz();
        }
    }

    private String getAnswerText(int answerNumber) {
        CauTracNghiem question = cauTracNghiems.get(questioncurrent);
        switch (answerNumber) {
            case 1: return question.getDapAn1();
            case 2: return question.getDapAn2();
            case 3: return question.getDapAn3();
            case 4: return question.getDapAn4();
            default: return "";
        }
    }

    private void showNextQuestion(int index) {
        if (index >= cauTracNghiems.size()) return;

        selectedAnswer = 0;
        CauTracNghiem question = cauTracNghiems.get(index);

        txtquestion.setText(question.getCauHoi());
        btnop1.setText(question.getDapAn1());
        btnop2.setText(question.getDapAn2());
        btnop3.setText(question.getDapAn3());
        btnop4.setText(question.getDapAn4());

        // Reset button colors
        btnop1.setBackgroundColor(getResources().getColor(android.R.color.white));
        btnop2.setBackgroundColor(getResources().getColor(android.R.color.white));
        btnop3.setBackgroundColor(getResources().getColor(android.R.color.white));
        btnop4.setBackgroundColor(getResources().getColor(android.R.color.white));

        // Update UI
        txtscore.setText(getString(R.string.score_format, score));
        txtquestcount.setText(getString(R.string.question_format, index + 1, cauTracNghiems.size()));

        startTimer();
    }

    private void startTimer() {
        if (countDownTimer != null) {
            countDownTimer.cancel();
        }

        countDownTimer = new CountDownTimer(30000, 1000) {
            @Override
            public void onTick(long millisUntilFinished) {
                txttime.setText(String.valueOf(millisUntilFinished / 1000));
            }

            @Override
            public void onFinish() {
                Toast.makeText(QuizActivity.this, "Hết giờ!", Toast.LENGTH_SHORT).show();
                questioncurrent++;
                if (questioncurrent < cauTracNghiems.size()) {
                    showNextQuestion(questioncurrent);
                } else {
                    finishQuiz();
                }
            }
        }.start();
    }

    private void loadQuestions() {
        try {
            database = Database.initDatabase(this, DATABASE_NAME);
            Cursor cursor = database.rawQuery("SELECT * FROM CauHoi WHERE IdBo = ?", new String[]{String.valueOf(idbo)});

            cauTracNghiems.clear();
            while (cursor.moveToNext()) {
                int id = cursor.getInt(0);
                int idBo = cursor.getInt(1);
                String cauHoi = cursor.getString(2);
                String dapAn1 = cursor.getString(3);
                String dapAn2 = cursor.getString(4);
                String dapAn3 = cursor.getString(5);
                String dapAn4 = cursor.getString(6);
                int dapAnDung = cursor.getInt(7);

                cauTracNghiems.add(new CauTracNghiem(id, idBo, cauHoi, dapAn1, dapAn2, dapAn3, dapAn4, dapAnDung));
            }
            cursor.close();

        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(this, "Lỗi khi tải câu hỏi", Toast.LENGTH_SHORT).show();
        }
    }

    private void LayUser() {
        try {
            if (DB != null) {
                DB.open();
                user = DB.getCurrentUser();
                DB.close();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void finishQuiz() {
        if (countDownTimer != null) {
            countDownTimer.cancel();
        }

        Intent intent = new Intent(QuizActivity.this, FinishQuizActivity.class);
        intent.putExtra("score", score);
        intent.putExtra("questiontrue", questiontrue);
        intent.putExtra("totalquestions", cauTracNghiems.size());
        startActivity(intent);
        finish();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (countDownTimer != null) {
            countDownTimer.cancel();
        }
        if (database != null && database.isOpen()) {
            database.close();
        }
    }
}
