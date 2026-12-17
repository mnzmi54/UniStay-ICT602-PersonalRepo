package com.example.unistayy;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import java.io.File;
import java.util.ArrayList;
import java.util.Locale;

public class HomeActivity extends Activity {

    EditText etSearch;
    LinearLayout listingContainer;

    Button btnFilter;
    ImageButton btnNotifications;

    TextView tvCategoryAll;
    TextView tvCategorySingle;
    TextView tvCategoryShared;
    TextView tvCategoryApartment;

    // Sidebar views
    LinearLayout sideDrawer;
    View drawerOverlay;

    ArrayList<Accommodation> allListings;
    ArrayList<Accommodation> filteredListings;

    String selectedRoomType = "All";

    int minimumPrice = 0;
    int maximumPrice = 10000;

    final int NAVY = Color.rgb(8, 45, 97);
    final int DARK_TEXT = Color.rgb(23, 43, 69);
    final int GREY_TEXT = Color.rgb(135, 147, 163);
    final int LIGHT_GREY = Color.rgb(232, 237, 243);

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Check student login session
        if (!SessionManager.isLoggedIn(this)
                || !"Student".equals(SessionManager.getRole(this))) {

            Intent intent = new Intent(
                    this,
                    RoleSelectionActivity.class
            );

            intent.setFlags(
                    Intent.FLAG_ACTIVITY_NEW_TASK |
                            Intent.FLAG_ACTIVITY_CLEAR_TASK
            );

            startActivity(intent);
            finish();
            return;
        }

        setContentView(R.layout.activity_home);

        // ==========================================
        // STUDENT INFORMATION
        // ==========================================

        TextView tvWelcomeName = findViewById(R.id.tvWelcomeName);

        SharedPreferences preferences =
                getSharedPreferences("UniStaySession", MODE_PRIVATE);

        String userName = preferences.getString("name", "User");

        tvWelcomeName.setText(userName);

        // ==========================================
        // CONNECT XML VIEWS
        // ==========================================

        etSearch = findViewById(R.id.etSearch);
        listingContainer = findViewById(R.id.listingContainer);

        btnFilter = findViewById(R.id.btnFilter);
        btnNotifications = findViewById(R.id.btnNotifications);

        tvCategoryAll = findViewById(R.id.tvCategoryAll);
        tvCategorySingle = findViewById(R.id.tvCategorySingle);
        tvCategoryShared = findViewById(R.id.tvCategoryShared);
        tvCategoryApartment = findViewById(R.id.tvCategoryApartment);

        // Sidebar
        sideDrawer = findViewById(R.id.sideDrawer);
        drawerOverlay = findViewById(R.id.drawerOverlay);

        // Request notification permission
        NotificationHelper.requestPermissionIfNeeded(this);

        // ==========================================
        // INITIALISE LISTS
        // ==========================================

        allListings = new ArrayList<>();
        filteredListings = new ArrayList<>();

        // ==========================================
        // SETUP FUNCTIONS
        // ==========================================

        setupCategoryButtons();
        setupNotificationButton();
        setupSearch();
        setupSideNavigation();

        btnFilter.setOnClickListener(v -> showFilterDialog());

        // Load accommodation
        loadApprovedListings();

