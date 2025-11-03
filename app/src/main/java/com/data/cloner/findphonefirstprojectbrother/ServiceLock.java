package com.data.cloner.findphonefirstprojectbrother;

import android.app.Notification;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.app.admin.DevicePolicyManager;
import android.content.ComponentName;
import android.content.Intent;
import android.content.res.Resources;
import android.os.Build;
import android.os.IBinder;
import android.widget.Toast;

import androidx.annotation.RequiresApi;
import androidx.core.app.NotificationCompat;

public class ServiceLock extends Service {
    @Override
    public void onCreate() {
        try {
            ComponentName cn = new ComponentName(this, ReceiverAdminLocker.class);
            DevicePolicyManager mgr =
                    (DevicePolicyManager) getSystemService(DEVICE_POLICY_SERVICE);

            if (mgr.isAdminActive(cn)) {
                int msgId;
                if (mgr.isActivePasswordSufficient()) {
                    msgId = R.string.compliant;
                } else {
                    msgId = R.string.not_compliant;
                }
//                Toast.makeText(this, msgId, Toast.LENGTH_LONG).show();
            }
        } catch (Resources.NotFoundException e) {
            e.printStackTrace();
        }

    }

    @RequiresApi(api = Build.VERSION_CODES.O)
    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {

        final Intent mainIntent = new Intent(AppClass.getAppContext(), MainActivityLocker.class);
        final PendingIntent pReceiverIntent = PendingIntent.getActivity(AppClass.getAppContext(), 1, mainIntent,PendingIntent.FLAG_IMMUTABLE);

        final Intent killIntent = new Intent(AppClass.getAppContext(), ServiceLock.class);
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

        try {
            ComponentName cn = new ComponentName(this, ReceiverAdminLocker.class);
            DevicePolicyManager mgr =
                    (DevicePolicyManager) getSystemService(DEVICE_POLICY_SERVICE);

            if (mgr.isAdminActive(cn)) {
                int msgId;

                if (mgr.isActivePasswordSufficient()) {
                    msgId = R.string.compliant;
                } else {
                    msgId = R.string.not_compliant;
                }
//                Toast.makeText(this, msgId, Toast.LENGTH_SHORT).show();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
//        return START_STICKY;
    return START_REDELIVER_INTENT;
    }

    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }

    @Override
    public void onDestroy() {
        Toast.makeText(this, "service done", Toast.LENGTH_SHORT).show();
    }

    @Override
    public boolean stopService(Intent name) {
        stopForeground(true);
        stopSelf();
        final NotificationManager notificationManager = (NotificationManager) getSystemService(NOTIFICATION_SERVICE);
        notificationManager.cancel(1);
        return super.stopService(name);
    }
}
