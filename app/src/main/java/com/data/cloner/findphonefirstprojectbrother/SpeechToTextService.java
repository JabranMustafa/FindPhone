package com.data.cloner.findphonefirstprojectbrother;



import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;

import android.hardware.camera2.CameraAccessException;
import android.hardware.camera2.CameraManager;
import android.media.MediaPlayer;
import android.os.Build;
import android.os.Bundle;
import android.os.IBinder;
import android.speech.RecognitionListener;
import android.speech.RecognizerIntent;
import android.speech.SpeechRecognizer;
import android.util.Log;
import android.view.MotionEvent;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.annotation.RequiresApi;
import androidx.core.app.NotificationCompat;

import java.util.ArrayList;
import java.util.Locale;

public class SpeechToTextService extends Service {
    SpeechRecognizer speechRecognizer;
    String userTextData = "FIND PHONE";
    String result;
    private static final int NOTIF_ID = 1;
    private static final String NOTIF_CHANNEL_ID = "AppNameBackgroundService";
    MediaPlayer mediaPlayer;
    MotionEvent motionEvent;
    Intent speechRecognizerIntent;
    int i = 0;
    boolean hasCameraFlash = false;
    @Nullable
    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }

    @Override
    public void onCreate() {
        super.onCreate();
        mediaPlayer = new MediaPlayer();
        mediaPlayer = MediaPlayer.create(this,R.raw.sound);
        hasCameraFlash = getPackageManager().hasSystemFeature(PackageManager.FEATURE_CAMERA_FLASH);
        speechRecognizer = SpeechRecognizer.createSpeechRecognizer(this);
        speechRecognizerIntent  = new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH);
        speechRecognizerIntent.putExtra(RecognizerIntent.EXTRA_SPEECH_INPUT_POSSIBLY_COMPLETE_SILENCE_LENGTH_MILLIS, 1000000);

        speechRecognizerIntent.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL,RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);
        speechRecognizerIntent.putExtra(RecognizerIntent.EXTRA_LANGUAGE, Locale.getDefault());
        speechRecognizer.startListening(speechRecognizerIntent);

    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        super.onStartCommand(intent, flags, startId);
        final Intent mainIntent = new Intent(AppClass.getAppContext(), VoiceRecognizer.class);
        final PendingIntent pReceiverIntent = PendingIntent.getActivity(AppClass.getAppContext(), 1, mainIntent,PendingIntent.FLAG_IMMUTABLE );

        final Intent killIntent = new Intent(AppClass.getAppContext(), SpeechToTextService.class);
        killIntent.setAction(AppClass.ACTION_STOP);
        final PendingIntent pKill = PendingIntent.getService(AppClass.getAppContext(), 1, killIntent, PendingIntent.FLAG_IMMUTABLE);

        final Notification.Builder builder = new Notification.Builder(AppClass.getAppContext())
                .setSmallIcon(R.drawable.appicon)
                .setOngoing(true)
                .setContentTitle("Phone finder")
                .setContentText("Never lose your phone again..")
                .setContentIntent(pReceiverIntent)
                .addAction(R.drawable.appicon, "Stop", pKill);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            Notification notification = new NotificationCompat.Builder(this, AppClass.CHANNEL_ID_2)
                    .setSmallIcon(R.drawable.appicon)
                    .setOngoing(true)
                    .setContentTitle("Phone Finder")
                    .setContentText("Never lose your phone again..")
//                    .addAction(R.drawable.appicon, "Stop", pKill)
                    .setContentIntent(pReceiverIntent)
                    .setPriority(NotificationCompat.PRIORITY_DEFAULT)
                    .build();
            startForeground(1, notification);
        } else {
            final Notification notification = builder.build();
            startForeground(1, notification);
        }
        speechRecognizer.startListening(speechRecognizerIntent);
//        super.onStartCommand(intent, flags, startId);
        String userText=intent.getStringExtra("sText");


