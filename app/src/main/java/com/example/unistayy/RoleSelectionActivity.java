package com.example.unistayy;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.widget.LinearLayout;

public class RoleSelectionActivity extends Activity {

    LinearLayout btnStudent, btnLandlord;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_role_selection);

        btnStudent = findViewById(R.id.btnStudent);
        btnLandlord = findViewById(R.id.btnLandlord);

        btnStudent.setOnClickListener(v -> openLogin("Student"));
        btnLandlord.setOnClickListener(v -> openLogin("Landlord"));
    }

    private void openLogin(String role) {
        Intent intent = new Intent(
                RoleSelectionActivity.this,
                LoginActivity.class
        );

        intent.putExtra("USER_ROLE", role);
        startActivity(intent);
    }
}
