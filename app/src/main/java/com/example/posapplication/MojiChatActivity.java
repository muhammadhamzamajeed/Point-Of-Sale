package com.example.posapplication;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;

public class MojiChatActivity extends AppCompatActivity {

    private DatabaseHelper db;
    private ListView listChat;
    private EditText etPrompt;
    private ArrayList<String> messages = new ArrayList<>();
    private ChatAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_moji_chat);

        db = new DatabaseHelper(this);
        listChat = findViewById(R.id.listChat);
        etPrompt = findViewById(R.id.etPrompt);

        adapter = new ChatAdapter();
        listChat.setAdapter(adapter);

        addMessage("🤖 Hi! I'm Moji, your Smart POS AI assistant. How can I help you today?");

        findViewById(R.id.btnBack).setOnClickListener(v -> finish());

        findViewById(R.id.btnSend).setOnClickListener(v -> {
            String prompt = etPrompt.getText().toString().trim();
            if (!prompt.isEmpty()) {
                sendPrompt(prompt);
            }
        });

        findViewById(R.id.chipPromptSales).setOnClickListener(v -> sendPrompt("Daily Sales Summary"));
        findViewById(R.id.chipPromptStock).setOnClickListener(v -> sendPrompt("Low Stock Alerts"));
        findViewById(R.id.chipPromptReceipt).setOnClickListener(v -> sendPrompt("Receipt & Tax Help"));
        findViewById(R.id.chipPromptSetup).setOnClickListener(v -> sendPrompt("Field Setup Info"));
    }

    private void sendPrompt(String prompt) {
        addMessage("👤 " + prompt);
        etPrompt.setText("");

        MojiManager.askMoji(this, prompt, db, answer -> {
            addMessage(answer);
        });
    }

    private void addMessage(String msg) {
        messages.add(msg);
        adapter.notifyDataSetChanged();
        listChat.smoothScrollToPosition(messages.size() - 1);
    }

    private class ChatAdapter extends ArrayAdapter<String> {
        ChatAdapter() {
            super(MojiChatActivity.this, 0, messages);
        }

        @Override
        public View getView(int position, View convertView, ViewGroup parent) {
            if (convertView == null) {
                convertView = LayoutInflater.from(MojiChatActivity.this)
                        .inflate(R.layout.item_chat_message, parent, false);
            }
            String msg = getItem(position);
            TextView tvMsg = convertView.findViewById(R.id.tvMessage);
            tvMsg.setText(msg);

            if (msg != null && msg.startsWith("👤")) {
                tvMsg.setBackgroundResource(R.drawable.btn_primary);
                tvMsg.setTextColor(0xFFFFFFFF);
            } else {
                tvMsg.setBackgroundResource(R.drawable.bg_card);
                tvMsg.setTextColor(0xFF00F5A0);
            }
            return convertView;
        }
    }
}
