package com.data.cloner.findphonefirstprojectbrother;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.Window;
import android.view.WindowManager;

import androidx.appcompat.app.AppCompatActivity;


public class SplashScreen extends AppCompatActivity {
    private final Context context = this;
    private final Handler handler = new Handler(Looper.getMainLooper());
    private final Runnable onNext = this::onNext;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setFullScreen();
        setContentView(R.layout.activity_splash_screen);
    }
    @Override
    protected void onResume() {
        super.onResume();
        handler.postDelayed(onNext, 3000);
    }

    @Override
    protected void onPause() {
        super.onPause();
        handler.removeCallbacks(onNext);
    }
    private void onNext() {
        Intent intent = new Intent(SplashScreen.this, MainActivity.class);
        startActivity(intent);
        finish();
    }
    private void setFullScreen() {
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        getWindow().setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN,WindowManager.LayoutParams.FLAG_FULLSCREEN);
    }
}