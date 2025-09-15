package com.example.testapp.utils;

import static androidx.core.content.ContextCompat.startActivity;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.os.Looper;
import android.util.Log;
import android.widget.Toast;
import android.os.Handler;

import com.example.testapp.pages.FlashcardReadyActivity;
import com.google.common.util.concurrent.FutureCallback;
import com.google.common.util.concurrent.Futures;
import com.google.common.util.concurrent.ListenableFuture;
import com.google.firebase.ai.FirebaseAI;
import com.google.firebase.ai.GenerativeModel;
import com.google.firebase.ai.java.GenerativeModelFutures;
import com.google.firebase.ai.type.Content;
import com.google.firebase.ai.type.GenerateContentResponse;
import com.google.firebase.ai.type.GenerativeBackend;

import java.io.File;
import java.io.FileOutputStream;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;

public class GeminiApi {

    Executor executor = Executors.newSingleThreadExecutor();
    String resultText = "";

    private Context context;

    public GeminiApi(Context context){
        this.context = context;
    }


    public void summarize(String text, String title, Activity activity){

        String promptText = "Summarize this text-formed lesson for a reviewer. Here is the text:  " + text;


        GenerativeModel ai = FirebaseAI.getInstance(GenerativeBackend.googleAI())
                .generativeModel("gemini-2.5-flash");

        GenerativeModelFutures model = GenerativeModelFutures.from(ai);

        Content prompt = new Content.Builder()
                .addText(promptText)
                .build();

        ListenableFuture<GenerateContentResponse> response = model.generateContent(prompt);
        Futures.addCallback(response, new FutureCallback<GenerateContentResponse>() {
            @Override
            public void onSuccess(GenerateContentResponse result) {
                resultText = result.getText();
                Log.d("Summarized_gemini", resultText);


                new Handler(Looper.getMainLooper()).post(()->{
                    Toast.makeText(activity, "Summarization Successful, making flashcards...", Toast.LENGTH_LONG).show();
                    makeFlashcards(resultText, title, activity);
                });
            }

            @Override
            public void onFailure(Throwable t) {
                t.printStackTrace();
            }
        }, executor);

    }


    private void makeFlashcards(String summarizedText, String fileName, Activity act){

        String flashcardName = fileName;

        if(summarizedText == null || summarizedText.isEmpty()) return;

        String promptText = "Make 10 multiple choice questions, each having 4 options and an answer based on the summarized lesson" +
                "In JSON form structure like this:" +
                "{\n" +
                "    \"questions\": [\n" +
                "        {\n" +
                "        \"question\": \"Your question here\",\n" +
                "        \"options\": [\"option1\", \"option2\", \"option3\", \"option4\"],\n" +
                "        \"answer\": \"correct option\"\n" +
                "        }\n" +
                "    ]\n" +
                "    }" +
                "here is the summarized text " + summarizedText;

        GenerativeModel ai = FirebaseAI.getInstance(GenerativeBackend.googleAI())
                .generativeModel("gemini-2.5-flash-lite");

        GenerativeModelFutures model = GenerativeModelFutures.from(ai);

        Content prompt = new Content.Builder()
                .addText(promptText)
                .build();

        ListenableFuture<GenerateContentResponse> response = model.generateContent(prompt);
        Futures.addCallback(response, new FutureCallback<GenerateContentResponse>() {
            @Override
            public void onSuccess(GenerateContentResponse result) {
                String resultText = result.getText();
                Log.d("Gemini_raw", resultText);

                //sanitize gemini json response
                String json = resultText.trim();
                int start = json.indexOf("{");
                int end = json.lastIndexOf("}");

                if(start != -1 && end != -1 && end > start){
                    json = json.substring(start, end + 1);
                }else{
                    Log.e("GEMINI_JSON", "Could not find JSON object in response.");
                }

                //save to internal storage
                String fileName = flashcardName+".json";
                saveJsonToInternalStorage(fileName, json);

                Intent intent = new Intent(act, FlashcardReadyActivity.class);
                intent.putExtra("fileName", fileName);
                act.startActivity(intent);

            }

            @Override
            public void onFailure(Throwable t) {
                t.printStackTrace();
                // runOnUiThread(() -> Toast.makeText(MainActivity.this, "Failed to generate flashcards", Toast.LENGTH_SHORT).show());
            }
        }, executor);

    }


    private void saveJsonToInternalStorage(String fileName, String jsonContent){ //saves the json to internal storage of my phone
        try(FileOutputStream fos = context.openFileOutput(fileName, context.MODE_PRIVATE)){
            fos.write(jsonContent.getBytes(StandardCharsets.UTF_8));
            fos.flush();
            Log.d("Save JSON", "saved to: " + new File(context.getFilesDir(), fileName).getAbsolutePath());
        } catch (Exception e) {
            e.printStackTrace();
        }
    }



}
