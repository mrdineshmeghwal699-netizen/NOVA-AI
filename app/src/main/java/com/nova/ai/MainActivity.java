package com.nova.ai;

import android.app.Activity;
import android.graphics.Color;
import android.os.Bundle;
import android.view.Gravity;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

public class MainActivity extends Activity {

    private LinearLayout chatContainer;
    private ScrollView chatScroll;
    private EditText inputBox;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(Color.parseColor("#0D1117"));
        root.setPadding(24, 32, 24, 24);

        TextView header = new TextView(this);
        header.setText("NOVA AI • Online");
        header.setTextColor(Color.parseColor("#58A6FF"));
        header.setTextSize(22);
        header.setPadding(0, 0, 0, 20);
        root.addView(header);

        chatScroll = new ScrollView(this);
        LinearLayout.LayoutParams scrollParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                0,
                1.0f
        );
        chatScroll.setLayoutParams(scrollParams);

        chatContainer = new LinearLayout(this);
        chatContainer.setOrientation(LinearLayout.VERTICAL);
        chatScroll.addView(chatContainer);
        root.addView(chatScroll);

        LinearLayout inputRow = new LinearLayout(this);
        inputRow.setOrientation(LinearLayout.HORIZONTAL);
        inputRow.setGravity(Gravity.CENTER_VERTICAL);
        inputRow.setPadding(0, 16, 0, 0);

        inputBox = new EditText(this);
        inputBox.setHint("Ask NOVA something...");
        inputBox.setHintTextColor(Color.parseColor("#6E7681"));
        inputBox.setTextColor(Color.WHITE);
        inputBox.setBackgroundColor(Color.parseColor("#161B22"));
        inputBox.setPadding(24, 20, 24, 20);
        LinearLayout.LayoutParams inputParams = new LinearLayout.LayoutParams(
                0,
                ViewGroup.LayoutParams.WRAP_CONTENT,
                1.0f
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
                handleNovaReply(msg);
            }
        });

        inputRow.addView(inputBox);
        inputRow.addView(sendBtn);
        root.addView(inputRow);

        setContentView(root);

        addBubble("NOVA: Namaste! Chat UI ready hai. Agla step AI Brain connect karna hai.", "#161B22", Gravity.START);
    }

    private void handleNovaReply(String userMsg) {
        addBubble("NOVA: Maine suna — \"" + userMsg + "\". Jald hi online AI Brain judne wala hai!", "#161B22", Gravity.START);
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
