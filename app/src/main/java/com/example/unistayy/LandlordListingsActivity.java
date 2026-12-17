package com.example.unistayy;

import android.app.Activity;
import android.app.AlertDialog;
import android.database.Cursor;
import android.graphics.Color;
import android.os.Bundle;
import android.text.InputType;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

public class LandlordListingsActivity extends Activity {

    LinearLayout container;
    DatabaseHelper database;
    int ownerID;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_landlord_listings);

        container = findViewById(R.id.landlordListingsContainer);
        database = new DatabaseHelper(this);

        ownerID = getSharedPreferences(
                "UniStaySession", MODE_PRIVATE
        ).getInt("user_id", -1);

        findViewById(R.id.btnBack).setOnClickListener(v -> finish());

        displayListings();
    }

    private void displayListings() {
        container.removeAllViews();

        if (ownerID == -1) {
            TextView notLoggedIn = new TextView(this);
            notLoggedIn.setText("Please log in as a Landlord to view your listings.");
            notLoggedIn.setTextColor(Color.GRAY);
            notLoggedIn.setPadding(10, 25, 10, 25);
            container.addView(notLoggedIn);
            return;
        }

        Cursor cursor = database.getOwnerListings(ownerID);

        if (cursor.getCount() == 0) {
            TextView empty = new TextView(this);
            empty.setText("You have not added any properties yet.");
            empty.setTextColor(Color.GRAY);
            empty.setPadding(10, 25, 10, 25);
            container.addView(empty);
        }

        while (cursor.moveToNext()) {

            final int id = cursor.getInt(cursor.getColumnIndexOrThrow("id"));
            final String name = cursor.getString(cursor.getColumnIndexOrThrow("name"));
            final String location = cursor.getString(cursor.getColumnIndexOrThrow("location"));
            final String roomType = cursor.getString(cursor.getColumnIndexOrThrow("room_type"));
            final int price = cursor.getInt(cursor.getColumnIndexOrThrow("price"));

            int depositIdx = cursor.getColumnIndex("deposit");
            final int deposit = (depositIdx != -1 && !cursor.isNull(depositIdx))
                    ? cursor.getInt(depositIdx)
                    : 0;

            final String description = cursor.getString(cursor.getColumnIndexOrThrow("description"));
            final String facilities = cursor.getString(cursor.getColumnIndexOrThrow("facilities"));
            final String phone = cursor.getString(cursor.getColumnIndexOrThrow("phone"));
            String availability = cursor.getString(cursor.getColumnIndexOrThrow("availability"));

            if (availability == null || availability.isEmpty()) {
                availability = "Available";
            }

            final String currentAvailability = availability;
            final boolean isRented = "Rented".equalsIgnoreCase(currentAvailability);

            LinearLayout card = new LinearLayout(this);
            card.setOrientation(LinearLayout.VERTICAL);
            card.setBackgroundColor(Color.WHITE);
            card.setPadding(24, 22, 24, 22);

            LinearLayout.LayoutParams cardParams = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
            );
            cardParams.setMargins(0, 0, 0, 18);
            card.setLayoutParams(cardParams);

            TextView item = new TextView(this);
            item.setText(
                    name + " (" + roomType + ")\n" +
                            location + " • RM " + price + "/month (Deposit: RM " + deposit + ")\n" +
                            "Status: " + currentAvailability.toUpperCase()
            );
            item.setTextColor(isRented ? Color.rgb(179, 38, 30) : Color.rgb(23, 43, 69));
            item.setTextSize(14);
            item.setPadding(0, 0, 0, 14);
            card.addView(item);

            // 1. EDIT BUTTON
            Button btnEdit = new Button(this);
            btnEdit.setText("EDIT DETAILS");
            btnEdit.setBackgroundColor(Color.rgb(8, 45, 97));
            btnEdit.setTextColor(Color.WHITE);
            btnEdit.setOnClickListener(v ->
                    showEditDialog(
                            id, name, location, roomType, price, deposit,
                            description, facilities, phone, currentAvailability
                    )
            );
            card.addView(btnEdit);

            // 2. MARK AS RENTED / AVAILABLE TOGGLE
            Button btnRented = new Button(this);
            btnRented.setText(isRented ? "RELIST AS AVAILABLE" : "MARK AS RENTED");
            btnRented.setBackgroundColor(Color.rgb(31, 78, 121));
            btnRented.setTextColor(Color.WHITE);

            LinearLayout.LayoutParams btnParams = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
            );
            btnParams.setMargins(0, 10, 0, 0);
            btnRented.setLayoutParams(btnParams);

            btnRented.setOnClickListener(v -> {
                if (!isRented) {
                    database.updateAvailability(id, "Rented");
                    database.addNotification(
                            ownerID,
                            "Property Marked as Rented",
                            "\"" + name + "\" is now marked as Rented and hidden from students."
                    );
                    new AlertDialog.Builder(this)
                            .setTitle("Marked as Rented")
                            .setMessage("Do you want to delete \"" + name + "\" now that it has been rented?")
                            .setPositiveButton("Delete Listing", (d, w) -> {
                                database.deleteAccommodation(id);
                                Toast.makeText(this, "Rented accommodation deleted.", Toast.LENGTH_SHORT).show();
                                displayListings();
                            })
                            .setNegativeButton("Keep as Rented", (d, w) -> displayListings())
                            .show();
                } else {
                    database.updateAvailability(id, "Available");
                    Toast.makeText(this, "Property is now Available again.", Toast.LENGTH_SHORT).show();
                    displayListings();
                }
            });
            card.addView(btnRented);

            // 3. DELETE BUTTON
            Button btnDelete = new Button(this);
            btnDelete.setText(isRented ? "DELETE RENTED ACCOMMODATION" : "DELETE ACCOMMODATION");
            btnDelete.setBackgroundColor(Color.rgb(179, 38, 30));
            btnDelete.setTextColor(Color.WHITE);
            btnDelete.setLayoutParams(btnParams);
            btnDelete.setOnClickListener(v ->
                    new AlertDialog.Builder(this)
                            .setTitle("Delete Accommodation?")
                            .setMessage("Remove \"" + name + "\" permanently?")
                            .setPositiveButton("Delete", (dialog, which) -> {
                                database.deleteAccommodation(id);
                                Toast.makeText(this, "Accommodation deleted.", Toast.LENGTH_SHORT).show();
                                displayListings();
                            })
                            .setNegativeButton("Cancel", null)
                            .show()
            );
            card.addView(btnDelete);

            container.addView(card);
        }

        cursor.close();
    }

    private void showEditDialog(
            int id,
            String currentName,
            String currentLocation,
            String currentRoomType,
            int currentPrice,
            int currentDeposit,
            String currentDescription,
            String currentFacilities,
            String currentPhone,
            String currentAvailability) {

        ScrollView scroll = new ScrollView(this);
        LinearLayout form = new LinearLayout(this);
        form.setOrientation(LinearLayout.VERTICAL);
        form.setPadding(40, 24, 40, 24);
        scroll.addView(form);

        EditText etName = new EditText(this);
        etName.setHint("Property Name");
        etName.setText(currentName);
        form.addView(etName);

        EditText etLocation = new EditText(this);
        etLocation.setHint("Location");
        etLocation.setText(currentLocation);
        form.addView(etLocation);

        Spinner spType = new Spinner(this);
        String[] types = {"Single Room", "Shared Room", "Private Room", "Studio", "Apartment"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this, android.R.layout.simple_spinner_item, types
        );
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spType.setAdapter(adapter);
        for (int i = 0; i < types.length; i++) {
            if (types[i].equalsIgnoreCase(currentRoomType)) {
                spType.setSelection(i);
                break;
            }
        }
        form.addView(spType);

        EditText etPrice = new EditText(this);
        etPrice.setHint("Monthly Rent (RM)");
        etPrice.setInputType(InputType.TYPE_CLASS_NUMBER);
        etPrice.setText(String.valueOf(currentPrice));
        form.addView(etPrice);

        EditText etDeposit = new EditText(this);
        etDeposit.setHint("Deposit (RM)");
        etDeposit.setInputType(InputType.TYPE_CLASS_NUMBER);
        etDeposit.setText(String.valueOf(currentDeposit));
        form.addView(etDeposit);

        EditText etDescription = new EditText(this);
        etDescription.setHint("Description");
        etDescription.setText(currentDescription);
        form.addView(etDescription);

        EditText etFacilities = new EditText(this);
        etFacilities.setHint("Facilities");
        etFacilities.setText(currentFacilities);
        form.addView(etFacilities);

        EditText etPhone = new EditText(this);
        etPhone.setHint("Contact Phone");
        etPhone.setInputType(InputType.TYPE_CLASS_PHONE);
        etPhone.setText(currentPhone);
        form.addView(etPhone);

        new AlertDialog.Builder(this)
                .setTitle("Edit Accommodation")
                .setView(scroll)
                .setPositiveButton("Save Changes", (dialog, which) -> {
                    String newName = etName.getText().toString().trim();
                    String newLocation = etLocation.getText().toString().trim();
                    String newPriceStr = etPrice.getText().toString().trim();
                    String newDepositStr = etDeposit.getText().toString().trim();
                    String newDesc = etDescription.getText().toString().trim();
                    String newFac = etFacilities.getText().toString().trim();
                    String newPhone = etPhone.getText().toString().trim();
                    String newType = spType.getSelectedItem().toString();

                    if (newName.isEmpty() || newLocation.isEmpty() || newPriceStr.isEmpty()) {
                        Toast.makeText(this, "Name, location, and price are required.", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    int newPrice;
                    try {
                        newPrice = Integer.parseInt(newPriceStr);
                        if (newPrice <= 0) throw new NumberFormatException();
                    } catch (NumberFormatException e) {
                        Toast.makeText(this, "Enter a valid price.", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    int newDeposit = 0;
                    if (!newDepositStr.isEmpty()) {
                        try {
                            newDeposit = Integer.parseInt(newDepositStr);
                            if (newDeposit < 0) throw new NumberFormatException();
                        } catch (NumberFormatException e) {
                            Toast.makeText(this, "Enter a valid deposit amount.", Toast.LENGTH_SHORT).show();
                            return;
                        }
                    }

                    boolean updated = database.updateAccommodation(
                            id, newName, newLocation, newType, newPrice, newDeposit,
                            newDesc, newFac, newPhone, currentAvailability
                    );

                    if (updated) {
                        Toast.makeText(this, "Accommodation updated.", Toast.LENGTH_SHORT).show();
                        displayListings();
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (container != null && database != null) {
            displayListings();
        }
    }
}