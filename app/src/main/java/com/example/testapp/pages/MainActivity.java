package com.example.testapp.pages;


import android.content.Intent;
import android.graphics.Typeface;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import android.util.TypedValue;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.testapp.R;
import com.example.testapp.utils.GeminiApi;
import com.example.testapp.utils.Quiz;
import com.google.gson.Gson;
import com.tom_roush.pdfbox.android.PDFBoxResourceLoader;
import com.tom_roush.pdfbox.pdmodel.PDDocument;
import com.tom_roush.pdfbox.text.PDFTextStripper;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;


public class MainActivity extends AppCompatActivity {

    /*
    * lesson learned AppCompatActivity class has the context needed for other methods like getDir() to be accessed so when trying to create new classes i need
    * to always pass the context from the mainACTIVITY CLASS.
    * */


    TextView textview;
    Button pdfBtn;

    //GeminiApi api = new GeminiApi(this);


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        init();
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
    }

    private void init(){

        LinearLayout viewContainer;
        viewContainer = findViewById(R.id.viewContainer);
        File dir = getFilesDir();

        if(dir != null){
            File[] files = dir.listFiles((d, name)->name.endsWith(".json"));

            ArrayList<String> fileList = new ArrayList<>();
            for(File file: files){
                fileList.add(file.getName());
            }

            for(int i = 0; i < fileList.size(); i++){
                String name = fileList.get(i);
                TextView tv = new TextView(this);
                String cleanedTitle = "";
                if(name.length() > 15){
                    cleanedTitle = name.substring(0, 15).concat("-");
                }
                cleanedTitle = name.replaceAll("\\.(json|jso|js|j)$", "");
                tv.setText(cleanedTitle);

                LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT);
                params.setMargins(0, 0, 0, dpToPx(20));
                tv.setId(i);
                tv.setLayoutParams(params);
                tv.setTextColor(ContextCompat.getColor(this, R.color.white));
                tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 20);
                tv.setTypeface(tv.getTypeface(), Typeface.BOLD);

                tv.setPadding(dpToPx(20), dpToPx(20), dpToPx(0), dpToPx(20));

                tv.setBackgroundColor(ContextCompat.getColor(this, R.color.green));

                final String fileName = name;
                tv.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        Intent intent = new Intent(MainActivity.this, FlashcardActivity.class);
                        intent.putExtra("fileName", fileName);
                        startActivity(intent);
                    }
                });

                viewContainer.addView(tv);
            }



        }
        pdfBtn = findViewById(R.id.pdfBtn);
        pdfBtn.setBackgroundTintList(null);
        pdfBtn.setOnClickListener(new View.OnClickListener() {

        @Override
        public void onClick(View v) {
            Intent intent = new Intent(MainActivity.this, ConvertPageActivity.class); //mainact -> convert
            startActivity(intent);
        }
    });

    }

    private int dpToPx(int dp){
        return (int) (dp *  this.getResources().getDisplayMetrics().density);
    }





}