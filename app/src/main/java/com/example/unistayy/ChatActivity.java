package com.example.unistayy;

import android.app.Activity;
import android.content.Intent;
import android.database.Cursor;
import android.graphics.Color;
import android.net.Uri;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.HorizontalScrollView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.core.content.ContextCompat;

public class ChatActivity extends Activity {

    private DatabaseHelper database;
    private int currentUserId;
    private String currentUserName;
    private String currentUserRole;

    private int otherUserId;
    private int accommodationId;
    private String otherUserName;
    private String propertyName;
    private String otherUserPhone;

    private TextView tvChatRecipientName, tvChatPropertySub;
    private ScrollView scrollChat;
    private LinearLayout containerChatMessages;
    private HorizontalScrollView layoutQuickReplies;
    private LinearLayout containerQuickReplies;
    private EditText etChatInput;
    private Button btnChatBack, btnChatCall, btnChatSend;

    private static final String[] STUDENT_QUICK_MESSAGES = {
            "Is this still available?",
            "How much is the deposit?",
            "Are utilities & WiFi included?",
            "Can I schedule a viewing?",
            "Is this unit for male or female students?",
            "What is the minimum tenancy period?"
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_chat);

        database = new DatabaseHelper(this);
        currentUserId = SessionManager.getUserID(this);
        currentUserName = SessionManager.getName(this);
        currentUserRole = SessionManager.getRole(this);

