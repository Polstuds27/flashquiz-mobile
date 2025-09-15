package com.example.testapp.pages;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity;

import com.example.testapp.R;
import com.example.testapp.utils.Quiz;
import com.google.gson.Gson;

import java.io.ByteArrayOutputStream;
import java.io.FileInputStream;
import java.nio.charset.StandardCharsets;

public class FlashcardReadyActivity extends AppCompatActivity {

    Button takeBtn;

    @Override
    protected void onCreate(Bundle savedInstanceState){
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_flashcard_ready);
        init();
    }

    private void init(){
        Bundle extra = getIntent().getExtras();
        String title = extra.getString("fileName");


        takeBtn = findViewById(R.id.takebtn);
        takeBtn.setBackgroundTintList(null);
        takeBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(FlashcardReadyActivity.this, FlashcardActivity.class);
                intent.putExtra("fileName", title);
                startActivity(intent);
            }
        });
    }



}
