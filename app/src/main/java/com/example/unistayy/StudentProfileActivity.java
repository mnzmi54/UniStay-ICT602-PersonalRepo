package com.example.unistayy;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Bundle;
import android.text.InputType;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import android.database.Cursor;

public class StudentProfileActivity extends Activity {

    private static final int PICK_IMAGE_REQUEST = 100;

    private DatabaseHelper database;
    private SharedPreferences preferences;

    private TextView tvName, tvEmail, tvPhone, tvInitial;
    private ImageView ivProfilePicture;

    private int studentId;
    private String studentEmail = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_student_profile);

        database = new DatabaseHelper(this);

        preferences = getSharedPreferences(
                "UniStaySession",
                MODE_PRIVATE
        );

        studentId = SessionManager.getUserID(this);

        // Connect XML views
        tvName = findViewById(R.id.tvProfileName);
        tvEmail = findViewById(R.id.tvProfileEmail);
        tvPhone = findViewById(R.id.tvProfilePhone);
        tvInitial = findViewById(R.id.tvProfileInitial);
        ivProfilePicture = findViewById(R.id.ivProfilePicture);

        Button btnEditProfile = findViewById(R.id.btnEditProfile);
        Button btnUploadPhoto = findViewById(R.id.btnUploadPhoto);
        Button btnNotifications = findViewById(R.id.btnNotifications);
        Button btnChangePassword = findViewById(R.id.btnChangePassword);
        Button btnLogout = findViewById(R.id.btnLogout);

        // Load student information
        loadProfile();

        // Back button
        findViewById(R.id.btnBack).setOnClickListener(v -> finish());

        // Upload profile picture
        btnUploadPhoto.setOnClickListener(v -> openImagePicker());

        // Edit profile
        btnEditProfile.setOnClickListener(v -> showEditProfileDialog());

        // Notifications
        btnNotifications.setOnClickListener(v -> {
            Intent intent = new Intent(
                    StudentProfileActivity.this,
                    NotificationsActivity.class
            );
            startActivity(intent);
        });

        // Change password
        btnChangePassword.setOnClickListener(v -> showChangePasswordDialog());

        // Logout
        btnLogout.setOnClickListener(v -> showLogoutDialog());
    }

    // ==========================================
    // LOAD STUDENT PROFILE
    // ==========================================

    private void loadProfile() {

        if (studentId <= 0) {
            Toast.makeText(this,
                    "Student session not found. Please log in again.",
                    Toast.LENGTH_LONG).show();
            return;
        }

        Cursor cursor = database.getUserById(studentId);

        if (cursor != null) {

            if (cursor.moveToFirst()) {

                int nameIndex = cursor.getColumnIndex("name");
                int emailIndex = cursor.getColumnIndex("email");
                int phoneIndex = cursor.getColumnIndex("phone");

                String name = nameIndex >= 0
                        ? cursor.getString(nameIndex) : "Student";

                String email = emailIndex >= 0
                        ? cursor.getString(emailIndex) : "";

                String phone = phoneIndex >= 0
                        ? cursor.getString(phoneIndex) : "";

                if (name == null || name.trim().isEmpty()) {
                    name = "Student";
                }

                if (phone == null || phone.trim().isEmpty()) {
                    phone = "Phone number not added";
                }

                tvName.setText(name);
                tvEmail.setText(email);
                tvPhone.setText(phone);

                studentEmail = email;

                // Display first letter as default profile image
                tvInitial.setText(
                        name.trim().substring(0, 1).toUpperCase()
                );

                // Keep session information updated
                preferences.edit()
                        .putString("name", name)
                        .putString("email", email)
                        .apply();
            }

            cursor.close();
        }

        // Load saved profile picture
        loadProfilePicture();
    }

    // ==========================================
    // PROFILE PICTURE
    // ==========================================

    private void openImagePicker() {

        Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
        intent.setType("image/*");
        intent.addCategory(Intent.CATEGORY_OPENABLE);

        intent.addFlags(
                Intent.FLAG_GRANT_READ_URI_PERMISSION |
                        Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION
        );

        startActivityForResult(intent, PICK_IMAGE_REQUEST);
    }

    @Override
    protected void onActivityResult(
            int requestCode,
            int resultCode,
            Intent data
    ) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == PICK_IMAGE_REQUEST &&
                resultCode == RESULT_OK &&
                data != null &&
                data.getData() != null) {

            Uri imageUri = data.getData();

            try {

                final int takeFlags = data.getFlags()
                        & Intent.FLAG_GRANT_READ_URI_PERMISSION;

                getContentResolver().takePersistableUriPermission(
                        imageUri,
                        takeFlags
                );

                // Save image URI
                preferences.edit()
                        .putString("profileImage", imageUri.toString())
                        .apply();

                // Display selected picture
                loadProfilePicture();

                Toast.makeText(this,
                        "Profile picture updated successfully",
                        Toast.LENGTH_SHORT).show();

            } catch (Exception e) {

                Toast.makeText(this,
                        "Unable to load profile picture",
                        Toast.LENGTH_SHORT).show();

                e.printStackTrace();
            }
        }
    }

    private void loadProfilePicture() {

        String savedImage = preferences.getString(
                "profileImage",
                null
        );

        if (savedImage != null && !savedImage.isEmpty()) {

            try {
                ivProfilePicture.setImageURI(Uri.parse(savedImage));

                ivProfilePicture.setVisibility(View.VISIBLE);
                tvInitial.setVisibility(View.GONE);

            } catch (Exception e) {

                ivProfilePicture.setVisibility(View.GONE);
                tvInitial.setVisibility(View.VISIBLE);
            }

        } else {

            ivProfilePicture.setVisibility(View.GONE);
            tvInitial.setVisibility(View.VISIBLE);
        }
    }

    // ==========================================
    // EDIT PROFILE
    // ==========================================

    private void showEditProfileDialog() {

        EditText etName = new EditText(this);
        etName.setHint("Enter your name");
        etName.setSingleLine(true);
        etName.setText(tvName.getText().toString());

        EditText etPhone = new EditText(this);
        etPhone.setHint("Enter your phone number");
        etPhone.setSingleLine(true);
        etPhone.setInputType(InputType.TYPE_CLASS_PHONE);

        String currentPhone = tvPhone.getText().toString();

        if (currentPhone.equals("Phone number not added")) {
            currentPhone = "";
        }

        etPhone.setText(currentPhone);

        android.widget.LinearLayout layout =
                new android.widget.LinearLayout(this);

        layout.setOrientation(
                android.widget.LinearLayout.VERTICAL
        );

        layout.setPadding(50, 20, 50, 10);

        layout.addView(etName);
        layout.addView(etPhone);

        new AlertDialog.Builder(this)
                .setTitle("Edit Profile")
                .setView(layout)
                .setNegativeButton("Cancel", null)
                .setPositiveButton("Save", (dialog, which) -> {

                    String name = etName.getText().toString().trim();
                    String phone = etPhone.getText().toString().trim();

                    if (name.isEmpty()) {
                        Toast.makeText(this,
                                "Name cannot be empty",
                                Toast.LENGTH_SHORT).show();
                        return;
                    }

                    if (!phone.isEmpty() &&
                            !phone.matches("[0-9+() -]{8,20}")) {

                        Toast.makeText(this,
                                "Please enter a valid phone number",
                                Toast.LENGTH_SHORT).show();
                        return;
                    }

                    boolean updated =
                            database.updateLandlordProfile(
                                    studentId,
                                    name,
                                    phone
                            );

                    if (updated) {

                        Toast.makeText(this,
                                "Profile updated successfully",
                                Toast.LENGTH_SHORT).show();

                        loadProfile();

                    } else {

                        Toast.makeText(this,
                                "Failed to update profile",
                                Toast.LENGTH_SHORT).show();
                    }
                })
                .show();
    }

    // ==========================================
    // CHANGE PASSWORD
    // ==========================================

    private void showChangePasswordDialog() {

        EditText etCurrentPassword = new EditText(this);
        etCurrentPassword.setHint("Current password");
        etCurrentPassword.setInputType(
                InputType.TYPE_CLASS_TEXT |
                        InputType.TYPE_TEXT_VARIATION_PASSWORD
        );

        EditText etNewPassword = new EditText(this);
        etNewPassword.setHint("New password");
        etNewPassword.setInputType(
                InputType.TYPE_CLASS_TEXT |
                        InputType.TYPE_TEXT_VARIATION_PASSWORD
        );

        EditText etConfirmPassword = new EditText(this);
        etConfirmPassword.setHint("Confirm new password");
        etConfirmPassword.setInputType(
                InputType.TYPE_CLASS_TEXT |
                        InputType.TYPE_TEXT_VARIATION_PASSWORD
        );

        android.widget.LinearLayout layout =
                new android.widget.LinearLayout(this);

        layout.setOrientation(
                android.widget.LinearLayout.VERTICAL
        );

        layout.setPadding(50, 20, 50, 10);

        layout.addView(etCurrentPassword);
        layout.addView(etNewPassword);
        layout.addView(etConfirmPassword);

        new AlertDialog.Builder(this)
                .setTitle("Change Password")
                .setView(layout)
                .setNegativeButton("Cancel", null)
                .setPositiveButton("Update", (dialog, which) -> {

                    String currentPassword =
                            etCurrentPassword.getText().toString();

                    String newPassword =
                            etNewPassword.getText().toString();

                    String confirmPassword =
                            etConfirmPassword.getText().toString();

                    if (currentPassword.isEmpty() ||
                            newPassword.isEmpty() ||
                            confirmPassword.isEmpty()) {

                        Toast.makeText(this,
                                "Please fill in all fields",
                                Toast.LENGTH_SHORT).show();
                        return;
                    }

                    if (newPassword.length() < 8) {

                        Toast.makeText(this,
                                "New password must contain at least 8 characters",
                                Toast.LENGTH_LONG).show();
                        return;
                    }

                    if (!newPassword.equals(confirmPassword)) {

                        Toast.makeText(this,
                                "New passwords do not match",
                                Toast.LENGTH_SHORT).show();
                        return;
                    }

                    // Verify current password
                    boolean authenticated =
                            database.authenticateUser(
                                    studentEmail,
                                    currentPassword,
                                    "Student"
                            );

                    if (!authenticated) {

                        Toast.makeText(this,
                                "Current password is incorrect",
                                Toast.LENGTH_SHORT).show();
                        return;
                    }

                    // Update password
                    boolean updated =
                            database.updateUserPassword(
                                    studentId,
                                    newPassword
                            );

                    if (updated) {

                        Toast.makeText(this,
                                "Password changed successfully",
                                Toast.LENGTH_SHORT).show();

                    } else {

                        Toast.makeText(this,
                                "Failed to change password",
                                Toast.LENGTH_SHORT).show();
                    }
                })
                .show();
    }

    // ==========================================
    // LOGOUT
    // ==========================================

    private void showLogoutDialog() {

        new AlertDialog.Builder(this)
                .setTitle("Log Out")
                .setMessage("Are you sure you want to log out?")
                .setNegativeButton("Cancel", null)
                .setPositiveButton("Log Out", (dialog, which) -> {

                    preferences.edit().clear().apply();

                    Intent intent = new Intent(
                            StudentProfileActivity.this,
                            RoleSelectionActivity.class
                    );

                    intent.setFlags(
                            Intent.FLAG_ACTIVITY_NEW_TASK |
                                    Intent.FLAG_ACTIVITY_CLEAR_TASK
                    );

                    startActivity(intent);
                    finish();
                })
                .show();
    }

    // ==========================================
    // REFRESH PROFILE
    // ==========================================

    @Override
    protected void onResume() {
        super.onResume();

        if (database != null && tvName != null) {
            loadProfile();
        }
    }
}




