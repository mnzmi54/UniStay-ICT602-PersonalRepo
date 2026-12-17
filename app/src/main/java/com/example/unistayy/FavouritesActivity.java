package com.example.unistayy;

import android.app.Activity;
import android.os.Bundle;
import android.content.Intent;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Button;
import android.graphics.Color;
import android.view.View;
import java.util.ArrayList;
import java.util.Set;

public class FavouritesActivity extends Activity {

    LinearLayout container;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_favourites);

        container = findViewById(R.id.favouritesContainer);

        findViewById(R.id.btnBack).setOnClickListener(
                v -> finish()
        );

        displayFavourites();
    }

    private void displayFavourites() {

        container.removeAllViews();

        Set<String> saved = FavouriteManager.getFavourites(this);

        ArrayList<Accommodation> listings =
                AccommodationData.getListings();

        int count = 0;

        for (Accommodation item : listings) {

            if (saved.contains(String.valueOf(item.id))) {

                TextView title = new TextView(this);
                title.setText(
                        item.name + "\n" +
                                item.location + "\nRM " +
                                item.price + " / month"
                );

                title.setTextSize(16);
                title.setTextColor(Color.rgb(23, 43, 69));
                title.setPadding(16, 20, 16, 20);
                title.setBackgroundColor(Color.WHITE);

                title.setOnClickListener(v -> {

                    Intent intent = new Intent(
                            this,
                            AccommodationDetailsActivity.class
                    );

                    intent.putExtra("accommodation", item);
                    startActivity(intent);
                });

                container.addView(title);
                count++;
            }
        }

        if (count == 0) {
            TextView empty = new TextView(this);
            empty.setText("You have not saved any accommodation yet.");
            empty.setTextSize(14);
            empty.setTextColor(Color.GRAY);
            empty.setPadding(16, 25, 16, 25);
            container.addView(empty);
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (container != null) {
            displayFavourites();
        }
    }
}