        // Update notification count
        updateNotificationBadge();
    }

    // ==========================================
    // SIDE NAVIGATION DRAWER
    // ==========================================

    private void setupSideNavigation() {

        TextView tvDrawerName = findViewById(R.id.tvDrawerName);

        // Get logged-in student name
        String name = getSharedPreferences(
                "UniStaySession", MODE_PRIVATE
        ).getString("name", "Student");

        tvDrawerName.setText("Welcome, " + name);

        // Open sidebar
        findViewById(R.id.btnMenu).setOnClickListener(v -> {
            openDrawer();
        });

        // Close sidebar when tapping outside
        drawerOverlay.setOnClickListener(v -> {
            closeDrawer();
        });

        // Home
        findViewById(R.id.drawerHome).setOnClickListener(v -> {
            closeDrawer();
        });

        // Favourites
        findViewById(R.id.drawerFavourites).setOnClickListener(v -> {

            closeDrawer();

            startActivity(new Intent(
                    HomeActivity.this,
                    FavouritesActivity.class
            ));
        });

        // Notifications
        findViewById(R.id.drawerNotifications).setOnClickListener(v -> {

            closeDrawer();

            startActivity(new Intent(
                    HomeActivity.this,
                    NotificationsActivity.class
            ));
        });

        // Profile
        findViewById(R.id.drawerProfile).setOnClickListener(v -> {

            closeDrawer();

            startActivity(new Intent(
                    HomeActivity.this,
                    StudentProfileActivity.class
            ));
        });

        // Logout
        findViewById(R.id.drawerLogout).setOnClickListener(v -> {

            closeDrawer();

            showLogoutConfirmation();
        });
    }

    // Open drawer
    private void openDrawer() {

        sideDrawer.setVisibility(View.VISIBLE);
        drawerOverlay.setVisibility(View.VISIBLE);
    }

    // Close drawer
    private void closeDrawer() {

        sideDrawer.setVisibility(View.GONE);
        drawerOverlay.setVisibility(View.GONE);
    }

    // Logout confirmation
    private void showLogoutConfirmation() {

        new AlertDialog.Builder(this)
                .setTitle("Log Out")
                .setMessage("Are you sure you want to log out?")
                .setNegativeButton("Cancel", null)
                .setPositiveButton("Log Out", (dialog, which) -> {

                    getSharedPreferences(
                            "UniStaySession", MODE_PRIVATE
                    ).edit().clear().apply();

                    Intent intent = new Intent(
                            HomeActivity.this,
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
    // CATEGORY BUTTONS
    // ==========================================

    private void setupCategoryButtons() {

        tvCategoryAll.setOnClickListener(v ->
                selectCategory("All"));

        tvCategorySingle.setOnClickListener(v ->
                selectCategory("Single Room"));

        tvCategoryShared.setOnClickListener(v ->
                selectCategory("Shared Room"));

        tvCategoryApartment.setOnClickListener(v ->
                selectCategory("Apartment"));

        updateCategoryStyle();
    }

    private void selectCategory(String category) {

        selectedRoomType = category;

        updateCategoryStyle();
        displayListings();
    }

    private void updateCategoryStyle() {

        TextView[] categories = {
                tvCategoryAll,
                tvCategorySingle,
                tvCategoryShared,
                tvCategoryApartment
        };

        String[] names = {
                "All",
                "Single Room",
                "Shared Room",
                "Apartment"
        };

        for (int i = 0; i < categories.length; i++) {

            if (categories[i] == null) {
                continue;
            }

            if (selectedRoomType.equals(names[i])) {

                categories[i].setBackgroundResource(
                        R.drawable.category_selected
                );

                categories[i].setTextColor(Color.WHITE);
                categories[i].setTypeface(null, Typeface.BOLD);

            } else {

                categories[i].setBackgroundResource(
                        R.drawable.category_unselected
                );

                categories[i].setTextColor(NAVY);
                categories[i].setTypeface(null, Typeface.NORMAL);
            }
        }
    }

    private boolean matchesRoomType(String roomType) {

        if (selectedRoomType.equals("All")) {
            return true;
        }

        if (roomType == null) {
            return false;
        }

        String actual = roomType.trim().toLowerCase(Locale.ROOT);
        String selected = selectedRoomType.toLowerCase(Locale.ROOT);

        if (selected.equals("apartment")) {
            return actual.contains("apartment");
        }

        if (selected.equals("single room")) {
            return actual.contains("single");
        }

        if (selected.equals("shared room")) {
            return actual.contains("shared");
        }

        return actual.equals(selected);
    }

    // ==========================================
    // NOTIFICATIONS
    // ==========================================

    private void setupNotificationButton() {

        if (btnNotifications != null) {

            btnNotifications.setOnClickListener(v -> {

                Intent intent = new Intent(
                        HomeActivity.this,
                        NotificationsActivity.class
                );

                startActivity(intent);
            });
        }
    }

    private void updateNotificationBadge() {

        if (btnNotifications == null) {
            return;
        }

        int studentId = SessionManager.getUserID(this);

        if (studentId == -1) {
            btnNotifications.setContentDescription("Notifications");
            return;
        }

        DatabaseHelper database = new DatabaseHelper(this);

        int unread = database.getUnreadNotificationCount(studentId)
                + database.getUnreadMessageCount(studentId);

        btnNotifications.setContentDescription(
                unread > 0
                        ? "Notifications, " + unread + " unread"
                        : "Notifications"
        );
    }

    // ==========================================
    // SEARCH
    // ==========================================

    private void setupSearch() {

        etSearch.addTextChangedListener(
                new android.text.TextWatcher() {

                    @Override
                    public void beforeTextChanged(
                            CharSequence s,
                            int start,
                            int count,
                            int after) {
                    }

                    @Override
                    public void onTextChanged(
                            CharSequence s,
                            int start,
                            int before,
                            int count) {

                        displayListings();
                    }

                    @Override
                    public void afterTextChanged(
                            android.text.Editable s) {
                    }
                }
        );
    }

    // ==========================================
    // BACK BUTTON
    // ==========================================

    @Override
    public void onBackPressed() {

        if (sideDrawer != null
                && sideDrawer.getVisibility() == View.VISIBLE) {

            closeDrawer();

        } else {

            super.onBackPressed();
        }
    }

    // ==========================================
    // ACTIVITY RESUME
    // ==========================================

    @Override
    protected void onResume() {
        super.onResume();

        if (allListings != null && listingContainer != null) {
            loadApprovedListings();
        }

        updateNotificationBadge();
    }

    // ==========================================
    // DISPLAY AND FILTER LISTINGS
    // ==========================================

    private void displayListings() {

        if (listingContainer == null
                || allListings == null
                || filteredListings == null) {
            return;
        }

        listingContainer.removeAllViews();
        filteredListings.clear();

        String keyword = etSearch.getText()
                .toString()
                .trim()
                .toLowerCase(Locale.ROOT);

        for (Accommodation item : allListings) {

            String name = item.name == null
                    ? "" : item.name.toLowerCase(Locale.ROOT);

            String location = item.location == null
                    ? "" : item.location.toLowerCase(Locale.ROOT);

            String roomType = item.roomType == null
                    ? "" : item.roomType.toLowerCase(Locale.ROOT);

            boolean matchesSearch =
                    name.contains(keyword)
                            || location.contains(keyword)
                            || roomType.contains(keyword);

            boolean matchesPrice =
                    item.price >= minimumPrice
                            && item.price <= maximumPrice;

            boolean matchesCategory =
                    matchesRoomType(item.roomType);

            if (matchesSearch && matchesPrice && matchesCategory) {
                filteredListings.add(item);
            }
        }

        // Result count
        TextView resultCount = new TextView(this);

        resultCount.setText(
                filteredListings.size() + " accommodation(s) found"
        );

        resultCount.setTextColor(GREY_TEXT);
        resultCount.setTextSize(13);
        resultCount.setPadding(0, 0, 0, 12);

        listingContainer.addView(resultCount);

        // Empty result
        if (filteredListings.isEmpty()) {

            TextView empty = new TextView(this);

            empty.setText(
                    "No accommodation found. Try another category or search."
            );

            empty.setTextColor(GREY_TEXT);
            empty.setTextSize(14);
            empty.setPadding(10, 25, 10, 25);

            listingContainer.addView(empty);
            return;
        }

        // Display accommodation cards
        for (Accommodation item : filteredListings) {
            listingContainer.addView(createPropertyCard(item));
        }
    }

    // ==========================================
    // PROPERTY CARD WITH IMAGE
    // ==========================================

    private View createPropertyCard(Accommodation item) {

        LinearLayout card = new LinearLayout(this);

        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(12, 12, 12, 16);

        GradientDrawable background = new GradientDrawable();

        background.setColor(Color.WHITE);
        background.setCornerRadius(20);
        background.setStroke(1, LIGHT_GREY);

        card.setBackground(background);
        card.setElevation(3);

        LinearLayout.LayoutParams cardParams =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                );

        cardParams.setMargins(0, 0, 0, 16);
        card.setLayoutParams(cardParams);

        // ACCOMMODATION IMAGE
        ImageView photo = new ImageView(this);

        photo.setLayoutParams(
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        dpToPx(185)
                )
        );

        photo.setScaleType(ImageView.ScaleType.CENTER_CROP);
        photo.setBackgroundColor(LIGHT_GREY);
        photo.setClipToOutline(true);
        photo.setContentDescription("Accommodation photo");

        boolean imageLoaded = false;

        if (item.imagePath != null
                && !item.imagePath.trim().isEmpty()) {

            try {

                File imageFile = new File(item.imagePath);

                if (imageFile.exists()) {

                    photo.setImageBitmap(
                            BitmapFactory.decodeFile(
                                    imageFile.getAbsolutePath()
                            )
                    );

                    imageLoaded = true;
                }

            } catch (Exception e) {
                e.printStackTrace();
            }
        }

        if (!imageLoaded) {
            photo.setImageResource(
                    android.R.drawable.ic_menu_gallery
            );

            photo.setScaleType(ImageView.ScaleType.CENTER_INSIDE);
        }

        card.addView(photo);

        // PROPERTY NAME
        TextView name = new TextView(this);

        name.setText(item.name);
        name.setTextSize(18);
        name.setTypeface(null, Typeface.BOLD);
        name.setTextColor(DARK_TEXT);
        name.setPadding(0, 12, 0, 0);

        // LOCATION
        TextView location = new TextView(this);

        location.setText("Location: " + item.location);
        location.setTextSize(13);
        location.setTextColor(GREY_TEXT);
        location.setPadding(0, 7, 0, 5);

        // ROOM TYPE
        TextView type = new TextView(this);

        type.setText("Room type: " + item.roomType);
        type.setTextSize(13);
        type.setTextColor(DARK_TEXT);

        // AVAILABILITY
        TextView availability = new TextView(this);

        availability.setText("Status: " + item.availability);
        availability.setTextSize(12);
        availability.setTextColor(Color.rgb(35, 130, 75));
        availability.setPadding(0, 8, 0, 0);

        // PRICE
        TextView price = new TextView(this);

        price.setText("RM " + item.price + " / month");
        price.setTextSize(19);
        price.setTypeface(null, Typeface.BOLD);
        price.setTextColor(NAVY);
        price.setPadding(0, 12, 0, 8);

        // VIEW DETAILS BUTTON
        Button details = new Button(this);

        details.setText("VIEW DETAILS");
        details.setTextColor(Color.WHITE);
        details.setTextSize(12);

        details.setBackgroundTintList(
                android.content.res.ColorStateList.valueOf(NAVY)
        );

        details.setOnClickListener(v -> openDetails(item));

        card.addView(name);
        card.addView(location);
        card.addView(type);
        card.addView(availability);
        card.addView(price);
        card.addView(details);

        return card;
    }

    private int dpToPx(int dp) {

        return (int) (
                dp * getResources().getDisplayMetrics().density
        );
    }

    // ==========================================
    // PRICE FILTER
    // ==========================================

    private void showFilterDialog() {

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(25, 15, 25, 10);

        TextView minLabel = new TextView(this);
        minLabel.setText("Minimum monthly rental (RM)");
        minLabel.setTextColor(DARK_TEXT);

        EditText minInput = new EditText(this);
        minInput.setInputType(
                android.text.InputType.TYPE_CLASS_NUMBER
        );

        minInput.setHint("Example: 300");
        minInput.setText(String.valueOf(minimumPrice));

        TextView maxLabel = new TextView(this);
        maxLabel.setText("Maximum monthly rental (RM)");
        maxLabel.setTextColor(DARK_TEXT);
        maxLabel.setPadding(0, 12, 0, 0);

        EditText maxInput = new EditText(this);
        maxInput.setInputType(
                android.text.InputType.TYPE_CLASS_NUMBER
        );

        maxInput.setHint("Example: 900");
        maxInput.setText(String.valueOf(maximumPrice));

        layout.addView(minLabel);
        layout.addView(minInput);
        layout.addView(maxLabel);
        layout.addView(maxInput);

        new AlertDialog.Builder(this)
                .setTitle("Filter by Price")
                .setView(layout)

                .setPositiveButton("Apply", (dialog, which) -> {

                    try {

                        int min = Integer.parseInt(
                                minInput.getText().toString().trim()
                        );

                        int max = Integer.parseInt(
                                maxInput.getText().toString().trim()
                        );

                        if (min < 0 || max < min) {

                            Toast.makeText(
                                    this,
                                    "Please enter a valid price range",
                                    Toast.LENGTH_SHORT
                            ).show();

                            return;
                        }

                        minimumPrice = min;
                        maximumPrice = max;

                        displayListings();

                    } catch (NumberFormatException e) {

                        Toast.makeText(
                                this,
                                "Please enter both price values",
                                Toast.LENGTH_SHORT
                        ).show();
                    }
                })

                .setNeutralButton("Reset", (dialog, which) -> {

                    minimumPrice = 0;
                    maximumPrice = 10000;

                    displayListings();
                })

                .setNegativeButton("Cancel", null)
                .show();
    }

    // ==========================================
    // OPEN ACCOMMODATION DETAILS
    // ==========================================

    private void openDetails(Accommodation item) {

        Intent intent = new Intent(
                HomeActivity.this,
                AccommodationDetailsActivity.class
        );

        intent.putExtra("accommodation", item);

        startActivity(intent);
    }

    // ==========================================
    // LOAD APPROVED ACCOMMODATIONS
    // ==========================================

    private void loadApprovedListings() {

        if (allListings == null) {
            return;
        }

        allListings.clear();

        DatabaseHelper database = new DatabaseHelper(this);
        Cursor cursor = database.getApprovedListings();

        try {

            if (cursor != null) {

                while (cursor.moveToNext()) {

                    int imageIndex =
                            cursor.getColumnIndex("image_path");

                    String imagePath = null;

                    if (imageIndex != -1 && !cursor.isNull(imageIndex)) {
                        imagePath = cursor.getString(imageIndex);
                    }

                    Accommodation item = new Accommodation(

                            cursor.getInt(
                                    cursor.getColumnIndexOrThrow("id")
                            ),

                            cursor.getString(
                                    cursor.getColumnIndexOrThrow("name")
                            ),

                            cursor.getString(
                                    cursor.getColumnIndexOrThrow("location")
                            ),

                            cursor.getString(
                                    cursor.getColumnIndexOrThrow("room_type")
                            ),

                            cursor.getInt(
                                    cursor.getColumnIndexOrThrow("price")
                            ),

                            cursor.getString(
                                    cursor.getColumnIndexOrThrow("description")
                            ),

                            cursor.getString(
                                    cursor.getColumnIndexOrThrow("facilities")
                            ),

                            cursor.getString(
                                    cursor.getColumnIndexOrThrow("availability")
                            ),

                            "Landlord",

                            cursor.getString(
                                    cursor.getColumnIndexOrThrow("phone")
                            ),

                            imagePath
                    );

                    allListings.add(item);
                }
            }

        } finally {

            if (cursor != null) {
                cursor.close();
            }
        }

        displayListings();
        updateCategoryStyle();
    }
}

