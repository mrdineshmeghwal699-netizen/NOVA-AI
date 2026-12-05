package com.nova.ai;

import android.app.Activity;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.Gravity;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class MainActivity extends Activity {

    private LinearLayout chatContainer;
    private ScrollView chatScroll;
    private EditText inputBox;
    private SharedPreferences prefs;
    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private final Handler mainHandler = new Handler(Looper.getMainLooper());

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        prefs = getSharedPreferences("NOVA_PREFS", MODE_PRIVATE);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(Color.parseColor("#0D1117"));
        root.setPadding(24, 32, 24, 24);

        // Header
        TextView header = new TextView(this);
        header.setText("NOVA AI • Brain Connected");
        header.setTextColor(Color.parseColor("#58A6FF"));
        header.setTextSize(20);
        header.setPadding(0, 0, 0, 16);
        root.addView(header);

        // API Key Setup Bar (Safe local storage on phone)
        LinearLayout keyRow = new LinearLayout(this);
        keyRow.setOrientation(LinearLayout.HORIZONTAL);
        keyRow.setPadding(0, 0, 0, 16);

        EditText keyInput = new EditText(this);
        keyInput.setHint("Paste Gemini API Key here...");
        keyInput.setHintTextColor(Color.parseColor("#6E7681"));
        keyInput.setTextColor(Color.WHITE);
        keyInput.setTextSize(13);
        keyInput.setBackgroundColor(Color.parseColor("#161B22"));
        keyInput.setPadding(18, 14, 18, 14);
        String savedKey = prefs.getString("gemini_api_key", "");
        if (!savedKey.isEmpty()) {
            keyInput.setText(savedKey);
        }
        LinearLayout.LayoutParams keyParams = new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1.0f
        );
        keyParams.setMarginEnd(12);
        keyInput.setLayoutParams(keyParams);

        Button saveKeyBtn = new Button(this);
        saveKeyBtn.setText("Save Key");
        saveKeyBtn.setTextColor(Color.WHITE);
        saveKeyBtn.setTextSize(12);
        saveKeyBtn.setBackgroundColor(Color.parseColor("#30363D"));
        saveKeyBtn.setOnClickListener(v -> {
            String k = keyInput.getText().toString().trim();
            prefs.edit().putString("gemini_api_key", k).apply();
            addBubble("NOVA: API Key aapke phone me surakshit save ho gayi hai! Ab kuch bhi puchein.", "#161B22", Gravity.START);
        });

        keyRow.addView(keyInput);
        keyRow.addView(saveKeyBtn);
        root.addView(keyRow);

        // Chat Area
        chatScroll = new ScrollView(this);
        LinearLayout.LayoutParams scrollParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1.0f
        );
        chatScroll.setLayoutParams(scrollParams);

        chatContainer = new LinearLayout(this);
        chatContainer.setOrientation(LinearLayout.VERTICAL);
        chatScroll.addView(chatContainer);
        root.addView(chatScroll);

        // Input Row
        LinearLayout inputRow = new LinearLayout(this);
        inputRow.setOrientation(LinearLayout.HORIZONTAL);
        inputRow.setGravity(Gravity.CENTER_VERTICAL);
        inputRow.setPadding(0, 16, 0, 0);

        inputBox = new EditText(this);
        inputBox.setHint("Ask NOVA anything...");
        inputBox.setHintTextColor(Color.parseColor("#6E7681"));
        inputBox.setTextColor(Color.WHITE);
        inputBox.setBackgroundColor(Color.parseColor("#161B22"));
        inputBox.setPadding(24, 20, 24, 20);
        LinearLayout.LayoutParams inputParams = new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1.0f
        );
        inputParams.setMarginEnd(16);
        inputBox.setLayoutParams(inputParams);

        Button sendBtn = new Button(this);
        sendBtn.setText("Send");
        sendBtn.setTextColor(Color.WHITE);
        sendBtn.setBackgroundColor(Color.parseColor("#238636"));

        sendBtn.setOnClickListener(v -> {
            String msg = inputBox.getText().toString().trim();
            if (!msg.isEmpty()) {
                addBubble("You: " + msg, "#1F6FEB", Gravity.END);
                inputBox.setText("");
                askGeminiBrain(msg);
            }
        });

        inputRow.addView(inputBox);
        inputRow.addView(sendBtn);
        root.addView(inputRow);

        setContentView(root);

        if (savedKey.isEmpty()) {
            addBubble("NOVA: Namaste! Upar box me apni Gemini API Key paste karke 'Save Key' dabayein.", "#161B22", Gravity.START);
        } else {
            addBubble("NOVA: Namaste! Main taiyar hoon. Aaj main aapki kya madad kar sakta hoon?", "#161B22", Gravity.START);
        }
    }

    private void askGeminiBrain(String prompt) {
        String apiKey = prefs.getString("gemini_api_key", "").trim();
        if (apiKey.isEmpty()) {
            addBubble("NOVA: Pehle upar apni API Key daal kar 'Save Key' dabayein.", "#8B2635", Gravity.START);
            return;
        }

        addBubble("NOVA: Soch raha hoon...", "#161B22", Gravity.START);

        executor.execute(() -> {
            try {
                URL url = new URL("https://generativelanguage.googleapis.com/v1beta/models/gemini-2.5-flash:generateContent?key=" + apiKey);
                HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod("POST");
                conn.setRequestProperty("Content-Type", "application/json; charset=UTF-8");
                conn.setDoOutput(true);
                conn.setConnectTimeout(15000);
                conn.setReadTimeout(20000);

                String systemPrompt = "You are NOVA, a helpful, smart personal AI assistant on Android. Reply clearly and concisely in the user's language (Hindi/Hinglish/English). User says: " + prompt;

                JSONObject textPart = new JSONObject();
                textPart.put("text", systemPrompt);

                JSONArray partsArray = new JSONArray();
                partsArray.put(textPart);

                JSONObject contentObj = new JSONObject();
                contentObj.put("parts", partsArray);

                JSONArray contentsArray = new JSONArray();
                contentsArray.put(contentObj);

                JSONObject requestBody = new JSONObject();
                requestBody.put("contents", contentsArray);

                try (OutputStream os = conn.getOutputStream()) {
                    byte[] input = requestBody.toString().getBytes(StandardCharsets.UTF_8);
                    os.write(input, 0, input.length);
                }

                int code = conn.getResponseCode();
                BufferedReader br = new BufferedReader(new InputStreamReader(
                        code >= 200 && code < 300 ? conn.getInputStream() : conn.getErrorStream(),
                        StandardCharsets.UTF_8
                ));

                StringBuilder response = new StringBuilder();
                String line;
                while ((line = br.readLine()) != null) {
                    response.append(line);
                }
                br.close();

                if (code >= 200 && code < 300) {
                    JSONObject jsonRes = new JSONObject(response.toString());
                    String reply = jsonRes.getJSONArray("candidates")
                            .getJSONObject(0)
                            .getJSONObject("content")
                            .getJSONArray("parts")
                            .getJSONObject(0)
                            .getString("text");

                    mainHandler.post(() -> addBubble("NOVA: " + reply.trim(), "#161B22", Gravity.START));
                } else {
                    mainHandler.post(() -> addBubble("NOVA Error (" + code + "): API Key ya limit check karein.", "#8B2635", Gravity.START));
                }

            } catch (Exception e) {
                mainHandler.post(() -> addBubble("NOVA Network Error: " + e.getMessage(), "#8B2635", Gravity.START));
            }
        });
    }

    private void addBubble(String text, String bgHex, int gravity) {
        TextView bubble = new TextView(this);
        bubble.setText(text);
        bubble.setTextColor(Color.WHITE);
        bubble.setTextSize(15);
        bubble.setBackgroundColor(Color.parseColor(bgHex));
        bubble.setPadding(24, 18, 24, 18);

        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        );
        params.gravity = gravity;
        params.setMargins(0, 0, 0, 14);
        bubble.setLayoutParams(params);

        chatContainer.addView(bubble);
        chatScroll.post(() -> chatScroll.fullScroll(ScrollView.FOCUS_DOWN));
    }
}
