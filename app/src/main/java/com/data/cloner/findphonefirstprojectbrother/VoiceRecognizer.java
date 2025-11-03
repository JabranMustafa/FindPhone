package com.data.cloner.findphonefirstprojectbrother;

import androidx.annotation.NonNull;
import androidx.annotation.RequiresApi;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatButton;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import android.Manifest;
import android.app.Dialog;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.EditText;
import android.widget.ImageView;

import com.google.android.gms.ads.AdRequest;
import com.google.android.gms.ads.AdView;

public class VoiceRecognizer extends AppCompatActivity {
    public static final Integer RecordAudioRequestCode = 1;
    EditText etSpeech;
    String userText = null;
    AppCompatButton start,stop;
    AdRequest adRequest;
    ImageView ivBack;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_voice_recognizer);
        etSpeech=findViewById(R.id.etSpeech);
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
                Intent intent = new Intent(VoiceRecognizer.this,MainActivity.class);
                startActivity(intent);
            }
        });
        start.setOnClickListener(new View.OnClickListener() {
            @RequiresApi(api = Build.VERSION_CODES.O)
            @Override
            public void onClick(View view) {
                if(ContextCompat.checkSelfPermission(VoiceRecognizer.this, Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED){
                   launchDismissDlg();
//                    checkPermission();
                }else {

                    userText=etSpeech.getText().toString();
                    if (userText.length()>=2) {
                        Intent intent = new Intent(VoiceRecognizer.this, SpeechToTextService.class);
                        intent.putExtra("sText",userText);
                        startService(intent);

                    }else {
                        Intent intent = new Intent(VoiceRecognizer.this, SpeechToTextService.class);
                        startService(intent);

                    }
                }
            }
        });
        stop.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                stopService(new Intent(VoiceRecognizer.this,SpeechToTextService.class));
            }
        });
    }
    private void checkPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            ActivityCompat.requestPermissions(this,new String[]{Manifest.permission.RECORD_AUDIO},RecordAudioRequestCode);
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == RecordAudioRequestCode && grantResults.length > 0) {
            if (grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                Intent intent = new Intent(VoiceRecognizer.this, SpeechToTextService.class);
                startService(intent);
            }
        }
    }
    private void launchDismissDlg() {
        Dialog dialog;
        dialog = new Dialog(VoiceRecognizer.this, android.R.style.Theme_Dialog);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setContentView(R.layout.dialogue_for_voice);
        dialog.setCanceledOnTouchOutside(true);

        AppCompatButton ok = (AppCompatButton) dialog.findViewById(R.id.ok);


        ok.setOnClickListener(new View.OnClickListener() {
            @RequiresApi(api = Build.VERSION_CODES.O)
            @Override
            public void onClick(View v) {
                checkPermission();
                dialog.dismiss();
            }
        });
        dialog.setCanceledOnTouchOutside(false);
        dialog.getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_ALWAYS_HIDDEN);
        dialog.getWindow().setLayout(WindowManager.LayoutParams.MATCH_PARENT, WindowManager.LayoutParams.WRAP_CONTENT);
        dialog.show();
    }
}