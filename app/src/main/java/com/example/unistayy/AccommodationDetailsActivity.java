package com.example.unistayy;

import android.app.Activity;
import android.content.Intent;
import android.database.Cursor;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import java.io.File;

public class AccommodationDetailsActivity extends Activity {

    // TextViews
    TextView tvName, tvLocation, tvPrice;
    TextView tvRoomType, tvDescription, tvFacilities;
    TextView tvAvailability, tvLandlord;

    // Property image
    ImageView ivPropertyImage;

    // Buttons
    Button btnContact, btnMessage, btnBack;
    Button btnFavourite, btnCompare;

    // Objects
    Accommodation accommodation;
    DatabaseHelper database;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_accommodation_details);

        database = new DatabaseHelper(this);

        NotificationHelper.requestPermissionIfNeeded(this);

        // Receive accommodation object
        accommodation = (Accommodation)
                getIntent().getSerializableExtra("accommodation");

        if (accommodation == null) {
            Toast.makeText(
                    this,
                    "Accommodation information is unavailable",
                    Toast.LENGTH_SHORT
            ).show();

            finish();
            return;
        }

        // Initialise views
        ivPropertyImage = findViewById(R.id.ivPropertyImage);

        tvName = findViewById(R.id.tvName);
        tvLocation = findViewById(R.id.tvLocation);
        tvPrice = findViewById(R.id.tvPrice);
        tvRoomType = findViewById(R.id.tvRoomType);
        tvDescription = findViewById(R.id.tvDescription);
        tvFacilities = findViewById(R.id.tvFacilities);
        tvAvailability = findViewById(R.id.tvAvailability);
        tvLandlord = findViewById(R.id.tvLandlord);

        btnContact = findViewById(R.id.btnContact);
        btnMessage = findViewById(R.id.btnMessage);
        btnBack = findViewById(R.id.btnBack);
        btnFavourite = findViewById(R.id.btnFavourite);

        // Display accommodation information and image
        displayDetails();

        updateFavouriteButton();

        // Favourite button
        if (btnFavourite != null) {
            btnFavourite.setOnClickListener(v -> {
                FavouriteManager.toggleFavourite(
                        this, accommodation.id
                );

                updateFavouriteButton();
            });
        }


        // Google Maps
        View btnMap = findViewById(R.id.btnMap);

        if (btnMap != null) {
            btnMap.setOnClickListener(v -> openMap());
        }

        // Back button
        if (btnBack != null) {
            btnBack.setOnClickListener(v -> finish());
        }

        // Contact landlord
        if (btnContact != null) {
            btnContact.setOnClickListener(v -> contactLandlord());
        }

        // Message landlord
        if (btnMessage != null) {
            btnMessage.setOnClickListener(v -> openChatWithLandlord());
        }
    }

    // ==========================================
    // DISPLAY ACCOMMODATION DETAILS
    // ==========================================

    private void displayDetails() {

        tvName.setText(accommodation.name);
        tvLocation.setText(accommodation.location);
        tvPrice.setText("RM " + accommodation.price + " / month");

        tvRoomType.setText(accommodation.roomType);
        tvDescription.setText(accommodation.description);
        tvFacilities.setText(accommodation.facilities);
        tvAvailability.setText(accommodation.availability);
        tvLandlord.setText(accommodation.landlordName);

        // Display uploaded property image
        displayPropertyImage();
    }

    // ==========================================
    // DISPLAY PROPERTY IMAGE
    // ==========================================

    private void displayPropertyImage() {

        if (ivPropertyImage == null) {
            return;
        }

        String imagePath = accommodation.imagePath;

        if (imagePath == null || imagePath.trim().isEmpty()) {

            showDefaultImage();
            return;
        }

        File imageFile = new File(imagePath);

        if (!imageFile.exists() || !imageFile.isFile()) {

            showDefaultImage();
            return;
        }

        try {

            BitmapFactory.Options options =
                    new BitmapFactory.Options();

            options.inJustDecodeBounds = true;

            BitmapFactory.decodeFile(
                    imageFile.getAbsolutePath(),
                    options
            );

            // Reduce image size to avoid excessive memory usage
            options.inSampleSize = calculateSampleSize(
                    options, 1200, 1200
            );

            options.inJustDecodeBounds = false;

            Bitmap bitmap = BitmapFactory.decodeFile(
                    imageFile.getAbsolutePath(),
                    options
            );

            if (bitmap != null) {

                ivPropertyImage.setImageBitmap(bitmap);
                ivPropertyImage.setScaleType(
                        ImageView.ScaleType.CENTER_CROP
                );

            } else {
                showDefaultImage();
            }

        } catch (Exception e) {

            e.printStackTrace();
            showDefaultImage();
        }
    }

    // ==========================================
    // CALCULATE IMAGE SIZE
    // ==========================================

    private int calculateSampleSize(
            BitmapFactory.Options options,
            int requestedWidth,
            int requestedHeight) {

        int height = options.outHeight;
        int width = options.outWidth;

        int sampleSize = 1;

        if (height > requestedHeight || width > requestedWidth) {

            int halfHeight = height / 2;
            int halfWidth = width / 2;

            while ((halfHeight / sampleSize) >= requestedHeight
                    && (halfWidth / sampleSize) >= requestedWidth) {

                sampleSize *= 2;
            }
        }

        return sampleSize;
    }

    // ==========================================
    // DEFAULT IMAGE
    // ==========================================

    private void showDefaultImage() {

        ivPropertyImage.setImageResource(
                android.R.drawable.ic_menu_gallery
        );

        ivPropertyImage.setScaleType(
                ImageView.ScaleType.CENTER_INSIDE
        );
    }

    // ==========================================
    // CONTACT LANDLORD
    // ==========================================

    private void contactLandlord() {

        String phone = accommodation.landlordPhone;

        if (phone == null || phone.trim().isEmpty()) {

            Toast.makeText(
                    this,
                    "Landlord contact number is unavailable",
                    Toast.LENGTH_SHORT
            ).show();

            return;
        }

        Intent intent = new Intent(
                Intent.ACTION_DIAL,
                Uri.parse("tel:" + phone.trim())
        );

        startActivity(intent);
    }

    // ==========================================
    // MESSAGE LANDLORD
    // ==========================================

    private void openChatWithLandlord() {

        int studentId = SessionManager.getUserID(this);

        if (studentId == -1) {

            Toast.makeText(
                    this,
                    "Please log in first to message the landlord.",
                    Toast.LENGTH_SHORT
            ).show();

            return;
        }

        int landlordId = resolveLandlordOwnerId();

        if (landlordId == -1) {

            Toast.makeText(
                    this,
                    "Unable to locate this listing owner.",
                    Toast.LENGTH_SHORT
            ).show();

            return;
        }

        Intent chatIntent = new Intent(
                this,
                ChatActivity.class
        );

        chatIntent.putExtra("otherUserId", landlordId);
        chatIntent.putExtra("accommodationId", accommodation.id);
        chatIntent.putExtra("otherUserName", accommodation.landlordName);
        chatIntent.putExtra("propertyName", accommodation.name);
        chatIntent.putExtra("otherUserPhone", accommodation.landlordPhone);

        startActivity(chatIntent);
    }

    // ==========================================
    // FIND LANDLORD OWNER ID
    // ==========================================

    private int resolveLandlordOwnerId() {

        Cursor cursor = database.getAllListings();

        int ownerId = -1;

        if (cursor != null) {

            try {

                while (cursor.moveToNext()) {

                    int id = cursor.getInt(
                            cursor.getColumnIndexOrThrow("id")
                    );

                    if (id == accommodation.id) {

                        ownerId = cursor.getInt(
                                cursor.getColumnIndexOrThrow("owner_id")
                        );

                        break;
                    }
                }

            } finally {
                cursor.close();
            }
        }

        return ownerId;
    }

    // ==========================================
    // OPEN GOOGLE MAPS
    // ==========================================

    private void openMap() {

        String location = accommodation.location;

        Uri uri = Uri.parse(
                "https://www.google.com/maps/search/?api=1&query="
                        + Uri.encode(location + ", Shah Alam, Selangor")
        );

        Intent intent = new Intent(
                Intent.ACTION_VIEW,
                uri
        );

        startActivity(intent);
    }

    // ==========================================
    // UPDATE FAVOURITE BUTTON
    // ==========================================

    private void updateFavouriteButton() {

        if (btnFavourite == null) {
            return;
        }

        boolean saved = FavouriteManager.isFavourite(
                this, accommodation.id
        );

        btnFavourite.setText(
                saved
                        ? "REMOVE FROM FAVOURITES"
                        : "SAVE TO FAVOURITES"
        );
    }
}
