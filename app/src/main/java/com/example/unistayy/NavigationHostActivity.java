package com.example.unistayy;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.navigation.NavigationView;

public abstract class NavigationHostActivity extends AppCompatActivity {

    protected DrawerLayout drawerLayout;
    protected NavigationView navigationView;
    protected BottomNavigationView bottomNavigationView;
    protected FrameLayout contentContainer;
    protected TextView tvTopBarTitle;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        super.setContentView(R.layout.activity_main_nav);

        drawerLayout = findViewById(R.id.drawerLayout);
        navigationView = findViewById(R.id.navigationView);
        bottomNavigationView = findViewById(R.id.bottomNavigationView);
        contentContainer = findViewById(R.id.contentContainer);
        tvTopBarTitle = findViewById(R.id.tvTopBarTitle);

        ImageButton btnMenu = findViewById(R.id.btnMenuDrawer);
        if (btnMenu != null && drawerLayout != null) {
            btnMenu.setOnClickListener(v -> drawerLayout.openDrawer(GravityCompat.START));
        }

        setupDrawerHeader();
        setupDrawerNavigation();
        setupBottomNavigation();
    }

    protected void setScreenContent(int layoutResId, String title, int selectedBottomItemId) {
        contentContainer.removeAllViews();
        getLayoutInflater().inflate(layoutResId, contentContainer, true);
        if (tvTopBarTitle != null && title != null) {
            tvTopBarTitle.setText(title);
        }
        if (bottomNavigationView != null && selectedBottomItemId != 0) {
            bottomNavigationView.setSelectedItemId(selectedBottomItemId);
        }
    }

    protected void refreshDrawerHeader() {
        setupDrawerHeader();
    }

    private void setupDrawerHeader() {
        if (navigationView == null) {
            return;
        }
        View headerView = navigationView.getHeaderView(0);
        if (headerView == null) {
            return;
        }
        TextView tvTitle = headerView.findViewById(R.id.tvNavHeaderTitle);
        TextView tvSubtitle = headerView.findViewById(R.id.tvNavHeaderSubtitle);

        String name = SessionManager.getName(this);
        String role = SessionManager.getRole(this);

        if (tvTitle != null) {
            tvTitle.setText(name);
        }
        if (tvSubtitle != null) {
            tvSubtitle.setText(role != null && !role.isEmpty() ? role + " • UniStay" : "UniStay");
        }
    }

    private void setupDrawerNavigation() {
        if (navigationView == null) {
            return;
        }
        navigationView.setNavigationItemSelectedListener(item -> {
            int id = item.getItemId();
            if (drawerLayout != null) {
                drawerLayout.closeDrawer(GravityCompat.START);
            }

            if (id == R.id.nav_drawer_dashboard) {
                onDrawerDashboardSelected();
                return true;
            } else if (id == R.id.nav_drawer_add_listing) {
                startActivity(new Intent(this, AddAccommodationActivity.class));
                return true;
            } else if (id == R.id.nav_drawer_notifications) {
                startActivity(new Intent(this, NotificationsActivity.class));
                return true;
            } else if (id == R.id.nav_drawer_profile) {
                startActivity(new Intent(this, LandlordProfileActivity.class));
                return true;
            } else if (id == R.id.nav_drawer_logout) {
                SessionManager.logout(this);
                Intent intent = new Intent(this, RoleSelectionActivity.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                startActivity(intent);
                finish();
                return true;
            }
            return false;
        });
    }

    private void setupBottomNavigation() {
        if (bottomNavigationView == null) {
            return;
        }
        bottomNavigationView.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_bottom_home) {
                onBottomHomeSelected();
                return true;
            } else if (id == R.id.nav_bottom_add) {
                startActivity(new Intent(this, AddAccommodationActivity.class));
                return true;
            } else if (id == R.id.nav_bottom_notifications) {
                startActivity(new Intent(this, NotificationsActivity.class));
                return true;
            } else if (id == R.id.nav_bottom_profile) {
                startActivity(new Intent(this, LandlordProfileActivity.class));
                return true;
            }
            return false;
        });
    }

    protected abstract void onDrawerDashboardSelected();

    protected abstract void onBottomHomeSelected();
}