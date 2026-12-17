package com.example.unistayy;

import android.content.Context;
import android.content.SharedPreferences;
import java.util.HashSet;
import java.util.Set;

public class CompareManager {

    private static final String PREF = "UniStayCompare";
    private static final String KEY = "compare_ids";

    public static Set<String> getItems(Context context) {

        return new HashSet<>(
                context.getSharedPreferences(PREF, Context.MODE_PRIVATE)
                        .getStringSet(KEY, new HashSet<>())
        );
    }

    public static boolean addItem(Context context, int id) {

        Set<String> items = getItems(context);
        String value = String.valueOf(id);

        if (items.contains(value)) {
            items.remove(value);
        } else {

            if (items.size() >= 3) {
                return false;
            }

            items.add(value);
        }

        context.getSharedPreferences(PREF, Context.MODE_PRIVATE)
                .edit()
                .putStringSet(KEY, items)
                .apply();

        return true;
    }

    public static void clear(Context context) {

        context.getSharedPreferences(PREF, Context.MODE_PRIVATE)
                .edit()
                .remove(KEY)
                .apply();
    }
}

