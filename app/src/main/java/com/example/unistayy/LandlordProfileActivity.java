package com.example.unistayy;

import android.app.Activity;
import android.database.Cursor;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

public class LandlordProfileActivity extends Activity {

    private DatabaseHelper database;
    private int landlordId;
    private String landlordEmail = "";

    private TextView tvProfileDisplayName, tvProfileEmail;
    private TextView tvProfileRoleStatus, tvProfileListingSummary;

    private EditText etLandlordName, etLandlordContactPhone;
    private EditText etCurrentPassword, etNewPassword, etConfirmNewPassword;

    private Button btnBack, btnUpdateProfile, btnChangePassword;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_landlord_profile);

        database = new DatabaseHelper(this);
        landlordId = SessionManager.getUserID(this);

        if (landlordId == -1) {
            Toast.makeText(this, "Session expired. Please log in again.", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        tvProfileDisplayName = findViewById(R.id.tvProfileDisplayName);
        tvProfileEmail = findViewById(R.id.tvProfileEmail);
        tvProfileRoleStatus = findViewById(R.id.tvProfileRoleStatus);
        tvProfileListingSummary = findViewById(R.id.tvProfileListingSummary);

        etLandlordName = findViewById(R.id.etLandlordName);
        etLandlordContactPhone = findViewById(R.id.etLandlordContactPhone);

        etCurrentPassword = findViewById(R.id.etCurrentPassword);
        etNewPassword = findViewById(R.id.etNewPassword);
        etConfirmNewPassword = findViewById(R.id.etConfirmNewPassword);

        btnBack = findViewById(R.id.btnBack);
        btnUpdateProfile = findViewById(R.id.btnUpdateProfile);
        btnChangePassword = findViewById(R.id.btnChangePassword);

        loadProfileData();

        btnBack.setOnClickListener(v -> finish());
        btnUpdateProfile.setOnClickListener(v -> saveProfileChanges());
        btnChangePassword.setOnClickListener(v -> updatePassword());
    }

    private void loadProfileData() {
        Cursor cursor = database.getUserById(landlordId);
        if (cursor != null) {
            if (cursor.moveToFirst()) {
                String name = cursor.getString(cursor.getColumnIndexOrThrow("name"));
                landlordEmail = cursor.getString(cursor.getColumnIndexOrThrow("email"));
                String role = cursor.getString(cursor.getColumnIndexOrThrow("role"));

                String phone = "";
                int phoneIdx = cursor.getColumnIndex("phone");
                if (phoneIdx != -1 && !cursor.isNull(phoneIdx)) {
                    phone = cursor.getString(phoneIdx);
                }

                String status = "ACTIVE";
                int statusIdx = cursor.getColumnIndex("account_status");
                if (statusIdx != -1 && !cursor.isNull(statusIdx)) {
                    status = cursor.getString(statusIdx);
                }

                tvProfileDisplayName.setText(name);
                tvProfileEmail.setText(landlordEmail);
                tvProfileRoleStatus.setText("Role: " + role + " • Status: " + status);

                etLandlordName.setText(name);
                etLandlordContactPhone.setText(phone);
            }
            cursor.close();
        }

        int totalListings = database.getLandlordListingCount(landlordId);
        tvProfileListingSummary.setText(totalListings + (totalListings == 1 ? " Listing" : " Listings"));
    }

    private void saveProfileChanges() {
        String updatedName = etLandlordName.getText().toString().trim();
        String updatedPhone = etLandlordContactPhone.getText().toString().trim();

        if (updatedName.isEmpty()) {
            etLandlordName.setError("Name is required");
            etLandlordName.requestFocus();
            return;
        }

        if (updatedPhone.isEmpty()) {
            etLandlordContactPhone.setError("Contact phone number is required");
            etLandlordContactPhone.requestFocus();
            return;
        }

        boolean updated = database.updateLandlordProfile(landlordId, updatedName, updatedPhone);
        if (updated) {
            SessionManager.saveSession(this, landlordId, updatedName, landlordEmail, "Landlord");
            tvProfileDisplayName.setText(updatedName);
            Toast.makeText(this, "Profile and contact details updated.", Toast.LENGTH_SHORT).show();
        } else {
            Toast.makeText(this, "Failed to update profile.", Toast.LENGTH_SHORT).show();
        }
    }

    private void updatePassword() {
        String currentPass = etCurrentPassword.getText().toString();
        String newPass = etNewPassword.getText().toString();
        String confirmPass = etConfirmNewPassword.getText().toString();

        if (currentPass.isEmpty()) {
            etCurrentPassword.setError("Enter your current password");
            etCurrentPassword.requestFocus();
            return;
        }

        if (newPass.length() < 8) {
            etNewPassword.setError("New password must be at least 8 characters");
            etNewPassword.requestFocus();
            return;
        }

        if (!newPass.equals(confirmPass)) {
            etConfirmNewPassword.setError("Passwords do not match");
            etConfirmNewPassword.requestFocus();
            return;
        }

        if (newPass.equals(currentPass)) {
            etNewPassword.setError("New password must be different from current password");
            etNewPassword.requestFocus();
            return;
        }

        boolean currentValid = database.authenticateUser(landlordEmail, currentPass, "Landlord");
        if (!currentValid) {
            etCurrentPassword.setError("Current password is incorrect");
            etCurrentPassword.requestFocus();
            return;
        }

        boolean changed = database.updateUserPassword(landlordId, newPass);
        if (changed) {
            etCurrentPassword.setText("");
            etNewPassword.setText("");
            etConfirmNewPassword.setText("");
            Toast.makeText(this, "Password changed successfully.", Toast.LENGTH_SHORT).show();
        } else {
            Toast.makeText(this, "Failed to change password.", Toast.LENGTH_SHORT).show();
        }
    }
}