/*        if (motionEvent.getAction() == MotionEvent.ACTION_UP){
            speechRecognizer.stopListening();
        }
        if (motionEvent.getAction() == MotionEvent.ACTION_DOWN){*/
//            micButton.setImageResource(R.drawable.ic_mic_black_24dp);

        speechRecognizer.setRecognitionListener(new RecognitionListener() {
            @Override
            public void onReadyForSpeech(Bundle bundle) {

            }

            @Override
            public void onBeginningOfSpeech() {
//                editText.setText("");
//                editText.setHint("Listening...");
            }

            @Override
            public void onRmsChanged(float v) {

            }

            @Override
            public void onBufferReceived(byte[] bytes) {

            }

            @Override
            public void onEndOfSpeech() {
                if (i<100) {
                    speechRecognizer.startListening(speechRecognizerIntent);
                    i++;
                }

            }

            @Override
            public void onError(int i) {
                if(i<100) {

                    speechRecognizer.startListening(speechRecognizerIntent);
                }
            }

            @Override
            public void onResults(Bundle bundle) {
//                micButton.setImageResource(R.drawable.ic_mic_black_off);
                ArrayList<String> data = bundle.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION);
                result = data.get(0).toUpperCase(Locale.ROOT);
//                editText.setText(result);
                Log.i("dataUser","result we got is :" + result);
                if (userText!=null) {
                    if (result.equals(userText)) {
                        mediaPlayer.start();
                        mediaPlayer.setLooping(true);
                        flashLightOn();

                    } else {
                        speechRecognizer.startListening(speechRecognizerIntent);
                    }
                }else {
                    if (result.equals(userTextData)) {
                        mediaPlayer.start();
                        mediaPlayer.setLooping(true);
                        flashLightOn();
                    } else {
                        speechRecognizer.startListening(speechRecognizerIntent);
                    }
                }
            }

            @Override
            public void onPartialResults(Bundle bundle) {
                speechRecognizer.startListening(speechRecognizerIntent);
            }

            @Override
            public void onEvent(int i, Bundle bundle) {
                speechRecognizer.startListening(speechRecognizerIntent);
            }
        });
//        }
      /*  if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            startForeground();
        }*/
//        return START_STICKY;
        return START_REDELIVER_INTENT;
    }


    @Override
    public void onDestroy() {
        stopSelf();
//        stopForeground(true);
        if (mediaPlayer.isPlaying()) {
            mediaPlayer.stop();
            mediaPlayer.setLooping(false);
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                flashLightOff();
            }
//            speechRecognizer.stopListening();

        } else {
            mediaPlayer.stop();
            mediaPlayer.setLooping(false);
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                flashLightOff();
            }
//            speechRecognizer.stopListening();

        }

    }
    private void flashLightOn(){
        CameraManager cameraManager = (CameraManager) getSystemService(Context.CAMERA_SERVICE);
        try{
            assert cameraManager != null;
            String cameraId = cameraManager.getCameraIdList()[0];
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                cameraManager.setTorchMode(cameraId, true);
            }
            Toast.makeText(this, "FlashLight is ON", Toast.LENGTH_SHORT).show();
        }
        catch(CameraAccessException e){
            Log.e("Camera Problem", "Cannot turn on camera flashlight");
        }
    }
    @RequiresApi(api = Build.VERSION_CODES.M)
    private void flashLightOff(){
        CameraManager cameraManager = (CameraManager) getSystemService(Context.CAMERA_SERVICE);
        try{
            assert cameraManager != null;
            String cameraId = cameraManager.getCameraIdList()[0];
            cameraManager.setTorchMode(cameraId, false);
//            Toast.makeText(this, "FlashLight is OFF", Toast.LENGTH_SHORT).show();
        }
        catch(CameraAccessException e){
            Log.e("Camera Problem", "Cannot turn off camera flashlight");
        }
    }
}

