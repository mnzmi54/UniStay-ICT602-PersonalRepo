package com.example.unistayy;

import android.app.Activity;
import android.content.Intent;
import android.database.Cursor;
import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

public class NotificationsActivity extends Activity {

    private DatabaseHelper database;
    private int currentUserId;
    private String currentUserName;
    private String currentUserRole;

    private TextView tvScreenTitle, tvScreenSubtitle, tvEnquiriesHeader;
    private TextView tvNoEnquiries, tvNoNotifications;
    private LinearLayout containerEnquiries, containerNotifications;
    private Button btnBack, btnMarkAllRead;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_notifications);

        database = new DatabaseHelper(this);
        currentUserId = SessionManager.getUserID(this);
        currentUserName = SessionManager.getName(this);
        currentUserRole = SessionManager.getRole(this);

        if (currentUserId == -1) {
            Toast.makeText(this, "Session expired. Please log in again.", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        tvScreenTitle = findViewById(R.id.tvScreenTitle);
        tvScreenSubtitle = findViewById(R.id.tvScreenSubtitle);
        tvEnquiriesHeader = findViewById(R.id.tvEnquiriesHeader);
        tvNoEnquiries = findViewById(R.id.tvNoEnquiries);
        tvNoNotifications = findViewById(R.id.tvNoNotifications);
        containerEnquiries = findViewById(R.id.containerEnquiries);
        containerNotifications = findViewById(R.id.containerNotifications);
        btnBack = findViewById(R.id.btnBack);
        btnMarkAllRead = findViewById(R.id.btnMarkAllRead);

        if ("Landlord".equalsIgnoreCase(currentUserRole)) {
            tvScreenTitle.setText("Notifications & Student Enquiries");
            tvScreenSubtitle.setText("View student enquiries, receive alerts, and contact interested students");
            tvEnquiriesHeader.setText("Student Enquiries");
        } else {
            tvScreenTitle.setText("Notifications & Messages");
            tvScreenSubtitle.setText("Listing updates and landlord replies");
            tvEnquiriesHeader.setText("Messages & Replies");
        }

        btnBack.setOnClickListener(v -> finish());
        btnMarkAllRead.setOnClickListener(v -> {
            database.markNotificationsAsRead(currentUserId);
            database.markMessagesAsRead(currentUserId);
            loadEnquiries();
            loadNotifications();
            Toast.makeText(this, "All notifications marked as read", Toast.LENGTH_SHORT).show();
        });

        loadEnquiries();
        loadNotifications();
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (database != null && currentUserId != -1) {
            loadEnquiries();
            loadNotifications();
        }
    }

    private void loadEnquiries() {
        containerEnquiries.removeAllViews();
        Cursor cursor = database.getReceivedMessages(currentUserId);

        if (cursor == null || !cursor.moveToFirst()) {
            if (cursor != null) {
                cursor.close();
            }
            tvNoEnquiries.setVisibility(View.VISIBLE);
            return;
        }

        tvNoEnquiries.setVisibility(View.GONE);
        LayoutInflater inflater = LayoutInflater.from(this);

        do {
            int senderId = cursor.getInt(cursor.getColumnIndexOrThrow("sender_id"));
            int accommodationId = cursor.getInt(cursor.getColumnIndexOrThrow("accommodation_id"));
            String senderName = cursor.getString(cursor.getColumnIndexOrThrow("sender_name"));
            String propertyName = cursor.getString(cursor.getColumnIndexOrThrow("property_name"));
            String message = cursor.getString(cursor.getColumnIndexOrThrow("message"));
            int isRead = cursor.getInt(cursor.getColumnIndexOrThrow("is_read"));

            View card = inflater.inflate(R.layout.item_enquiry_card, containerEnquiries, false);

            TextView tvSenderName = card.findViewById(R.id.tvSenderName);
            TextView tvUnreadBadge = card.findViewById(R.id.tvUnreadBadge);
            TextView tvPropertyName = card.findViewById(R.id.tvPropertyName);
            TextView tvEnquiryMessage = card.findViewById(R.id.tvEnquiryMessage);
            TextView tvSenderContact = card.findViewById(R.id.tvSenderContact);
            Button btnReplyEnquiry = card.findViewById(R.id.btnReplyEnquiry);
            Button btnCallStudent = card.findViewById(R.id.btnCallStudent);

            tvSenderName.setText(senderName != null && !senderName.isEmpty() ? senderName : "Student");
            tvUnreadBadge.setVisibility(isRead == 0 ? View.VISIBLE : View.GONE);
            tvPropertyName.setText("Property: " + (propertyName != null ? propertyName : "Accommodation"));
            tvEnquiryMessage.setText(message != null ? message : "");

            String studentEmail = "";
            String studentPhone = "";
            Cursor userCursor = database.getUserById(senderId);
            if (userCursor != null) {
                if (userCursor.moveToFirst()) {
                    int emailIdx = userCursor.getColumnIndex("email");
                    int phoneIdx = userCursor.getColumnIndex("phone");
                    if (emailIdx != -1 && !userCursor.isNull(emailIdx)) {
                        studentEmail = userCursor.getString(emailIdx);
                    }
                    if (phoneIdx != -1 && !userCursor.isNull(phoneIdx)) {
                        studentPhone = userCursor.getString(phoneIdx);
                    }
                }
                userCursor.close();
            }

            String contactLine = !studentPhone.isEmpty()
                    ? "Phone: " + studentPhone + (studentEmail.isEmpty() ? "" : " • " + studentEmail)
                    : (!studentEmail.isEmpty() ? "Email: " + studentEmail : "Direct in-app reply available");
            tvSenderContact.setText(contactLine);

            final String finalSenderName = senderName != null ? senderName : "Student";
            final String finalPropertyName = propertyName != null ? propertyName : "Accommodation";
            final String finalPhone = studentPhone;
            final String finalEmail = studentEmail;

            btnReplyEnquiry.setOnClickListener(v -> {
                Intent chatIntent = new Intent(NotificationsActivity.this, ChatActivity.class);
                chatIntent.putExtra("otherUserId", senderId);
                chatIntent.putExtra("accommodationId", accommodationId);
                chatIntent.putExtra("otherUserName", finalSenderName);
                chatIntent.putExtra("propertyName", finalPropertyName);
                chatIntent.putExtra("otherUserPhone", finalPhone);
                startActivity(chatIntent);
            });

            btnCallStudent.setOnClickListener(v ->
                    contactStudentExternally(finalSenderName, finalPropertyName, finalPhone, finalEmail)
            );

            containerEnquiries.addView(card);
        } while (cursor.moveToNext());

        cursor.close();
    }

    private void contactStudentExternally(String studentName, String propertyName, String phone, String email) {
        if (phone != null && !phone.trim().isEmpty()) {
            Intent dialIntent = new Intent(Intent.ACTION_DIAL, Uri.parse("tel:" + phone.trim()));
            startActivity(dialIntent);
        } else if (email != null && !email.trim().isEmpty()) {
            Intent emailIntent = new Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:" + email.trim()));
            emailIntent.putExtra(Intent.EXTRA_SUBJECT, "UniStay Enquiry: " + propertyName);
            emailIntent.putExtra(Intent.EXTRA_TEXT, "Hello " + studentName + ",\n\nThank you for your interest in " + propertyName + ".");
            startActivity(Intent.createChooser(emailIntent, "Contact Student via Email"));
        } else {
            Toast.makeText(this, "No phone or email found. Use Reply In App.", Toast.LENGTH_SHORT).show();
        }
    }

    private void loadNotifications() {
        containerNotifications.removeAllViews();
        Cursor cursor = database.getNotifications(currentUserId);

        if (cursor == null || !cursor.moveToFirst()) {
            if (cursor != null) {
                cursor.close();
            }
            tvNoNotifications.setVisibility(View.VISIBLE);
            return;
        }

        tvNoNotifications.setVisibility(View.GONE);
        LayoutInflater inflater = LayoutInflater.from(this);

        do {
            String title = cursor.getString(cursor.getColumnIndexOrThrow("title"));
            String message = cursor.getString(cursor.getColumnIndexOrThrow("message"));
            int isRead = cursor.getInt(cursor.getColumnIndexOrThrow("is_read"));

            View card = inflater.inflate(R.layout.item_enquiry_card, containerNotifications, false);

            TextView tvTitle = card.findViewById(R.id.tvSenderName);
            TextView tvUnreadBadge = card.findViewById(R.id.tvUnreadBadge);
            TextView tvSubtitle = card.findViewById(R.id.tvPropertyName);
            TextView tvBody = card.findViewById(R.id.tvEnquiryMessage);
            TextView tvFooter = card.findViewById(R.id.tvSenderContact);
            View actionRow = card.findViewById(R.id.layoutContactActions);

            tvTitle.setText(title != null ? title : "Notification");
            tvUnreadBadge.setVisibility(isRead == 0 ? View.VISIBLE : View.GONE);
            tvSubtitle.setVisibility(View.GONE);
            tvBody.setText(message != null ? message : "");
            tvFooter.setVisibility(View.GONE);
            actionRow.setVisibility(View.GONE);

            containerNotifications.addView(card);
        } while (cursor.moveToNext());

        cursor.close();
    }
}