package com.example.unistayy;

import android.app.Activity;
import android.os.Bundle;
import android.text.InputType;
import android.widget.EditText;
import android.widget.Button;
import android.widget.Toast;

public class RegisterActivity extends Activity {

    EditText etName, etStudentID, etEmail;
    EditText etPassword, etConfirmPassword;

    DatabaseHelper database;
    String registerRole;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        database = new DatabaseHelper(this);

        registerRole = getIntent().getStringExtra("USER_ROLE");
        if (registerRole == null) {
            registerRole = "Student";
        }

        etName = findViewById(R.id.etName);
        etStudentID = findViewById(R.id.etStudentID);
        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        etConfirmPassword = findViewById(R.id.etConfirmPassword);

        if ("Landlord".equals(registerRole)) {
            etStudentID.setHint("Phone Number");
            etStudentID.setInputType(InputType.TYPE_CLASS_PHONE);
        }

        Button btnRegister = findViewById(R.id.btnRegister);

        findViewById(R.id.tvBack).setOnClickListener(v -> finish());
        findViewById(R.id.tvLogin).setOnClickListener(v -> finish());

        btnRegister.setOnClickListener(v -> registerUser());
    }

    private void registerUser() {
        String name = etName.getText().toString().trim();
        String studentIdOrPhone = etStudentID.getText().toString().trim();
        String email = etEmail.getText().toString().trim();
        String password = etPassword.getText().toString();
        String confirm = etConfirmPassword.getText().toString();

        if (name.isEmpty() || studentIdOrPhone.isEmpty() ||
                email.isEmpty() || password.isEmpty() ||
                confirm.isEmpty()) {

            Toast.makeText(this,
                    "Please complete all fields",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            etEmail.setError("Invalid email");
            return;
        }

        if (password.length() < 8) {
            etPassword.setError("Password must contain at least 8 characters");
            return;
        }

        if (!password.equals(confirm)) {
            etConfirmPassword.setError("Passwords do not match");
            return;
        }

        boolean success;
        if ("Landlord".equals(registerRole)) {
            success = database.registerLandlord(name, studentIdOrPhone, email, password);
        } else {
            success = database.registerUser(name, studentIdOrPhone, email, password, "Student");
        }

        if (success) {
            Toast.makeText(this,
                    "Account created successfully. Please log in.",
                    Toast.LENGTH_LONG).show();
            finish();
        } else {
            Toast.makeText(this,
                    "Registration failed. This email may already exist.",
                    Toast.LENGTH_LONG).show();
        }
    }
}