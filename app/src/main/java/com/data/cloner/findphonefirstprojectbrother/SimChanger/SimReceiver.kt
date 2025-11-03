package com.data.cloner.findphonefirstprojectbrother.SimChanger

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.media.MediaPlayer
import android.widget.Toast
import com.data.cloner.findphonefirstprojectbrother.R

class SimReceiver : BroadcastReceiver() {
    private val TAG = "SimChangeReceiver"
    var mp: MediaPlayer? = null
    // This is where you'll be receiving the SIM_STATE_CHANGE intent.
    override fun onReceive(p00: Context?, p11: Intent?) {
        var state = ""
        if (p11 != null) {
            state = p11.extras?.getString("ll").toString()
            Toast.makeText(p00, "SIM State Change Detected - $state", Toast.LENGTH_SHORT).show()
            mp = MediaPlayer.create(p00, R.raw.sound)
            mp?.start()
        }else {
            mp?.stop()
        }
    }
}