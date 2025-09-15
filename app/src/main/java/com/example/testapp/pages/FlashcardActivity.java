package com.example.testapp.pages;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.testapp.R;
import com.example.testapp.utils.Question;
import com.example.testapp.utils.Quiz;
import com.google.gson.Gson;

import java.io.ByteArrayOutputStream;
import java.io.FileInputStream;
import java.nio.charset.StandardCharsets;
import java.util.*;
public class FlashcardActivity extends AppCompatActivity {


    Quiz quiz;

    Button nextBtn, submitBtn;
    TextView questionView, flashTitle;
    RadioButton option1, option2, option3, option4;
    RadioGroup optionGroup;
    @Override
    protected void onCreate(Bundle savedInstanceState){
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_flashcard);
        init();
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
    }

    int currentIndex = 0;
    int score = 0;
    String title = "";
    private void init(){
        Bundle extra = getIntent().getExtras();

        if(extra != null){
            title = extra.getString("fileName");
        }


        flashTitle = findViewById(R.id.flashTitle);
        String flashcardTitle = title.replaceAll("\\.(json|jso|js|j)$", "");
        flashTitle.setText(flashcardTitle);
        nextBtn = findViewById(R.id.nextBtn);
        nextBtn.setBackgroundTintList(null);
        submitBtn = findViewById(R.id.submitAnsBtn);
        submitBtn.setBackgroundTintList(null);
        questionView = findViewById(R.id.questionView);
        optionGroup = findViewById(R.id.radioGroup);
        option1 = findViewById(R.id.choiceA);
        option2 = findViewById(R.id.choiceB);
        option3 = findViewById(R.id.choiceC);
        option4 = findViewById(R.id.choiceD);

        quiz = parseJsonToQuiz(readJsonFromInternalStorage(title));
        showQuestions(currentIndex);


            nextBtn.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    int registeredOption = optionGroup.getCheckedRadioButtonId();

                   if(registeredOption != -1 ){
                       RadioButton selected = findViewById(registeredOption);
                       String selectedAns = selected.getText().toString();
                       if(checkAns(selectedAns, quiz.getValues().get(currentIndex).answer)){
                           if(currentIndex < quiz.getValues().size() - 1) {
                               currentIndex++;
                               optionGroup.clearCheck();
                               showQuestions(currentIndex);
                           }else if(currentIndex == quiz.getValues().size() - 1){
                               String stringedScore = Integer.toString(score);
                               Intent intent = new Intent(FlashcardActivity.this, ScoreActivity.class);
                               intent.putExtra("score", stringedScore.concat("/ "+quiz.getValues().size()));
                               intent.putExtra("fileName", title);
                               startActivity(intent);
                           }
                       }else{
                           Toast.makeText(v.getContext(), "You cannot next haha!", Toast.LENGTH_LONG).show();
                       }
                   }else{
                       Toast.makeText(v.getContext(), "You cannot next haha!", Toast.LENGTH_LONG).show();
                   }

                }
            });


            submitBtn.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    int registeredOption = optionGroup.getCheckedRadioButtonId();
                    RadioButton selected = findViewById(registeredOption);
                    String selectedAns = selected.getText().toString();
                    if(registeredOption != -1){
                        if(checkAns(selectedAns, quiz.getValues().get(currentIndex).answer)){
                            Toast.makeText(v.getContext(), "Correct! You may proceed to the next one", Toast.LENGTH_LONG).show();
                            score++;
                        }else{
                            Toast.makeText(v.getContext(), "Incorrect!", Toast.LENGTH_LONG).show();
                        }
                    }

                }
            });
    }

    private boolean checkAns(String selectedAns, String correctAns){
        if(selectedAns.equals(correctAns)){
            return true;
        }else{
            return false;
        }
    }




    private void showQuestions(int currentIndex){
        Question currentQuestion = quiz.getValues().get(currentIndex);

        questionView.setText(currentQuestion.question);

        List<Integer> numbers = Arrays.asList(0,1,2,3);
        Collections.shuffle(numbers);

        option1.setText(currentQuestion.options.get(numbers.get(0)));
        option2.setText(currentQuestion.options.get(numbers.get(1)));
        option3.setText(currentQuestion.options.get(numbers.get(2)));
        option4.setText(currentQuestion.options.get(numbers.get(3)));
    }


    private String readJsonFromInternalStorage(String fileName){
        try(FileInputStream fis = openFileInput(fileName)){
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            byte[] buffer = new byte[1024];
            int len;
            while((len  = fis.read(buffer)) != -1){
                baos.write(buffer, 0, len);
            }
            return baos.toString(StandardCharsets.UTF_8.name());
        }catch (Exception e){
            e.printStackTrace();
            return null;
        }
    }

    private Quiz parseJsonToQuiz(String json){
        try{
            Gson gson = new Gson();
            return gson.fromJson(json, Quiz.class);
        }catch(Exception e){
            e.printStackTrace();
            return null;
        }
    }


}
