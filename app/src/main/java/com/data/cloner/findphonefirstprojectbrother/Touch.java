package com.data.cloner.findphonefirstprojectbrother;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatButton;

import android.app.AlertDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.view.View;
import android.widget.ImageView;

import com.google.android.gms.ads.AdRequest;
import com.google.android.gms.ads.AdView;

public class Touch extends AppCompatActivity {
  AppCompatButton start,stop;
  ImageView ivBack;
    AdRequest adRequest;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_touch);
        adRequest = new AdRequest.Builder().build();
        AdView mAdView;
        mAdView = findViewById(R.id.adView);
        mAdView.loadAd(adRequest);
        start=findViewById(R.id.start);
        stop=findViewById(R.id.stop);
        ivBack=findViewById(R.id.ivBack);
        ivBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent = new Intent(Touch.this,MainActivity.class);
                startActivity(intent);
            }
        });
        start.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                checkOverlayPermission();
                startService();

            }
        });
        stop.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent = new Intent(Touch.this,ChargingService.class);
                intent.putExtra("overlayStop","overlayStop");
                stopService(intent);
            }
        });
    }
    public void checkOverlayPermission(){

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            if (!Settings.canDrawOverlays(this)) {
                new AlertDialog.Builder(this)
                        .setTitle("Permission")
                        .setMessage("This feature need overlay permission please allow the permission")

                        // Specifying a listener allows you to take an action before dismissing the dialog.
                        // The dialog is automatically dismissed when a dialog button is clicked.
                        .setPositiveButton(android.R.string.yes, new DialogInterface.OnClickListener() {
                            public void onClick(DialogInterface dialog, int which) {
                                // Continue with delete operation
                                Intent myIntent = new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION);
                                startActivity(myIntent);
                            }
                        })

                        // A null listener allows the button to dismiss the dialog and take no further action.
//                        .setNegativeButton(android.R.string.no, null)
                        .setIcon(android.R.drawable.ic_dialog_alert)
                        .show();
                // send user to the device settings

            }

        }
    }
    public void startService(){
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            // check if the user has already granted
            // the Draw over other apps permission
            if(Settings.canDrawOverlays(this)) {
                // start the service based on the android version
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    Intent intent = new Intent(Touch.this,ChargingService.class);
                    intent.putExtra("overlay","overlay");
                    startForegroundService(intent);
//                    startForegroundService(new Intent(this, ChargingService.class));
                } else {
                    Intent intent = new Intent(Touch.this,ChargingService.class);
                    intent.putExtra("overlay","overlay");
                    startService(intent);
                }
            }
        }else{
            Intent intent = new Intent(Touch.this,ChargingService.class);
            intent.putExtra("overlay","overlay");
            startService(intent);
        }
    }
}