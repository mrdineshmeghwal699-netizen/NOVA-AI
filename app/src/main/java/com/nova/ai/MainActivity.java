package com.nova.ai;

import android.animation.ObjectAnimator;
import android.animation.PropertyValuesHolder;
import android.animation.ValueAnimator;
import android.app.Activity;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.speech.RecognizerIntent;
import android.speech.tts.TextToSpeech;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.AccelerateDecelerateInterpolator;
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
import java.util.ArrayList;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class MainActivity extends Activity {

    private static final int VOICE_REQ_CODE = 101;

    private LinearLayout chatContainer;
    private ScrollView chatScroll;
    private EditText inputBox;
    private TextView statusText;
    private View neuralCoreOuter;
    private View neuralCoreInner;
    private ObjectAnimator pulseAnim;

    private SharedPreferences prefs;
    private TextToSpeech tts;
    private boolean voiceOutputEnabled = true;

    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private final Handler mainHandler = new Handler(Looper.getMainLooper());

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        prefs = getSharedPreferences("NOVA_PREFS", MODE_PRIVATE);

        // Initialize Text-to-Speech (NOVA Voice)
        tts = new TextToSpeech(this, status -> {
            if (status == TextToSpeech.SUCCESS) {
                tts.setLanguage(new Locale("hi", "IN"));
                tts.setPitch(0.95f);
                tts.setSpeechRate(1.05f);
            }
        });

        // Root Futuristic Deep-Space Container
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(Color.parseColor("#050811"));
        root.setFitsSystemWindows(true);
        root.setPadding(28, 36, 28, 24);

        // --- TOP HUD BAR ---
        LinearLayout topHud = new LinearLayout(this);
        topHud.setOrientation(LinearLayout.HORIZONTAL);
        topHud.setGravity(Gravity.CENTER_VERTICAL);
        topHud.setPadding(24, 18, 24, 18);
        topHud.setBackground(createCyberBox("#0B132B", "#00F3FF", 24, 2));

        LinearLayout titleCol = new LinearLayout(this);
        titleCol.setOrientation(LinearLayout.VERTICAL);
        titleCol.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        TextView title = new TextView(this);
        title.setText("N.O.V.A.  //  OS v2.0");
        title.setTextColor(Color.parseColor("#00F3FF"));
        title.setTextSize(18);
        title.setTypeface(Typeface.MONOSPACE, Typeface.BOLD);

        statusText = new TextView(this);
        statusText.setText("● NEURAL CORE STANDBY");
        statusText.setTextColor(Color.parseColor("#00FF9D"));
        statusText.setTextSize(11);
        statusText.setTypeface(Typeface.MONOSPACE);

        titleCol.addView(title);
        titleCol.addView(statusText);

        Button muteBtn = new Button(this);
        muteBtn.setText("🔊 VOICE ON");
        muteBtn.setTextColor(Color.parseColor("#00F3FF"));
        muteBtn.setTextSize(11);
        muteBtn.setTypeface(Typeface.MONOSPACE, Typeface.BOLD);
        muteBtn.setBackground(createCyberBox("#111D3A", "#00F3FF", 16, 1));
        muteBtn.setPadding(20, 10, 20, 10);
        muteBtn.setOnClickListener(v -> {
            voiceOutputEnabled = !voiceOutputEnabled;
            muteBtn.setText(voiceOutputEnabled ? "🔊 VOICE ON" : "🔇 MUTED");
            if (!voiceOutputEnabled && tts != null) tts.stop();
        });

        topHud.addView(titleCol);
        topHud.addView(muteBtn);
        root.addView(topHud);

        // --- ANIMATED NEURAL ORB (JARVIS CORE) ---
        LinearLayout orbContainer = new LinearLayout(this);
        orbContainer.setOrientation(LinearLayout.VERTICAL);
        orbContainer.setGravity(Gravity.CENTER);
        orbContainer.setPadding(0, 22, 0, 18);

        android.widget.FrameLayout orbFrame = new android.widget.FrameLayout(this);
        LinearLayout.LayoutParams frameParams = new LinearLayout.LayoutParams(150, 150);
        orbFrame.setLayoutParams(frameParams);

        neuralCoreOuter = new View(this);
        GradientDrawable outerCircle = new GradientDrawable();
        outerCircle.setShape(GradientDrawable.OVAL);
        outerCircle.setColor(Color.parseColor("#1000F3FF"));
        outerCircle.setStroke(4, Color.parseColor("#00F3FF"));
        neuralCoreOuter.setBackground(outerCircle);
        android.widget.FrameLayout.LayoutParams outerParams = new android.widget.FrameLayout.LayoutParams(150, 150, Gravity.CENTER);
        neuralCoreOuter.setLayoutParams(outerParams);

        neuralCoreInner = new View(this);
        GradientDrawable innerCircle = new GradientDrawable();
        innerCircle.setShape(GradientDrawable.OVAL);
        innerCircle.setColors(new int[]{Color.parseColor("#00F3FF"), Color.parseColor("#0066FF")});
        innerCircle.setGradientType(GradientDrawable.RADIAL_GRADIENT);
        innerCircle.setGradientRadius(60f);
        neuralCoreInner.setBackground(innerCircle);
        android.widget.FrameLayout.LayoutParams innerParams = new android.widget.FrameLayout.LayoutParams(78, 78, Gravity.CENTER);
        neuralCoreInner.setLayoutParams(innerParams);

        orbFrame.addView(neuralCoreOuter);
        orbFrame.addView(neuralCoreInner);
        orbContainer.addView(orbFrame);
        root.addView(orbContainer);

        startCoreAnimation(false);

        // --- HOLOGRAPHIC CHAT FEED ---
        chatScroll = new ScrollView(this);
        LinearLayout.LayoutParams scrollParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1.0f
        );
        scrollParams.setMargins(0, 4, 0, 14);
        chatScroll.setLayoutParams(scrollParams);

        chatContainer = new LinearLayout(this);
        chatContainer.setOrientation(LinearLayout.VERTICAL);
        chatScroll.addView(chatContainer);
        root.addView(chatScroll);

        // --- BOTTOM CYBER COMMAND CONSOLE ---
        LinearLayout inputRow = new LinearLayout(this);
        inputRow.setOrientation(LinearLayout.HORIZONTAL);
        inputRow.setGravity(Gravity.CENTER_VERTICAL);
        inputRow.setPadding(14, 12, 14, 12);
        inputRow.setBackground(createCyberBox("#0B132B", "#1E3A5F", 28, 2));

        // Voice Mic Button
        Button micBtn = new Button(this);
        micBtn.setText("🎙️");
        micBtn.setTextSize(18);
        micBtn.setBackground(createCyberBox("#112244", "#00F3FF", 50, 2));
        LinearLayout.LayoutParams micParams = new LinearLayout.LayoutParams(105, 105);
        micParams.setMarginEnd(12);
        micBtn.setLayoutParams(micParams);
        micBtn.setOnClickListener(v -> startVoiceListening());

        inputBox = new EditText(this);
        inputBox.setHint("Command NOVA or paste API Key...");
        inputBox.setHintTextColor(Color.parseColor("#5C7699"));
        inputBox.setTextColor(Color.parseColor("#E6F4FF"));
        inputBox.setTextSize(14);
        inputBox.setBackgroundColor(Color.TRANSPARENT);
        inputBox.setPadding(12, 14, 12, 14);
        LinearLayout.LayoutParams inputParams = new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1.0f
        );
        inputParams.setMarginEnd(10);
        inputBox.setLayoutParams(inputParams);

        Button sendBtn = new Button(this);
        sendBtn.setText("➤");
        sendBtn.setTextColor(Color.parseColor("#050811"));
        sendBtn.setTextSize(18);
        sendBtn.setTypeface(Typeface.DEFAULT_BOLD);
        sendBtn.setBackground(createCyberBox("#00F3FF", "#00F3FF", 50, 1));
        LinearLayout.LayoutParams sendParams = new LinearLayout.LayoutParams(105, 105);
        sendBtn.setLayoutParams(sendParams);

        sendBtn.setOnClickListener(v -> handleUserInput(inputBox.getText().toString().trim()));

        inputRow.addView(micBtn);
        inputRow.addView(inputBox);
        inputRow.addView(sendBtn);
        root.addView(inputRow);

        setContentView(root);

        String savedKey = prefs.getString("nova_api_key", "");
        if (savedKey.isEmpty()) {
            addCyberMessage("NOVA SYSTEM", "Welcome, Boss. System online hai.\n\nMujhe activate karne ke liye apni Groq Key (gsk_...) ya Gemini Key (AIza...) neeche box me paste karke ➤ dabayein.", false);
        } else {
            statusText.setText("● NEURAL CORE ONLINE");
            addCyberMessage("NOVA SYSTEM", "Systems calibrated. Main taiyar hoon, Boss. Boliye ya type kijiye.", false);
        }
    }

    private void handleUserInput(String msg) {
        if (msg.isEmpty()) return;
        inputBox.setText("");

        // Auto-detect Groq (gsk_) or Gemini (AIza) API Key
        if ((msg.startsWith("gsk_") || msg.startsWith("AIza")) && msg.length() > 25 && !msg.contains(" ")) {
            prefs.edit().putString("nova_api_key", msg).apply();
            statusText.setText("● NEURAL CORE ONLINE");
            String provider = msg.startsWith("gsk_") ? "GROQ ULTRA-FAST ENGINE" : "GEMINI NEURAL ENGINE";
            addCyberMessage("NOVA SYSTEM", "Authentication Successful! " + provider + " connected. Ab aap mujhse kuch bhi pooch sakte hain.", false);
            speakText("Authentication successful. Neural core is now online.");
            return;
        }

        addCyberMessage("YOU", msg, true);
        processWithAI(msg);
    }

    private void processWithAI(String prompt) {
        String apiKey = prefs.getString("nova_api_key", "").trim();
        if (apiKey.isEmpty()) {
            addCyberMessage("ALERT", "Pehle apni Groq (gsk_...) ya Gemini (AIza...) API Key neeche box me paste karke send karein.", false);
            return;
        }

        statusText.setText("● PROCESSING NEURAL QUERY...");
        statusText.setTextColor(Color.parseColor("#FFB800"));
        startCoreAnimation(true);

        executor.execute(() -> {
            try {
                String reply;
                if (apiKey.startsWith("gsk_")) {
                    reply = callGroqAPI(apiKey, prompt);
                } else {
                    reply = callGeminiAPI(apiKey, prompt);
                }

                mainHandler.post(() -> {
                    statusText.setText("● NEURAL CORE ONLINE");
                    statusText.setTextColor(Color.parseColor("#00FF9D"));
                    startCoreAnimation(false);
                    addCyberMessage("NOVA", reply, false);
                    speakText(reply);
                });

            } catch (Exception e) {
                mainHandler.post(() -> {
                    statusText.setText("● CORE ERROR");
                    statusText.setTextColor(Color.parseColor("#FF3B5C"));
                    startCoreAnimation(false);
                    addCyberMessage("SYSTEM ERROR", e.getMessage(), false);
                });
            }
        });
    }

    private String callGroqAPI(String apiKey, String prompt) throws Exception {
        URL url = new URL("https://api.groq.com/openai/v1/chat/completions");
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
        conn.setRequestMethod("POST");
        conn.setRequestProperty("Authorization", "Bearer " + apiKey);
        conn.setRequestProperty("Content-Type", "application/json; charset=UTF-8");
        conn.setDoOutput(true);
        conn.setConnectTimeout(15000);
        conn.setReadTimeout(20000);

        JSONArray messages = new JSONArray();
        JSONObject sysMsg = new JSONObject();
        sysMsg.put("role", "system");
        sysMsg.put("content", "You are NOVA, a futuristic, intelligent personal AI assistant like JARVIS. Address the user respectfully as Boss. Reply concisely and smartly in the user's language (Hindi/Hinglish/English).");
        messages.put(sysMsg);

        JSONObject userMsg = new JSONObject();
        userMsg.put("role", "user");
        userMsg.put("content", prompt);
        messages.put(userMsg);

        JSONObject body = new JSONObject();
        body.put("model", "llama-3.3-70b-versatile");
        body.put("messages", messages);

        try (OutputStream os = conn.getOutputStream()) {
            os.write(body.toString().getBytes(StandardCharsets.UTF_8));
        }

        int code = conn.getResponseCode();
        String resStr = readStream(code >= 200 && code < 300 ? conn.getInputStream() : conn.getErrorStream());
        if (code >= 200 && code < 300) {
            JSONObject json = new JSONObject(resStr);
            return json.getJSONArray("choices").getJSONObject(0).getJSONObject("message").getString("content").trim();
        } else {
            throw new Exception("Groq Error (" + code + "): Key check karein.");
        }
    }

    private String callGeminiAPI(String apiKey, String prompt) throws Exception {
        URL url = new URL("https://generativelanguage.googleapis.com/v1beta/models/gemini-2.5-flash:generateContent?key=" + apiKey);
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
        conn.setRequestMethod("POST");
        conn.setRequestProperty("Content-Type", "application/json; charset=UTF-8");
        conn.setDoOutput(true);

        JSONObject textPart = new JSONObject();
        textPart.put("text", "You are NOVA, a futuristic JARVIS-like personal AI assistant. Address user as Boss. Reply concisely in user's language: " + prompt);

        JSONArray parts = new JSONArray();
        parts.put(textPart);
        JSONObject content = new JSONObject();
        content.put("parts", parts);
        JSONArray contents = new JSONArray();
        contents.put(content);
        JSONObject body = new JSONObject();
        body.put("contents", contents);

        try (OutputStream os = conn.getOutputStream()) {
            os.write(body.toString().getBytes(StandardCharsets.UTF_8));
        }

        int code = conn.getResponseCode();
        String resStr = readStream(code >= 200 && code < 300 ? conn.getInputStream() : conn.getErrorStream());
        if (code >= 200 && code < 300) {
            JSONObject json = new JSONObject(resStr);
            return json.getJSONArray("candidates").getJSONObject(0).getJSONObject("content").getJSONArray("parts").getJSONObject(0).getString("text").trim();
        } else {
            throw new Exception("Gemini Error (" + code + "): Key check karein.");
        }
    }

    private String readStream(java.io.InputStream is) throws Exception {
        BufferedReader br = new BufferedReader(new InputStreamReader(is, StandardCharsets.UTF_8));
        StringBuilder sb = new StringBuilder();
        String line;
        while ((line = br.readLine()) != null) sb.append(line);
        br.close();
        return sb.toString();
    }

    private void addCyberMessage(String sender, String text, boolean isUser) {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(24, 16, 24, 18);

        if (isUser) {
            card.setBackground(createCyberBox("#0D254C", "#3B82F6", 22, 2));
        } else {
            card.setBackground(createCyberBox("#091526", "#00F3FF", 22, 2));
        }

        TextView tag = new TextView(this);
        tag.setText(sender);
        tag.setTextSize(10);
        tag.setTypeface(Typeface.MONOSPACE, Typeface.BOLD);
        tag.setTextColor(Color.parseColor(isUser ? "#60A5FA" : "#00F3FF"));
        tag.setPadding(0, 0, 0, 6);

        TextView msgView = new TextView(this);
        msgView.setText(text);
        msgView.setTextSize(14);
        msgView.setTextColor(Color.parseColor("#E6F4FF"));
        msgView.setLineSpacing(4f, 1.1f);

        card.addView(tag);
        card.addView(msgView);

        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        );
        params.gravity = isUser ? Gravity.END : Gravity.START;
        params.setMargins(isUser ? 60 : 0, 0, isUser ? 0 : 60, 16);
        card.setLayoutParams(params);

        chatContainer.addView(card);
        chatScroll.post(() -> chatScroll.fullScroll(ScrollView.FOCUS_DOWN));
    }

    private GradientDrawable createCyberBox(String fillHex, String strokeHex, float radius, int strokeWidth) {
        GradientDrawable gd = new GradientDrawable();
        gd.setColor(Color.parseColor(fillHex));
        gd.setCornerRadius(radius);
        gd.setStroke(strokeWidth, Color.parseColor(strokeHex));
        return gd;
    }

    private void startCoreAnimation(boolean fast) {
        if (pulseAnim != null) pulseAnim.cancel();
        PropertyValuesHolder scaleX = PropertyValuesHolder.ofFloat(View.SCALE_X, 0.92f, 1.12f);
        PropertyValuesHolder scaleY = PropertyValuesHolder.ofFloat(View.SCALE_Y, 0.92f, 1.12f);
        PropertyValuesHolder alpha = PropertyValuesHolder.ofFloat(View.ALPHA, 0.65f, 1.0f);

        pulseAnim = ObjectAnimator.ofPropertyValuesHolder(neuralCoreOuter, scaleX, scaleY, alpha);
        pulseAnim.setDuration(fast ? 450 : 1600);
        pulseAnim.setRepeatCount(ValueAnimator.INFINITE);
        pulseAnim.setRepeatMode(ValueAnimator.REVERSE);
        pulseAnim.setInterpolator(new AccelerateDecelerateInterpolator());
        pulseAnim.start();
    }

    private void startVoiceListening() {
        try {
            Intent intent = new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH);
            intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);
            intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE, "hi-IN");
            intent.putExtra(RecognizerIntent.EXTRA_PROMPT, "NOVA is listening...");
            startActivityForResult(intent, VOICE_REQ_CODE);
        } catch (Exception e) {
            addCyberMessage("SYSTEM", "Voice recognition is device par उपलब्ध nahi hai.", false);
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == VOICE_REQ_CODE && resultCode == RESULT_OK && data != null) {
            ArrayList<String> results = data.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS);
            if (results != null && !results.isEmpty()) {
                handleUserInput(results.get(0));
            }
        }
    }

    private void speakText(String text) {
        if (voiceOutputEnabled && tts != null) {
            String clean = text.replace("*", "").replace("#", "");
            tts.speak(clean, TextToSpeech.QUEUE_FLUSH, null, "NOVA_UTTERANCE");
        }
    }

    @Override
    protected void onDestroy() {
        if (tts != null) {
            tts.stop();
            tts.shutdown();
        }
        super.onDestroy();
    }
}
