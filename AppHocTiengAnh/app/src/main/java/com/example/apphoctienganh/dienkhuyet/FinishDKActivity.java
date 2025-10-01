package com.example.apphoctienganh.dienkhuyet;

import android.content.Intent;
import android.os.Bundle;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.example.apphoctienganh.MainActivity;
import com.example.apphoctienganh.R;

public class FinishDKActivity extends AppCompatActivity {
    TextView txtcongrats, txtfinalqtrue, txtfinaltext, txtfinalScore;
    Button btnReturn;
    ImageView imgtrophy;
    int score;
    int questiontrue;
    int qcount;
    Animation smalltobig;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_finish_hoctap);

        smalltobig = AnimationUtils.loadAnimation(this, R.anim.smalltobig);
        Intent intent = getIntent();
        score = intent.getIntExtra("scoreDK", 0);
        questiontrue = intent.getIntExtra("questiontrueDK", 0);
        qcount = intent.getIntExtra("qcountDK", 0);

        Anhxa();

        if(questiontrue == 4){
            txtfinalqtrue.setText(getString(R.string.question_count, questiontrue, qcount));
            txtcongrats.setText(R.string.final_result);
            txtfinaltext.setText(R.string.almost_there);
            txtfinalScore.setText(getString(R.string.score_value, score));
        }
        if(questiontrue < 4){
            txtfinalqtrue.setText(getString(R.string.question_count, questiontrue, qcount));
            txtcongrats.setText(R.string.final_result);
            txtfinaltext.setText(R.string.good_luck);
            txtfinalScore.setText(getString(R.string.score_value, score));
        }

        btnReturn.setOnClickListener(v ->
            startActivity(new Intent(FinishDKActivity.this, MainActivity.class))
        );
    }

    public void Anhxa(){
        txtfinalScore = findViewById(R.id.tvPoints);
        txtcongrats = findViewById(R.id.txtcongrats);
        txtfinalqtrue = findViewById(R.id.txtquestiontrue);
        txtfinaltext = findViewById(R.id.txtfinaltext);
        btnReturn = findViewById(R.id.btnReturn);
        imgtrophy = findViewById(R.id.imgtrophy);
        imgtrophy.startAnimation(smalltobig);
    }
}
