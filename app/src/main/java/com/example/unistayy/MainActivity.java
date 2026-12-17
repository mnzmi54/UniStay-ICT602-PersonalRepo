package com.example.unistayy;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;

import com.example.unistayy.OnboardingActivity;

public class MainActivity extends Activity {

    private Handler handler = new Handler(Looper.getMainLooper());

    private Runnable splashRunnable = new Runnable() {
        @Override
        public void run() {

            Intent intent = new Intent(
                    MainActivity.this,
                    OnboardingActivity.class
            );

            startActivity(intent);
            finish();
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_main);

        handler.postDelayed(splashRunnable, 2000);
    }

    @Override
    protected void onDestroy() {
        handler.removeCallbacks(splashRunnable);
        super.onDestroy();
    }
}
