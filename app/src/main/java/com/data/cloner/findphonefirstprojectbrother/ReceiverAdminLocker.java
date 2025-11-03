package com.data.cloner.findphonefirstprojectbrother;

import android.app.admin.DeviceAdminReceiver;
import android.app.admin.DevicePolicyManager;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.media.MediaPlayer;
import android.util.Log;
import android.widget.Toast;

import androidx.annotation.NonNull;

public class ReceiverAdminLocker extends DeviceAdminReceiver {
    @Override
    public void onEnabled(Context ctxt, Intent intent) {
        try {
            ComponentName cn = new ComponentName(ctxt, ReceiverAdminLocker.class);
            DevicePolicyManager mgr =
                    (DevicePolicyManager) ctxt.getSystemService(Context.DEVICE_POLICY_SERVICE);
            mgr.setPasswordQuality(cn,
                    DevicePolicyManager.PASSWORD_QUALITY_ALPHANUMERIC);

            onPasswordChanged(ctxt, intent);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Override
    public void onPasswordChanged(Context ctxt, Intent intent) {
        DevicePolicyManager mgr =
                (DevicePolicyManager) ctxt.getSystemService(Context.DEVICE_POLICY_SERVICE);
//        int msgId;
        if (mgr.isActivePasswordSufficient()) {
            Toast.makeText(ctxt, "Your password is compliant!", Toast.LENGTH_SHORT).show();
        } else {
            Toast.makeText(ctxt, "Your password is not compliant! Submit to my authority!", Toast.LENGTH_SHORT).show();
        }

//            msgId = R.string.not_compliant;
        }


    @Override
    public void onPasswordFailed(Context ctxt, Intent intent) {
        DevicePolicyManager mgr = (DevicePolicyManager) ctxt.getSystemService(Context.DEVICE_POLICY_SERVICE);
        int no = mgr.getCurrentFailedPasswordAttempts();

        if (no >= 2) {
            Log.i("tset", "this is not working :" + no);
            MediaPlayer mp = MediaPlayer.create(ctxt, R.raw.sound);
            mp.start();
        }
    }

    @Override
    public void onPasswordSucceeded(Context ctxt, Intent intent) {
        Toast.makeText(ctxt, "Correct Password", Toast.LENGTH_SHORT).show();
        MediaPlayer mp = MediaPlayer.create(ctxt, R.raw.sound);
        mp.stop();
    }

    @Override
    public void onDisabled(@NonNull Context context, @NonNull Intent intent) {
        super.onDisabled(context, intent);
        ComponentName devAdminReceiver = new ComponentName(context, ReceiverAdminLocker.class);
        DevicePolicyManager dpm = (DevicePolicyManager) context.getSystemService(Context.DEVICE_POLICY_SERVICE);
        dpm.removeActiveAdmin(devAdminReceiver);
    }
}
