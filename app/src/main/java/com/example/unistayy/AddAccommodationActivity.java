package com.example.unistayy;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

public class AddAccommodationActivity extends Activity {

    private static final int REQUEST_PICK_IMAGE = 101;
    private static final int REQUEST_TAKE_PHOTO = 102;

    private EditText etName, etLocation, etPrice;
    private EditText etDescription, etFacilities, etPhone;

    private RadioGroup rgRoomType, rgAvailability;

    private CheckBox cbWifi, cbAirCond, cbWashingMachine, cbParking;
    private CheckBox cbStudyDesk, cbWaterHeater, cbKitchen, cbSecurity;

    private ImageView ivAccommodationPhoto;
    private TextView tvPhotoStatus;

    private Button btnChoosePhoto, btnTakePhoto;
    private Button btnSave, btnBack;

    private Uri selectedImageUri;

    private DatabaseHelper database;
    private int currentUserId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_accommodation);

        NotificationHelper.requestPermissionIfNeeded(this);

        database = new DatabaseHelper(this);
        currentUserId = SessionManager.getUserID(this);

        etName = findViewById(R.id.etAccommodationName);
        etLocation = findViewById(R.id.etLocation);
        etPrice = findViewById(R.id.etPrice);
        etDescription = findViewById(R.id.etDescription);
        etFacilities = findViewById(R.id.etFacilities);
        etPhone = findViewById(R.id.etLandlordPhone);

        rgRoomType = findViewById(R.id.rgRoomType);
        rgAvailability = findViewById(R.id.rgAvailability);

        cbWifi = findViewById(R.id.cbWifi);
        cbAirCond = findViewById(R.id.cbAirCond);
        cbWashingMachine = findViewById(R.id.cbWashingMachine);
        cbParking = findViewById(R.id.cbParking);

        cbStudyDesk = findViewById(R.id.cbStudyDesk);
        cbWaterHeater = findViewById(R.id.cbWaterHeater);
        cbKitchen = findViewById(R.id.cbKitchen);
        cbSecurity = findViewById(R.id.cbSecurity);

        ivAccommodationPhoto = findViewById(R.id.ivAccommodationPhoto);
        tvPhotoStatus = findViewById(R.id.tvPhotoStatus);

        btnChoosePhoto = findViewById(R.id.btnChoosePhoto);
        btnTakePhoto = findViewById(R.id.btnTakePhoto);

        btnSave = findViewById(R.id.btnSaveAccommodation);
        btnBack = findViewById(R.id.btnBack);

        prefillLandlordPhone();

        btnBack.setOnClickListener(v -> finish());
        btnChoosePhoto.setOnClickListener(v -> openImagePicker());
        btnTakePhoto.setOnClickListener(v -> openCamera());
        btnSave.setOnClickListener(v -> saveAccommodation());
    }

    // ==========================================
    // SELECT PHOTO FROM GALLERY
    // ==========================================

    private void openImagePicker() {

        Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);

        intent.addCategory(Intent.CATEGORY_OPENABLE);
        intent.setType("image/*");

        startActivityForResult(intent, REQUEST_PICK_IMAGE);
    }

    // ==========================================
    // TAKE PHOTO USING CAMERA
    // ==========================================

    private void openCamera() {

        Intent cameraIntent =
                new Intent(MediaStore.ACTION_IMAGE_CAPTURE);

        if (cameraIntent.resolveActivity(getPackageManager()) != null) {

            startActivityForResult(
                    cameraIntent,
                    REQUEST_TAKE_PHOTO
            );

        } else {

            Toast.makeText(
                    this,
                    "No camera app available",
                    Toast.LENGTH_SHORT
            ).show();
        }
    }

    // ==========================================
    // RECEIVE SELECTED OR CAPTURED PHOTO
    // ==========================================

    @Override
    protected void onActivityResult(
            int requestCode,
            int resultCode,
            Intent data) {

        super.onActivityResult(requestCode, resultCode, data);

        if (resultCode != RESULT_OK || data == null) {
            return;
        }

        if (requestCode == REQUEST_PICK_IMAGE && data.getData() != null) {

            selectedImageUri = data.getData();

            ivAccommodationPhoto.setImageURI(selectedImageUri);

            tvPhotoStatus.setText("Photo selected successfully");

        } else if (requestCode == REQUEST_TAKE_PHOTO
                && data.getExtras() != null) {

            Bitmap photo = (Bitmap) data.getExtras().get("data");

            if (photo != null) {

                Uri savedUri = saveBitmapToInternalStorage(photo);

                if (savedUri != null) {

                    selectedImageUri = savedUri;

                    ivAccommodationPhoto.setImageBitmap(photo);

                    tvPhotoStatus.setText("Camera photo captured");

                } else {

                    Toast.makeText(
                            this,
                            "Unable to save camera photo",
                            Toast.LENGTH_SHORT
                    ).show();
                }
            }
        }
    }

    // ==========================================
    // COPY GALLERY PHOTO TO INTERNAL STORAGE
    // ==========================================

    private String copyPhotoToInternalStorage(Uri imageUri) {

        if (imageUri == null) {
            return null;
        }

        FileOutputStream output = null;
        InputStream input = null;

        try {

            File directory = new File(
                    getFilesDir(),
                    "accommodation_photos"
            );

            if (!directory.exists() && !directory.mkdirs()) {
                return null;
            }

            File destination = new File(
                    directory,
                    "accommodation_" + System.currentTimeMillis() + ".jpg"
            );

            input = getContentResolver().openInputStream(imageUri);

            if (input == null) {
                return null;
            }

            output = new FileOutputStream(destination);

            byte[] buffer = new byte[8192];
            int length;

            while ((length = input.read(buffer)) != -1) {
                output.write(buffer, 0, length);
            }

            output.flush();

            return destination.getAbsolutePath();

        } catch (Exception e) {

            e.printStackTrace();
            return null;

        } finally {

            try {
                if (input != null) input.close();
                if (output != null) output.close();
            } catch (Exception ignored) {
            }
        }
    }

    // ==========================================
    // SAVE CAMERA PHOTO
    // ==========================================

    private Uri saveBitmapToInternalStorage(Bitmap bitmap) {

        try {

            File directory = new File(
                    getFilesDir(),
                    "accommodation_photos"
            );

            if (!directory.exists() && !directory.mkdirs()) {
                return null;
            }

            File photoFile = new File(
                    directory,
                    "camera_" + System.currentTimeMillis() + ".jpg"
            );

            try (FileOutputStream output =
                         new FileOutputStream(photoFile)) {

                bitmap.compress(
                        Bitmap.CompressFormat.JPEG,
                        90,
                        output
                );

                output.flush();
            }

            return Uri.fromFile(photoFile);

        } catch (Exception e) {

            e.printStackTrace();
            return null;
        }
    }

    // ==========================================
    // LANDLORD PHONE
    // ==========================================

    private void prefillLandlordPhone() {

        if (currentUserId != -1) {

            String phone = database.getUserPhone(currentUserId);

            if (phone != null && !phone.trim().isEmpty()) {
                etPhone.setText(phone.trim());
            }
        }
    }

    // ==========================================
    // ROOM TYPE
    // ==========================================

    private String getSelectedRoomType() {

        int checkedId = rgRoomType.getCheckedRadioButtonId();

        if (checkedId != -1) {

            RadioButton selected = findViewById(checkedId);

            if (selected != null) {
                return selected.getText().toString().trim();
            }
        }

        return "Single Room";
    }

    // ==========================================
    // AVAILABILITY
    // ==========================================

    private String getSelectedAvailability() {

        int checkedId = rgAvailability.getCheckedRadioButtonId();

        if (checkedId != -1) {

            RadioButton selected = findViewById(checkedId);

            if (selected != null) {
                return selected.getText().toString().trim();
            }
        }

        return "Available";
    }

    // ==========================================
    // FACILITIES
    // ==========================================

    private String getSelectedFacilities() {

        List<String> list = new ArrayList<>();

        CheckBox[] boxes = {
                cbWifi,
                cbAirCond,
                cbWashingMachine,
                cbParking,
                cbStudyDesk,
                cbWaterHeater,
                cbKitchen,
                cbSecurity
        };

        for (CheckBox box : boxes) {

            if (box != null && box.isChecked()) {
                list.add(box.getText().toString().trim());
            }
        }

        String extra = etFacilities.getText().toString().trim();

        if (!extra.isEmpty()) {
            list.add(extra);
        }

        if (list.isEmpty()) {
            return "Basic Amenities";
        }

        return String.join(", ", list);
    }

    // ==========================================
    // SAVE ACCOMMODATION
    // ==========================================

    private void saveAccommodation() {

        if (currentUserId == -1) {

            Toast.makeText(
                    this,
                    "Session expired. Please log in again.",
                    Toast.LENGTH_SHORT
            ).show();

            finish();
            return;
        }

        String name = etName.getText().toString().trim();
        String location = etLocation.getText().toString().trim();
        String priceStr = etPrice.getText().toString().trim();

        String roomType = getSelectedRoomType();
        String availability = getSelectedAvailability();
        String facilities = getSelectedFacilities();

        String description = etDescription.getText().toString().trim();
        String phone = etPhone.getText().toString().trim();

        if (name.isEmpty()) {
            etName.setError("Accommodation name is required");
            etName.requestFocus();
            return;
        }

        if (location.isEmpty()) {
            etLocation.setError("Location is required");
            etLocation.requestFocus();
            return;
        }

        if (priceStr.isEmpty()) {
            etPrice.setError("Monthly price is required");
            etPrice.requestFocus();
            return;
        }

        int priceInt;

        try {

            double parsedPrice = Double.parseDouble(priceStr);

            if (parsedPrice <= 0) {
                etPrice.setError("Enter a valid price greater than 0");
                etPrice.requestFocus();
                return;
            }

            priceInt = (int) Math.round(parsedPrice);

        } catch (NumberFormatException e) {

            etPrice.setError("Invalid price format");
            etPrice.requestFocus();
            return;
        }

        if (description.isEmpty()) {
            description =
                    "Student-friendly accommodation near campus.";
        }

        // Save selected photo to permanent app storage
        String imagePath = null;

        if (selectedImageUri != null) {

            String uriScheme = selectedImageUri.getScheme();

            if ("file".equalsIgnoreCase(uriScheme)) {

                imagePath = selectedImageUri.getPath();

            } else {

                imagePath = copyPhotoToInternalStorage(
                        selectedImageUri
                );
            }

            if (imagePath == null) {

                Toast.makeText(
                        this,
                        "Unable to save photo. Please select again.",
                        Toast.LENGTH_LONG
                ).show();

                return;
            }
        }

        // Save details and image path into database
        long rowId = database.addAccommodation(
                currentUserId,
                name,
                location,
                roomType,
                priceInt,
                0,
                description,
                facilities,
                phone,
                availability,
                imagePath
        );

        if (rowId != -1) {

            NotificationHelper.triggerNotification(
                    this,
                    (int) rowId,
                    "Accommodation Published",
                    name + " (" + roomType +
                            ", RM " + priceInt + "/mo) is now listed."
            );

            Toast.makeText(
                    this,
                    "Accommodation added successfully",
                    Toast.LENGTH_SHORT
            ).show();

            finish();

        } else {

            Toast.makeText(
                    this,
                    "Failed to save accommodation",
                    Toast.LENGTH_SHORT
            ).show();
        }
    }
}
