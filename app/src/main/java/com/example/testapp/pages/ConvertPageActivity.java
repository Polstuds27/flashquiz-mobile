package com.example.testapp.pages;

import android.content.Intent;
import android.database.Cursor;
import android.net.Uri;
import android.os.Bundle;
import android.provider.OpenableColumns;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

import com.example.testapp.R;
import com.example.testapp.utils.GeminiApi;
import com.tom_roush.pdfbox.android.PDFBoxResourceLoader;
import com.tom_roush.pdfbox.pdmodel.PDDocument;
import com.tom_roush.pdfbox.text.PDFTextStripper;

import java.io.InputStream;

public class ConvertPageActivity extends AppCompatActivity {


    GeminiApi api = new GeminiApi(this);
    private ActivityResultLauncher<Intent> pdfPickerLauncher;
    Button uploadBtn, makeBtn;
    InputStream inputStream;
    TextView fileLabel;


    @Override
    protected void onCreate(Bundle savedInstanceState){
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_convert_page);
        init();
    }
    String title = "";

    private void init(){

        fileLabel = findViewById(R.id.fileLabel);

        pdfPickerLauncher = registerForActivityResult( //this initializes the pdf picker launcher and to get the pdf i wanted.
                new ActivityResultContracts.StartActivityForResult(),
                result->{
                    if(result.getResultCode() == RESULT_OK && result.getData() != null){
                        Uri pdfUri = result.getData().getData();
                        try{
                            inputStream = getContentResolver().openInputStream(pdfUri);
                            title = getFileName(pdfUri);
                            fileLabel.setText(title);

                        }catch (Exception e){
                            e.printStackTrace();
                            Log.e("PICKER_FAILED", "Failed to open pdf");
                        }
                    }
                }
        );

        uploadBtn = findViewById(R.id.uploadbtn);
        uploadBtn.setBackgroundTintList(null);
        uploadBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                openFilePicker();
            }
        });

        makeBtn = findViewById(R.id.makebtn);
        makeBtn.setBackgroundTintList(null);
        makeBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Toast.makeText(ConvertPageActivity.this, "The File is being processed", Toast.LENGTH_LONG).show();
                String pdfContent = convertPDFtoString(inputStream);
                Log.d("Extracted _PDF", pdfContent);
                api.summarize(pdfContent, title, ConvertPageActivity.this);
                //Intent intent = new Intent(ConvertPageActivity.this, FlashcardReadyActivity.class);
            }
        });

    }

    private void openFilePicker(){
        Intent intent = new Intent(Intent.ACTION_GET_CONTENT);
        intent.setType("application/pdf");
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        pdfPickerLauncher.launch(Intent.createChooser(intent, "Select pdf"));
    }


    private String convertPDFtoString(InputStream path){

        PDFBoxResourceLoader.init(getApplicationContext());

        String content = "";
        try{
            PDDocument document = PDDocument.load(path);
            PDFTextStripper stripper = new PDFTextStripper();
            content = stripper.getText(document);
            document.close();
            Log.d("PDF TEXT", content);
        }catch(Exception e){
            e.printStackTrace();
            Log.e("PDF_ERROR", "FAILED TO READ PDF", e);
        }
        return content;
    }

    private String getFileName(Uri uri){
        String result = "";

        if(uri.getScheme().equals("content")){
            try(Cursor cursor = getContentResolver().query(uri, null, null, null,null)){
                if(cursor != null && cursor.moveToFirst()){
                    int nameIndex = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME);

                    if(nameIndex != -1){
                        result = cursor.getString(nameIndex);
                    }
                }
            }
        }

        if(result == null){
            result = uri.getLastPathSegment();
        }

        return result;
    }



}


