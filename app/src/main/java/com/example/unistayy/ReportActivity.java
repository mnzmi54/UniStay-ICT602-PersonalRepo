package com.example.unistayy;

import android.app.Activity;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.ArrayAdapter;
import android.widget.Toast;

public class ReportActivity extends Activity {

    EditText etPropertyName, etReportDescription;
    Spinner spReportType;
    Button btnSubmit;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_report);

        etPropertyName = findViewById(R.id.etPropertyName);
        etReportDescription = findViewById(R.id.etReportDescription);
        spReportType = findViewById(R.id.spReportType);
        btnSubmit = findViewById(R.id.btnSubmit);

        String[] types = {
                "Select report type",
                "Incorrect information",
                "Property unavailable",
                "Suspicious listing",
                "Incorrect contact details",
                "Other"
        };

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                types
        );

        adapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
        );

        spReportType.setAdapter(adapter);

        findViewById(R.id.btnBack).setOnClickListener(v -> finish());

        btnSubmit.setOnClickListener(v -> submitReport());
    }

    private void submitReport() {

        String property = etPropertyName.getText().toString().trim();
        String description = etReportDescription.getText().toString().trim();
        String type = spReportType.getSelectedItem().toString();

        if (property.isEmpty() || description.isEmpty()
                || spReportType.getSelectedItemPosition() == 0) {

            Toast.makeText(this,
                    "Please complete all report fields",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        int userID = getSharedPreferences(
                "UniStaySession", MODE_PRIVATE
        ).getInt("user_id", -1);

        if (userID == -1) {
            Toast.makeText(this,
                    "Please log in again",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        DatabaseHelper database = new DatabaseHelper(this);

        boolean saved = database.addReport(
                userID,
                property,
                type,
                description
        );

        if (saved) {

            Toast.makeText(this,
                    "Report submitted successfully",
                    Toast.LENGTH_LONG).show();

            finish();

        } else {

            Toast.makeText(this,
                    "Unable to submit report",
                    Toast.LENGTH_SHORT).show();
        }
    }
}

