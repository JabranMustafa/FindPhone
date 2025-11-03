package com.data.cloner.findphonefirstprojectbrother;

import android.app.Application;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.content.Context;
import android.os.Build;

public class AppClass extends Application {

    public static final String CHANNEL_ID_1 = "channel1";
    public static final String CHANNEL_ID_2 = "channel2";
    public static final String ACTION_STOP = "kill";
    private static Application context;

    public static Context getAppContext() {
        return AppClass.context;
    }

    @Override
    protected void attachBaseContext(Context base) {
        super.attachBaseContext(base);
    }

    @Override
    public void onCreate() {
        super.onCreate();
        this.context = this;
        getNotification();
    }

    private void getNotification() {

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel nc1 = new NotificationChannel
                    (CHANNEL_ID_1, "Channel1", NotificationManager.IMPORTANCE_HIGH);
            nc1.setDescription("Notification channel 1");

            NotificationChannel nc2 = new NotificationChannel
                    (CHANNEL_ID_2, "Channel2", NotificationManager.IMPORTANCE_HIGH);
            nc1.setDescription("Notification channel 2");

            NotificationManager notificationManager = getSystemService(NotificationManager.class);
            notificationManager.createNotificationChannel(nc1);
            notificationManager.createNotificationChannel(nc2);
        }
    }
}


