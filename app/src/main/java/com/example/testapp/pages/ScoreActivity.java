package com.example.testapp.pages;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.example.testapp.R;

public class ScoreActivity extends AppCompatActivity {


    Button homeBtn, takeAgainBtn;
    TextView scoreView;

    @Override
    protected void onCreate(Bundle savedInstanceState){
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_score);
        init();
    }

    private void init(){
        Bundle extra = getIntent().getExtras();
        String score = extra.getString("score");
        String fileName = extra.getString("fileName");

        scoreView = findViewById(R.id.score);
        scoreView.setText(score);

        homeBtn = findViewById(R.id.backHomeBtn);
        homeBtn.setBackgroundTintList(null);
        homeBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(ScoreActivity.this, MainActivity.class);
                startActivity(intent);
            }
        });


        takeAgainBtn = findViewById(R.id.takeAgainBtn);
        takeAgainBtn.setBackgroundTintList(null);
        takeAgainBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(ScoreActivity.this, FlashcardActivity.class);
                intent.putExtra("fileName", fileName);
                startActivity(intent);
            }
        });

    }

}
