package com.data.cloner.findphonefirstprojectbrother.SimChanger

import android.app.Notification
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Intent
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import com.data.cloner.findphonefirstprojectbrother.AppClass
import com.data.cloner.findphonefirstprojectbrother.R

class SimChangeService : Service() {
    private var builder: Notification.Builder? = null
    override fun onStartCommand(intent: Intent, flags: Int, startId: Int): Int {

        val mainIntent = Intent(this, SimChangerHomeActivity::class.java)
        val pReceiverIntent = PendingIntent.getActivity(this, 1, mainIntent, PendingIntent.FLAG_IMMUTABLE)
        val killIntent = Intent(this, SimChangeService::class.java)
        killIntent.action = AppClass.ACTION_STOP
        val pKill =
            PendingIntent.getService(this, 1, killIntent, PendingIntent.FLAG_IMMUTABLE)
        val builder = Notification.Builder(this)
            .setSmallIcon(R.drawable.appicon)
            .setOngoing(true)
            .setContentTitle("Sim Changer")
            .setContentText("Never lose your phone again..")
            .setContentIntent(pReceiverIntent)
            .addAction(R.drawable.appicon, "Stop", pKill)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val notification = NotificationCompat.Builder(this, AppClass.CHANNEL_ID_2)
                .setSmallIcon(R.drawable.appicon)
                .setOngoing(true)
                .setContentTitle("SimChanger")
                .setContentText("Never lose your phone again..")
//                .addAction(R.drawable.appicon, "Stop", pKill)
                .setContentIntent(pReceiverIntent)
                .setPriority(NotificationCompat.PRIORITY_DEFAULT)
                .build()
            startForeground(1, notification)
        } else {
            val notification = builder.build()
            startForeground(1, notification)
        }


//        return START_NOT_STICKY
        return START_REDELIVER_INTENT
    }

    override fun onBind(intent: Intent): IBinder? {
        return null
    }

/*    override fun onLowMemory() {  // rem this if you want it always----
        stopSelf()
        super.onLowMemory()
    }*/

    override fun stopService(name: Intent): Boolean {
        stopForeground(true)
//        stopSelf()
        val notificationManager = getSystemService(NOTIFICATION_SERVICE) as NotificationManager
        notificationManager.cancel(1)
        return super.stopService(name)
    }

    override fun onDestroy() {
        super.onDestroy()
        // just to make sure the service really stops
        stopForeground(true)
        stopSelf()
    }



}