        if (currentUserId == -1) {
            Toast.makeText(this, "Session expired. Please log in again.", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        otherUserId = getIntent().getIntExtra("otherUserId", -1);
        accommodationId = getIntent().getIntExtra("accommodationId", -1);
        otherUserName = getIntent().getStringExtra("otherUserName");
        propertyName = getIntent().getStringExtra("propertyName");
        otherUserPhone = getIntent().getStringExtra("otherUserPhone");

        if (otherUserId == -1 || accommodationId == -1) {
            Toast.makeText(this, "Conversation details unavailable.", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        tvChatRecipientName = findViewById(R.id.tvChatRecipientName);
        tvChatPropertySub = findViewById(R.id.tvChatPropertySub);
        scrollChat = findViewById(R.id.scrollChat);
        containerChatMessages = findViewById(R.id.containerChatMessages);
        layoutQuickReplies = findViewById(R.id.layoutQuickReplies);
        containerQuickReplies = findViewById(R.id.containerQuickReplies);
        etChatInput = findViewById(R.id.etChatInput);
        btnChatBack = findViewById(R.id.btnChatBack);
        btnChatCall = findViewById(R.id.btnChatCall);
        btnChatSend = findViewById(R.id.btnChatSend);

        tvChatRecipientName.setText(otherUserName != null && !otherUserName.isEmpty() ? otherUserName : "Chat");
        tvChatPropertySub.setText(propertyName != null ? propertyName : "Accommodation");

        if (otherUserPhone == null || otherUserPhone.trim().isEmpty()) {
            otherUserPhone = database.getUserPhone(otherUserId);
        }

        btnChatBack.setOnClickListener(v -> finish());

        btnChatCall.setOnClickListener(v -> {
            if (otherUserPhone != null && !otherUserPhone.trim().isEmpty()) {
                Intent dialIntent = new Intent(Intent.ACTION_DIAL, Uri.parse("tel:" + otherUserPhone.trim()));
                startActivity(dialIntent);
            } else {
                Toast.makeText(this, "Phone number unavailable", Toast.LENGTH_SHORT).show();
            }
        });

        btnChatSend.setOnClickListener(v -> sendMessage());

        setupQuickReplies();

        database.markConversationAsRead(currentUserId, otherUserId, accommodationId);
        loadConversation();
    }

    private void setupQuickReplies() {
        if ("Landlord".equalsIgnoreCase(currentUserRole)) {
            layoutQuickReplies.setVisibility(View.GONE);
            return;
        }

        layoutQuickReplies.setVisibility(View.VISIBLE);
        containerQuickReplies.removeAllViews();

        float density = getResources().getDisplayMetrics().density;
        int padH = (int) (14 * density);
        int padV = (int) (10 * density);
        int marginEnd = (int) (8 * density);
        int minHeight = (int) (48 * density);
        int navyColor = ContextCompat.getColor(this, R.color.navy_primary);

        for (String prompt : STUDENT_QUICK_MESSAGES) {
            TextView chip = new TextView(this);
            chip.setText(prompt);
            chip.setTextSize(13f);
            chip.setTextColor(navyColor);
            chip.setGravity(Gravity.CENTER);
            chip.setMinHeight(minHeight);
            chip.setPadding(padH, padV, padH, padV);
            chip.setBackgroundResource(R.drawable.bg_quick_reply_chip);

            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
            );
            params.setMarginEnd(marginEnd);
            chip.setLayoutParams(params);

            chip.setOnClickListener(v -> {
                etChatInput.setText(prompt);
                etChatInput.setSelection(prompt.length());
                etChatInput.requestFocus();
            });

            containerQuickReplies.addView(chip);
        }
    }

    private void loadConversation() {
        containerChatMessages.removeAllViews();
        Cursor cursor = database.getConversationMessages(currentUserId, otherUserId, accommodationId);

        float density = getResources().getDisplayMetrics().density;
        int maxBubbleWidth = (int) (getResources().getDisplayMetrics().widthPixels * 0.75f);
        int padH = (int) (14 * density);
        int padV = (int) (10 * density);
        int marginBottom = (int) (10 * density);

        if (cursor == null || !cursor.moveToFirst()) {
            if (cursor != null) {
                cursor.close();
            }
            TextView empty = new TextView(this);
            empty.setText("Start the conversation about " + (propertyName != null ? propertyName : "this property") + ".");
            empty.setTextColor(Color.GRAY);
            empty.setGravity(Gravity.CENTER);
            empty.setPadding(padH, padV * 2, padH, padV * 2);
            containerChatMessages.addView(empty);
            return;
        }

        do {
            int senderId = cursor.getInt(cursor.getColumnIndexOrThrow("sender_id"));
            String message = cursor.getString(cursor.getColumnIndexOrThrow("message"));
            boolean isSentByMe = (senderId == currentUserId);

            LinearLayout row = new LinearLayout(this);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setGravity(isSentByMe ? Gravity.END : Gravity.START);
            LinearLayout.LayoutParams rowParams = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
            );
            rowParams.setMargins(0, 0, 0, marginBottom);
            row.setLayoutParams(rowParams);

            TextView bubble = new TextView(this);
            bubble.setText(message != null ? message : "");
            bubble.setTextSize(15f);
            bubble.setMaxWidth(maxBubbleWidth);
            bubble.setPadding(padH, padV, padH, padV);

            if (isSentByMe) {
                bubble.setBackgroundResource(R.drawable.bg_chat_bubble_sent);
                bubble.setTextColor(Color.WHITE);
            } else {
                bubble.setBackgroundResource(R.drawable.bg_chat_bubble_received);
                bubble.setTextColor(Color.BLACK);
            }

            row.addView(bubble);
            containerChatMessages.addView(row);
        } while (cursor.moveToNext());

        cursor.close();
        scrollChat.post(() -> scrollChat.fullScroll(View.FOCUS_DOWN));
    }

    private void sendMessage() {
        String text = etChatInput.getText().toString().trim();
        if (text.isEmpty()) {
            return;
        }

        boolean isLandlordReply = "Landlord".equalsIgnoreCase(currentUserRole);
        boolean sent = database.sendEnquiryOrMessage(
                currentUserId,
                otherUserId,
                accommodationId,
                currentUserName,
                propertyName != null ? propertyName : "Accommodation",
                text,
                isLandlordReply
        );

        if (sent) {
            etChatInput.setText("");
            loadConversation();
        } else {
            Toast.makeText(this, "Failed to send message", Toast.LENGTH_SHORT).show();
        }
    }
}