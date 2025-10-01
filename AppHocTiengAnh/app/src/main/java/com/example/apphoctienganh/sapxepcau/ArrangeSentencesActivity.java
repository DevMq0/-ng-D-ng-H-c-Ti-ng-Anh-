package com.example.apphoctienganh.sapxepcau;

import android.content.Intent;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.apphoctienganh.R;
import com.example.apphoctienganh.taikhoan.DatabaseAccess;
import com.example.apphoctienganh.database.Database;

import java.util.ArrayList;

public class ArrangeSentencesActivity extends AppCompatActivity {
    final String DATABASE_NAME = "HocNgonNgu.db";
    SQLiteDatabase database;
    DatabaseAccess DB;

    private int presCounter = 0;
    private String[] keys = {"part1", "part2", "part3", "part4"};
    private String textAnswer = "SUNNYSKY";
    private int maxPresCounter = 4;
    Button btnquit;
    TextView textScreen, textTitle;
    TextView tvQuestionCount, tvScore;
    ArrayList<CauSapXep> cauSapXeps;
    Animation smallbigforth;
    int idbo;
    private int score = 0;
    int dem;
    int cau = 1;
    String user; // Thay đổi từ User thành String

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_arrange_sentences);

        DB = DatabaseAccess.getInstance(getApplicationContext());

        initViews();
        setupClickListeners();
        LayUser();

        Intent intent = getIntent();
        idbo = intent.getIntExtra("BoSXC", 0);

        loadQuestions();
        if (cauSapXeps.size() > 0) {
            showNextQuestion();
        }
    }

    private void initViews() {
        textScreen = findViewById(R.id.textSXC);
        tvQuestionCount = findViewById(R.id.tvQuestionSXC);
        tvScore = findViewById(R.id.tvScoreSXC);
        btnquit = findViewById(R.id.btnQuitSXC);

        cauSapXeps = new ArrayList<>();
        smallbigforth = AnimationUtils.loadAnimation(this, R.anim.smallbigforth);
    }

    private void setupClickListeners() {
        btnquit.setOnClickListener(v -> {
            // Navigate back to SapXepCauActivity
            Intent intent = new Intent(ArrangeSentencesActivity.this, SapXepCauActivity.class);
            startActivity(intent);
            finish();
        });

        // Setup click listeners for word parts
        setupWordPartsClickListeners();
    }

    private void setupWordPartsClickListeners() {
        for (int i = 1; i <= 4; i++) {
            LinearLayout layoutPart = findViewById(getResources().getIdentifier("layoutPart" + i, "id", getPackageName()));
            if (layoutPart != null) {
                layoutPart.setOnClickListener(v -> handleWordPartClick(v));
            }
        }
    }

    private void handleWordPartClick(View view) {
        // Handle word part selection
        EditText editDapAn = findViewById(R.id.editDapAn);
        if (editDapAn != null && view instanceof LinearLayout) {
            LinearLayout layout = (LinearLayout) view;
            if (layout.getChildCount() > 0 && layout.getChildAt(0) instanceof TextView) {
                TextView textView = (TextView) layout.getChildAt(0);
                String word = textView.getText().toString();

                String currentText = editDapAn.getText().toString();
                if (!currentText.isEmpty()) {
                    currentText += " ";
                }
                editDapAn.setText(currentText + word);

                // Hide the selected word part
                layout.setVisibility(View.INVISIBLE);
            }
        }
    }

    private void loadQuestions() {
        try {
            database = Database.initDatabase(this, DATABASE_NAME);
            Cursor cursor = database.rawQuery("SELECT * FROM CauSapXep WHERE IdBo = ?", new String[]{String.valueOf(idbo)});

            cauSapXeps.clear();
            while (cursor.moveToNext()) {
                int id = cursor.getInt(0);
                int idBo = cursor.getInt(1);
                String cauHoi = cursor.getString(2);
                String dapAn = cursor.getString(3);

                cauSapXeps.add(new CauSapXep(id, idBo, cauHoi, dapAn));
            }
            cursor.close();

        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(this, "Lỗi khi tải câu hỏi", Toast.LENGTH_SHORT).show();
        }
    }

    private void showNextQuestion() {
        if (cau - 1 >= cauSapXeps.size()) {
            // Finish activity and go to result
            Intent intent = new Intent(ArrangeSentencesActivity.this, FinishSXCActivity.class);
            intent.putExtra("score", score);
            intent.putExtra("totalQuestions", cauSapXeps.size());
            startActivity(intent);
            finish();
            return;
        }

        CauSapXep currentQuestion = cauSapXeps.get(cau - 1);
        textAnswer = currentQuestion.getDapAn();

        // Update UI
        tvQuestionCount.setText(getString(R.string.question_format, cau, cauSapXeps.size()));
        tvScore.setText(getString(R.string.score_format, score));
        textScreen.setText(currentQuestion.getCauHoi());

        // Reset answer field
        EditText editDapAn = findViewById(R.id.editDapAn);
        if (editDapAn != null) {
            editDapAn.setText("");
        }

        // Show all word parts
        for (int i = 1; i <= 4; i++) {
            LinearLayout layoutPart = findViewById(getResources().getIdentifier("layoutPart" + i, "id", getPackageName()));
            if (layoutPart != null) {
                layoutPart.setVisibility(View.VISIBLE);
            }
        }

        // Create scrambled word parts
        createScrambledWordParts(textAnswer);
    }

    private void createScrambledWordParts(String sentence) {
        String[] words = sentence.split(" ");

        // Randomly distribute words to 4 parts
        for (int i = 0; i < Math.min(words.length, 4); i++) {
            LinearLayout layoutPart = findViewById(getResources().getIdentifier("layoutPart" + (i + 1), "id", getPackageName()));
            if (layoutPart != null) {
                layoutPart.removeAllViews();

                TextView textView = new TextView(this);
                textView.setText(words[i]);
                textView.setTextSize(16);
                textView.setPadding(16, 8, 16, 8);
                textView.setBackgroundResource(R.drawable.button_background);
                textView.setGravity(Gravity.CENTER);

                layoutPart.addView(textView);
            }
        }
    }

    public void checkAnswer() {
        EditText editDapAn = findViewById(R.id.editDapAn);
        if (editDapAn != null) {
            String userAnswer = editDapAn.getText().toString().trim();

            if (userAnswer.equalsIgnoreCase(textAnswer)) {
                score += 10;
                Toast.makeText(this, getString(R.string.correct_answer), Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(this, getString(R.string.wrong_answer) + " Đáp án: " + textAnswer, Toast.LENGTH_LONG).show();
            }

            cau++;
            showNextQuestion();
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

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (database != null && database.isOpen()) {
            database.close();
        }
    }
}
