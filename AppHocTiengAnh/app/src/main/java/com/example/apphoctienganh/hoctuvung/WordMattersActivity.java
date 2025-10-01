package com.example.apphoctienganh.hoctuvung;

import android.content.Intent;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.speech.tts.TextToSpeech;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.apphoctienganh.MainActivity;
import com.example.apphoctienganh.R;
import com.example.apphoctienganh.taikhoan.DatabaseAccess;
import com.example.apphoctienganh.tuvung.TuVung;
import com.example.apphoctienganh.database.Database;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Locale;

public class WordMattersActivity extends AppCompatActivity implements TextToSpeech.OnInitListener {
    final String DATABASE_NAME = "HocNgonNgu.db";
    SQLiteDatabase database;
    DatabaseAccess DB;

    private ArrayList<TuVung> DStuvung = new ArrayList<>();
    private int tu = 0;
    private int score = 0;
    private String currentWord = "";
    private String currentMeaning = "";

    private TextView textQuestion, textScreen;
    private TextView tvWordCount, tvScore;
    private ImageButton btnListen;
    private ImageView imgBack, imgHint;
    private EditText edtAnswer;
    private Button btnConfirm, btnNext, btnQuit;
    private LinearLayout layoutLetters;

    private TextToSpeech textToSpeech;
    private String user;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_word_matters);

        DB = DatabaseAccess.getInstance(getApplicationContext());
        textToSpeech = new TextToSpeech(this, this);

        initViews();
        setupClickListeners();
        LayUser();
        loadVocabulary();

        if (DStuvung.size() > 0) {
            showNextWord();
        }
    }

    private void initViews() {
        textQuestion = findViewById(R.id.textQuestion);
        textScreen = findViewById(R.id.textScreen);
        tvWordCount = findViewById(R.id.tvWordCount);
        tvScore = findViewById(R.id.tvScore);
        btnListen = findViewById(R.id.btnListen);
        imgBack = findViewById(R.id.imgBack);
        imgHint = findViewById(R.id.imgHint);
        edtAnswer = findViewById(R.id.edtAnswer);
        btnConfirm = findViewById(R.id.btnConfirm);
        btnNext = findViewById(R.id.btnNext);
        btnQuit = findViewById(R.id.btnQuit);
        layoutLetters = findViewById(R.id.layoutLetters);
    }

    private void setupClickListeners() {
        imgBack.setOnClickListener(v -> {
            Intent intent = new Intent(WordMattersActivity.this, MainActivity.class);
            startActivity(intent);
            finish();
        });

        btnListen.setOnClickListener(v -> speakWord(currentWord));

        imgHint.setOnClickListener(v -> {
            if (!currentMeaning.isEmpty()) {
                Toast.makeText(this, "Gợi ý: " + currentMeaning, Toast.LENGTH_LONG).show();
            }
        });

        btnConfirm.setOnClickListener(v -> checkAnswer());

        btnNext.setOnClickListener(v -> {
            tu++;
            if (tu < DStuvung.size()) {
                showNextWord();
            } else {
                finishGame();
            }
        });

        btnQuit.setOnClickListener(v -> {
            Intent intent = new Intent(WordMattersActivity.this, MainActivity.class);
            startActivity(intent);
            finish();
        });
    }

    private void loadVocabulary() {
        try {
            database = Database.initDatabase(this, DATABASE_NAME);
            Cursor cursor = database.rawQuery("SELECT * FROM TuVung ORDER BY RANDOM() LIMIT 20", null);

            DStuvung.clear();
            while (cursor.moveToNext()) {
                int id = cursor.getInt(0);
                String tu = cursor.getString(1);
                String nghia = cursor.getString(2);
                String phienAm = cursor.getString(3);

                DStuvung.add(new TuVung(id, tu, nghia, phienAm));
            }
            cursor.close();

        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(this, "Lỗi khi tải từ vựng", Toast.LENGTH_SHORT).show();
        }
    }

    private void showNextWord() {
        if (tu >= DStuvung.size()) return;

        TuVung tuVung = DStuvung.get(tu);
        currentWord = tuVung.getTu().toUpperCase();
        currentMeaning = tuVung.getNghia();

        // Update UI
        textQuestion.setText(getString(R.string.word_format, currentWord));
        tvWordCount.setText(getString(R.string.word_count_format, tu + 1, DStuvung.size()));
        tvScore.setText(getString(R.string.score_format, score));

        // Clear previous answer
        edtAnswer.setText("");
        textScreen.setText("");

        // Create scrambled letters
        createScrambledLetters();

        // Auto-speak the word
        speakWord(currentWord);
    }

    private void createScrambledLetters() {
        layoutLetters.removeAllViews();

        ArrayList<Character> letters = new ArrayList<>();
        for (char c : currentWord.toCharArray()) {
            letters.add(c);
        }
        Collections.shuffle(letters);

        for (char letter : letters) {
            Button letterButton = new Button(this);
            letterButton.setText(String.valueOf(letter));
            letterButton.setOnClickListener(v -> {
                String currentText = edtAnswer.getText().toString();
                edtAnswer.setText(currentText + letter);
            });

            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
            );
            params.setMargins(8, 8, 8, 8);
            letterButton.setLayoutParams(params);

            layoutLetters.addView(letterButton);
        }
    }

    private void checkAnswer() {
        String userAnswer = edtAnswer.getText().toString().trim().toUpperCase();

        if (userAnswer.isEmpty()) {
            Toast.makeText(this, "Vui lòng nhập đáp án", Toast.LENGTH_SHORT).show();
            return;
        }

        if (userAnswer.equals(currentWord)) {
            score += 10;
            Toast.makeText(this, getString(R.string.correct_answer), Toast.LENGTH_SHORT).show();
            textScreen.setText("Correct! +10 points");
            textScreen.setTextColor(getResources().getColor(android.R.color.holo_green_dark));
        } else {
            Toast.makeText(this, getString(R.string.wrong_answer), Toast.LENGTH_SHORT).show();
            textScreen.setText("Wrong! Correct answer: " + currentWord);
            textScreen.setTextColor(getResources().getColor(android.R.color.holo_red_dark));
        }

        // Update score display
        tvScore.setText(getString(R.string.score_format, score));

        // Enable next button
        btnNext.setVisibility(View.VISIBLE);
    }

    private void speakWord(String word) {
        if (textToSpeech != null) {
            textToSpeech.speak(word, TextToSpeech.QUEUE_FLUSH, null, null);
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

    private void finishGame() {
        Intent intent = new Intent(WordMattersActivity.this, FinishHTVActivity.class);
        intent.putExtra("score", score);
        intent.putExtra("totalwords", DStuvung.size());
        startActivity(intent);
        finish();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (textToSpeech != null) {
            textToSpeech.stop();
            textToSpeech.shutdown();
        }
        if (database != null && database.isOpen()) {
            database.close();
        }
    }
}
