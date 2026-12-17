package com.example.unistayy;

import android.app.Activity;
import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import android.text.InputType;
import android.view.View;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

public class LoginActivity extends Activity {

    TextView tvPortal, tvRegister;
    TextView tvForgotPassword, tvBack;

    EditText etEmail, etPassword;
    CheckBox cbShowPassword;
    Button btnContinue;

    String selectedRole;
    DatabaseHelper database;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        database = new DatabaseHelper(this);

        // Get selected role
        selectedRole = getIntent().getStringExtra("USER_ROLE");

        if (selectedRole == null ||
                !"Landlord".equalsIgnoreCase(selectedRole)) {
            selectedRole = "Student";
        } else {
            selectedRole = "Landlord";
        }

        // Connect XML components
        tvPortal = findViewById(R.id.tvPortal);
        tvRegister = findViewById(R.id.tvRegister);
        tvForgotPassword = findViewById(R.id.tvForgotPassword);
        tvBack = findViewById(R.id.tvBack);

        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);

        cbShowPassword = findViewById(R.id.cbShowPassword);
        btnContinue = findViewById(R.id.btnContinue);

        // Display selected portal
        tvPortal.setText(selectedRole.toUpperCase() + " PORTAL");

        // Show register link
        tvRegister.setVisibility(View.VISIBLE);

        // Back button
        tvBack.setOnClickListener(v -> finish());

        // Show or hide password
        cbShowPassword.setOnCheckedChangeListener((buttonView, checked) -> {

            if (checked) {
                etPassword.setInputType(
                        InputType.TYPE_CLASS_TEXT |
                                InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD
                );
            } else {
                etPassword.setInputType(
                        InputType.TYPE_CLASS_TEXT |
                                InputType.TYPE_TEXT_VARIATION_PASSWORD
                );
            }

            etPassword.setSelection(etPassword.getText().length());
        });

        // Forgot password
        tvForgotPassword.setOnClickListener(v ->
                Toast.makeText(
                        this,
                        "Please check your registered email or create a new account.",
                        Toast.LENGTH_LONG
                ).show()
        );

        // Navigate to registration
        tvRegister.setOnClickListener(v -> {

            Intent intent = new Intent(
                    LoginActivity.this,
                    RegisterActivity.class
            );

            intent.putExtra("USER_ROLE", selectedRole);
            startActivity(intent);
        });

        // Login button
        btnContinue.setOnClickListener(v -> loginUser());
    }

    private void loginUser() {

        String email = etEmail.getText().toString().trim();
        String password = etPassword.getText().toString();

        // Validate email
        if (email.isEmpty()) {
            etEmail.setError("Enter your email");
            etEmail.requestFocus();
            return;
        }

        if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            etEmail.setError("Invalid email");
            etEmail.requestFocus();
            return;
        }

        // Validate password
        if (password.isEmpty()) {
            etPassword.setError("Enter your password");
            etPassword.requestFocus();
            return;
        }

        // Authenticate user
        boolean valid = database.authenticateUser(
                email,
                password,
                selectedRole
        );

        if (!valid) {
            Toast.makeText(
                    this,
                    "Incorrect email, password or account role",
                    Toast.LENGTH_LONG
            ).show();
            return;
        }

        // Retrieve user information
        Cursor cursor = database.getUser(email);

        int userID = -1;
        String name = "";

        if (cursor != null) {

            if (cursor.moveToFirst()) {
                userID = cursor.getInt(
                        cursor.getColumnIndexOrThrow("id")
                );

                name = cursor.getString(
                        cursor.getColumnIndexOrThrow("name")
                );
            }

            cursor.close();
        }

        if (userID == -1) {
            Toast.makeText(
                    this,
                    "Unable to load user profile",
                    Toast.LENGTH_LONG
            ).show();
            return;
        }

        // Save login session
        SessionManager.saveSession(
                this,
                userID,
                name,
                email.toLowerCase(),
                selectedRole
        );

        // Navigate according to user role
        Intent intent;

        if ("Student".equals(selectedRole)) {

            intent = new Intent(
                    LoginActivity.this,
                    HomeActivity.class
            );

        } else {

            intent = new Intent(
                    LoginActivity.this,
                    LandlordDashboardActivity.class
            );
        }

        startActivity(intent);
        finish();
    }
}
