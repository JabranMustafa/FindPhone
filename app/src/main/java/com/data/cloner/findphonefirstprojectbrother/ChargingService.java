package com.data.cloner.findphonefirstprojectbrother;

import static com.data.cloner.findphonefirstprojectbrother.ChargingService.mediaPlayer;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.media.MediaPlayer;
import android.os.Build;
import android.os.IBinder;
import android.telephony.TelephonyManager;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.annotation.RequiresApi;
import androidx.core.app.NotificationCompat;

import java.io.IOException;

public class ChargingService extends Service {
    private static final int NOTIF_ID = 1;
    private static final String NOTIF_CHANNEL_ID = "AppNameBackgroundService";
    public static MediaPlayer mediaPlayer = new MediaPlayer();
    WindowForTouch window;
    TelephonyManager telMgr;

    @Nullable
    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }

    @Override
    public void onCreate() {
        mediaPlayer = MediaPlayer.create(this, R.raw.sound);
        window = new WindowForTouch(this);
//     telMgr = (TelephonyManager) getSystemService(Context.TELEPHONY_SERVICE);

    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        super.onStartCommand(intent, flags, startId);

            String chargingValue = intent.getStringExtra("charging");
            String overlayVal = intent.getStringExtra("overlay");
            String overlayStop = intent.getStringExtra("overlayStop");
            String simRemove = intent.getStringExtra("removal");

            if (chargingValue != null) {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
//                    startForeground();
                    notification();
                }
                ChargeDetection chargeDetector = new ChargeDetection(); //This is the name of the class at the bottom of this code.
                IntentFilter filter = new IntentFilter();
                filter.setPriority(IntentFilter.SYSTEM_HIGH_PRIORITY);
                filter.addAction(Intent.ACTION_POWER_CONNECTED);
                filter.addAction(Intent.ACTION_POWER_DISCONNECTED);
                this.registerReceiver(chargeDetector, filter);

            } else if (overlayVal != null) {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
//                    startForeground();
                    notification();

                }
                window.open();

            } else if (overlayStop != null) {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
//                    startForeground();
                    notification();

                }
                window.mediaPlayer.setLooping(false);
                window.mediaPlayer.stop();
            } else if (simRemove != null) {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
//                    startForeground();
                    notification();
                }
                IntentFilter filter = new IntentFilter();
                filter.addAction("android.provider.Telephony.SMS_RECEIVED");
                filter.addAction(TelephonyManager.ACTION_PHONE_STATE_CHANGED);
   /*     filter.addAction("name"); //further more
        filter.addAction("your_action_strings");*/

            }
        return START_NOT_STICKY;
    }


    @Override
    public void onDestroy() {
        stopForeground(true);
        if (mediaPlayer.isPlaying()) {
            mediaPlayer.stop();
            mediaPlayer.setLooping(false);
            window.mediaPlayer.stop();
        } else {
            mediaPlayer.stop();
            mediaPlayer.setLooping(false);
            window.mediaPlayer.stop();
        }


    }

    @RequiresApi(api = Build.VERSION_CODES.M)
    private void startForeground() {
        createNotificationChannel();
        Intent notificationIntent = new Intent(this, MainActivity.class);
        PendingIntent pendingIntent = PendingIntent.getActivity(this, 0,
                notificationIntent, PendingIntent.FLAG_IMMUTABLE);

        startForeground(NOTIF_ID, new NotificationCompat.Builder(this,
                NOTIF_CHANNEL_ID) // don't forget create a notification channel first
                .setOngoing(true)
                .setSmallIcon(R.drawable.appicon)
                .setContentTitle(getString(R.string.app_name))
                .setContentText("Background service is running")
                .setContentIntent(pendingIntent)
                .build());
    }

    private void createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel serviceChannel = new NotificationChannel(
                    NOTIF_CHANNEL_ID,
                    "Foreground Service Channel",
                    NotificationManager.IMPORTANCE_DEFAULT
            );
            NotificationManager manager = getSystemService(NotificationManager.class);
            manager.createNotificationChannel(serviceChannel);
        }
    }
    private void notification(){
        final Intent mainIntent = new Intent(AppClass.getAppContext(), ChargingService.class);
        final PendingIntent pReceiverIntent = PendingIntent.getActivity(AppClass.getAppContext(), 1, mainIntent,PendingIntent.FLAG_IMMUTABLE);

        final Intent killIntent = new Intent(AppClass.getAppContext(), ChargingService.class);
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
    }

}

class ChargeDetection extends BroadcastReceiver {
    @Override
    public void onReceive(Context context, Intent intent) {
        final String action = intent.getAction();
        if (action.equals(Intent.ACTION_POWER_DISCONNECTED)) {
            mediaPlayer.start();
            mediaPlayer.setLooping(true);
            Toast.makeText(context, "charging is disconnect", Toast.LENGTH_SHORT).show();
        } else if (action.equals(Intent.ACTION_POWER_CONNECTED)) {
            mediaPlayer.stop();
            mediaPlayer.setLooping(false);
            try {
                mediaPlayer.prepare();
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }


}
