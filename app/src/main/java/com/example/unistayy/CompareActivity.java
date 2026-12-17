
package com.example.unistayy;

import android.app.Activity;
import android.os.Bundle;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import java.util.ArrayList;
import java.util.Set;

public class CompareActivity extends Activity {

    LinearLayout container;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_compare);

        container = findViewById(R.id.compareContainer);

        findViewById(R.id.btnBack).setOnClickListener(v -> finish());

        findViewById(R.id.btnClear).setOnClickListener(v -> {
            CompareManager.clear(this);
            displayComparison();
        });

        displayComparison();
    }

    private void displayComparison() {

        container.removeAllViews();

        Set<String> ids = CompareManager.getItems(this);

        ArrayList<Accommodation> listings =
                AccommodationData.getListings();

        for (Accommodation item : listings) {

            if (!ids.contains(String.valueOf(item.id))) {
                continue;
            }

            addRow(item.name, "Accommodation");
            addRow("RM " + item.price + " / month", "Rental Price");
            addRow(item.location, "Location");
            addRow(item.roomType, "Room Type");
            addRow(item.facilities, "Facilities");
            addRow(item.availability, "Availability");

            TextView separator = new TextView(this);
            separator.setText("────────────────────────");
            container.addView(separator);
        }

        if (ids.isEmpty()) {
            addRow("No properties selected for comparison.",
                    "Comparison");
        }
    }

    private void addRow(String value, String label) {

        TextView text = new TextView(this);

        text.setText(label + "\n" + value);
        text.setTextSize(14);
        text.setPadding(15, 15, 15, 15);
        text.setTextColor(
                android.graphics.Color.rgb(23, 43, 69)
        );
        text.setBackgroundColor(
                android.graphics.Color.WHITE
        );

        container.addView(text);
    }
}

