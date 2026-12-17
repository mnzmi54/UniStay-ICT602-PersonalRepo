package com.example.unistayy;

import android.content.Context;
import android.content.SharedPreferences;
import java.util.HashSet;
import java.util.Set;

public class FavouriteManager {

    private static final String PREF_NAME = "UniStayFavourites";
    private static final String KEY_IDS = "favourite_ids";

    public static Set<String> getFavourites(Context context) {

        SharedPreferences pref = context.getSharedPreferences(
                PREF_NAME, Context.MODE_PRIVATE
        );

        return new HashSet<>(
                pref.getStringSet(KEY_IDS, new HashSet<>())
        );
    }

    public static boolean isFavourite(
            Context context, int accommodationId) {

        return getFavourites(context).contains(
                String.valueOf(accommodationId)
        );
    }

    public static void toggleFavourite(
            Context context, int accommodationId) {

        Set<String> ids = getFavourites(context);
        String id = String.valueOf(accommodationId);

        if (ids.contains(id)) {
            ids.remove(id);
        } else {
            ids.add(id);
        }

        context.getSharedPreferences(
                PREF_NAME, Context.MODE_PRIVATE
        ).edit().putStringSet(KEY_IDS, ids).apply();
    }
}
