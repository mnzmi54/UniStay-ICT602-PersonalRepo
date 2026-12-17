package com.example.unistayy;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

public class LandlordDashboardActivity extends NavigationHostActivity {

    private static final String TAG = "LandlordDashboard";

    private DatabaseHelper database;
    private int landlordId = -1;

    private TextView tvWelcome;
    private TextView tvTotalListings;
    private TextView tvAvailableListings;
    private TextView tvTotalEnquiries;

    private Button btnAddListing;
    private Button btnManageListings;
    private Button btnViewEnquiries;
    private Button btnProfile;
    private Button btnLogout;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        landlordId = SessionManager.getUserID(this);
        String role = SessionManager.getRole(this);

        if (landlordId == -1 || !"Landlord".equalsIgnoreCase(role)) {
            Intent intent = new Intent(this, LoginActivity.class);
            intent.putExtra("USER_ROLE", "Landlord");
            startActivity(intent);
            finish();
            return;
        }

        try {
            setScreenContent(
                    R.layout.activity_landlord_dashboard,
                    "Landlord Dashboard",
                    R.id.nav_bottom_home
            );

            database = new DatabaseHelper(this);

            tvWelcome = findViewById(R.id.tvWelcome);
            tvTotalListings = findViewById(R.id.tvTotalListings);
            tvAvailableListings = findViewById(R.id.tvAvailableListings);
            tvTotalEnquiries = findViewById(R.id.tvTotalEnquiries);

            btnAddListing = findViewById(R.id.btnAddListing);
            btnManageListings = findViewById(R.id.btnManageListings);
            btnViewEnquiries = findViewById(R.id.btnViewEnquiries);
            btnProfile = findViewById(R.id.btnProfile);
            btnLogout = findViewById(R.id.btnLogout);

            String name = SessionManager.getName(this);
            if (tvWelcome != null) {
                tvWelcome.setText("Welcome, " + name);
            }

            if (btnAddListing != null) {
                btnAddListing.setOnClickListener(v ->
                        startActivity(new Intent(this, AddAccommodationActivity.class)));
            }

            if (btnManageListings != null) {
                btnManageListings.setOnClickListener(v ->
                        startActivity(new Intent(this, LandlordListingsActivity.class)));
            }

            if (btnViewEnquiries != null) {
                btnViewEnquiries.setOnClickListener(v ->
                        startActivity(new Intent(this, NotificationsActivity.class)));
            }

            if (btnProfile != null) {
                btnProfile.setOnClickListener(v ->
                        startActivity(new Intent(this, LandlordProfileActivity.class)));
            }

            if (btnLogout != null) {
                btnLogout.setOnClickListener(v -> {
                    SessionManager.logout(this);
                    Intent intent = new Intent(this, RoleSelectionActivity.class);
                    intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                    startActivity(intent);
                    finish();
                });
            }

            refreshStats();
        } catch (Exception e) {
            Log.e(TAG, "Error initializing LandlordDashboardActivity", e);
            Toast.makeText(this, "Dashboard error: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (database != null && landlordId != -1) {
            refreshDrawerHeader();
            refreshStats();
            if (bottomNavigationView != null) {
                bottomNavigationView.setSelectedItemId(R.id.nav_bottom_home);
            }
        }
    }

    private void refreshStats() {
        if (database == null || landlordId == -1) {
            return;
        }
        int total = database.getLandlordListingCount(landlordId);
        int available = database.getLandlordAvailableCount(landlordId);
        int enquiries = database.getUnreadMessageCount(landlordId);

        if (tvTotalListings != null) {
            tvTotalListings.setText(String.valueOf(total));
        }
        if (tvAvailableListings != null) {
            tvAvailableListings.setText(String.valueOf(available));
        }
        if (tvTotalEnquiries != null) {
            tvTotalEnquiries.setText(String.valueOf(enquiries));
        }
    }

    @Override
    protected void onDrawerDashboardSelected() {
        refreshStats();
    }

    @Override
    protected void onBottomHomeSelected() {
        refreshStats();
    }
}