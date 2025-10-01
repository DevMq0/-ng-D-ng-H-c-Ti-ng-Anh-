package com.example.apphoctienganh.dienkhuyet;

import android.content.Intent;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.speech.tts.TextToSpeech;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.apphoctienganh.MainActivity;
import com.example.apphoctienganh.R;
import com.example.apphoctienganh.taikhoan.DatabaseAccess;
import com.example.apphoctienganh.database.Database;

import java.util.ArrayList;
import java.util.Locale;

public class FillBlanksActivity extends AppCompatActivity implements TextToSpeech.OnInitListener {

    final String DATABASE_NAME = "HocNgonNgu.db";
    SQLiteDatabase database;
    DatabaseAccess DB;

    TextView txtscoreDK, txtquestcountDK, txtquestionDK, txttimeDK, txtGoiy;
    EditText edtAnswerDK;
    Button btnconfirm, btnQuit;
    ImageView imgSound, imgBack;

    private ArrayList<CauDienKhuyet> cauDienKhuyets;
    int questioncurrent = 0;
    int questiontrue = 0;
    String answer;
    int score = 0;
    int idbo;
    CountDownTimer countDownTimer;
    TextToSpeech textToSpeech;

    String user; // Thay đổi từ User thành String

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_fill_blanks);

        DB = DatabaseAccess.getInstance(getApplicationContext());
        textToSpeech = new TextToSpeech(this, this);

        initViews();
        setupClickListeners();
        LayUser();

        Intent intent = getIntent();
        idbo = intent.getIntExtra("BoDK", 0);

        loadQuestions();
        if (cauDienKhuyets.size() > 0) {
            shownextquestion(questioncurrent);
        }
    }

    private void initViews() {
        txtscoreDK = findViewById(R.id.txtscoreDK);
        txtquestcountDK = findViewById(R.id.txtquestcountDK);
        txtquestionDK = findViewById(R.id.txtquestionDK);
        txttimeDK = findViewById(R.id.txttimeDK);
        txtGoiy = findViewById(R.id.txtGoiy);
        edtAnswerDK = findViewById(R.id.edtAnswerDK);
        btnconfirm = findViewById(R.id.btnconfirm);
        btnQuit = findViewById(R.id.btnQuit);
        imgSound = findViewById(R.id.imgSound);
        imgBack = findViewById(R.id.imgBack);

        cauDienKhuyets = new ArrayList<>();
    }

    private void setupClickListeners() {
        btnconfirm.setOnClickListener(v -> checkAnswer());

        btnQuit.setOnClickListener(v -> {
            if (countDownTimer != null) {
                countDownTimer.cancel();
            }
            Intent intent = new Intent(FillBlanksActivity.this, MainActivity.class);
            startActivity(intent);
            finish();
        });

        imgBack.setOnClickListener(v -> {
            if (countDownTimer != null) {
                countDownTimer.cancel();
            }
            finish();
        });

        imgSound.setOnClickListener(v -> {
            if (questioncurrent < cauDienKhuyets.size()) {
                CauDienKhuyet currentQuestion = cauDienKhuyets.get(questioncurrent);
                speakText(currentQuestion.getCauHoi());
            }
        });

        txtGoiy.setOnClickListener(v -> showHint());
    }

    private void loadQuestions() {
        try {
            database = Database.initDatabase(this, DATABASE_NAME);
            Cursor cursor = database.rawQuery("SELECT * FROM CauDienKhuyet WHERE IdBo = ?", new String[]{String.valueOf(idbo)});

            cauDienKhuyets.clear();
            while (cursor.moveToNext()) {
                int idCauIndex = cursor.getColumnIndex("IDCau");
                int idBoIndex = cursor.getColumnIndex("IDBo");
                int cauHoiIndex = cursor.getColumnIndex("CauHoi");
                int dapAnIndex = cursor.getColumnIndex("DapAn");
                int giaiThichIndex = cursor.getColumnIndex("GiaiThich");
                int dichNghiaIndex = cursor.getColumnIndex("DichNghia");

                if (idCauIndex >= 0 && cauHoiIndex >= 0 && dapAnIndex >= 0) {
                    int id = cursor.getInt(idCauIndex);
                    int idBo = cursor.getInt(idBoIndex);
                    String cauHoi = cursor.getString(cauHoiIndex);
                    String dapAn = cursor.getString(dapAnIndex);
                    String giaiThich = giaiThichIndex >= 0 ? cursor.getString(giaiThichIndex) : "";
                    String dichNghia = dichNghiaIndex >= 0 ? cursor.getString(dichNghiaIndex) : "";

                    cauDienKhuyets.add(new CauDienKhuyet(id, idBo, cauHoi, dapAn, giaiThich, dichNghia));
                }
            }
            cursor.close();

        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(this, "Lỗi khi tải câu hỏi", Toast.LENGTH_SHORT).show();
        }
    }

    private void shownextquestion(int index) {
        if (index >= cauDienKhuyets.size()) return;

        CauDienKhuyet question = cauDienKhuyets.get(index);
        answer = question.getDapAn();

        txtquestionDK.setText(question.getCauHoi());
        txtquestcountDK.setText(getString(R.string.question_count_format, index + 1, cauDienKhuyets.size()));
        txtscoreDK.setText(getString(R.string.score_format, score));

        edtAnswerDK.setText("");
        edtAnswerDK.requestFocus();

        startTimer();
    }

    private void startTimer() {
        if (countDownTimer != null) {
            countDownTimer.cancel();
        }

        countDownTimer = new CountDownTimer(30000, 1000) {
            @Override
            public void onTick(long millisUntilFinished) {
                txttimeDK.setText(String.valueOf(millisUntilFinished / 1000));
            }

            @Override
            public void onFinish() {
                Toast.makeText(FillBlanksActivity.this, "Hết giờ!", Toast.LENGTH_SHORT).show();
                moveToNextQuestion();
            }
        }.start();
    }

    private void checkAnswer() {
        String userAnswer = edtAnswerDK.getText().toString().trim();

        if (userAnswer.isEmpty()) {
            Toast.makeText(this, "Vui lòng nhập đáp án", Toast.LENGTH_SHORT).show();
            return;
        }

        if (countDownTimer != null) {
            countDownTimer.cancel();
        }

        if (userAnswer.equalsIgnoreCase(answer)) {
            questiontrue++;
            score += 10;
            Toast.makeText(this, getString(R.string.correct_answer), Toast.LENGTH_SHORT).show();
        } else {
            Toast.makeText(this, getString(R.string.wrong_answer) + " Đáp án: " + answer, Toast.LENGTH_LONG).show();
        }

        moveToNextQuestion();
    }

    private void moveToNextQuestion() {
        questioncurrent++;
        if (questioncurrent < cauDienKhuyets.size()) {
            shownextquestion(questioncurrent);
        } else {
            finishQuiz();
        }
    }

    private void showHint() {
        if (questioncurrent < cauDienKhuyets.size()) {
            CauDienKhuyet currentQuestion = cauDienKhuyets.get(questioncurrent);
            String hint = currentQuestion.getGiaiThich();
            if (hint != null && !hint.isEmpty()) {
                Toast.makeText(this, "Gợi ý: " + hint, Toast.LENGTH_LONG).show();
            } else {
                Toast.makeText(this, "Không có gợi ý cho câu này", Toast.LENGTH_SHORT).show();
            }
        }
    }

    private void speakText(String text) {
        if (textToSpeech != null) {
            textToSpeech.speak(text, TextToSpeech.QUEUE_FLUSH, null, null);
        }
    }

    @Override
    public void onInit(int status) {
        if (status == TextToSpeech.SUCCESS) {
            int result = textToSpeech.setLanguage(Locale.ENGLISH);
            if (result == TextToSpeech.LANG_MISSING_DATA || result == TextToSpeech.LANG_NOT_SUPPORTED) {
                Toast.makeText(this, "Ngôn ngữ không được hỗ trợ", Toast.LENGTH_SHORT).show();
            }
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
        Intent intent = new Intent(FillBlanksActivity.this, FinishDKActivity.class);
        intent.putExtra("score", score);
        intent.putExtra("questiontrue", questiontrue);
        intent.putExtra("qcount", cauDienKhuyets.size());
        startActivity(intent);
        finish();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (countDownTimer != null) {
            countDownTimer.cancel();
        }
        if (textToSpeech != null) {
            textToSpeech.stop();
            textToSpeech.shutdown();
        }
        if (database != null && database.isOpen()) {
            database.close();
        }
    }
}
