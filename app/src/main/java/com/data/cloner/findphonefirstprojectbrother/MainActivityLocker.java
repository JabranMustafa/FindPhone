package com.data.cloner.findphonefirstprojectbrother;

import androidx.annotation.RequiresApi;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatButton;

import android.app.Dialog;
import android.app.admin.DevicePolicyManager;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.Toast;

import com.data.cloner.findphonefirstprojectbrother.databinding.ActivityMainLockerBinding;
import com.google.android.gms.ads.AdRequest;
import com.google.android.gms.ads.AdView;

public class MainActivityLocker extends AppCompatActivity {
    ActivityMainLockerBinding activityMainLockerBinding;
    AdRequest adRequest;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        activityMainLockerBinding = ActivityMainLockerBinding.inflate((getLayoutInflater()));
        View view = activityMainLockerBinding.getRoot();
        setContentView(view);
        adRequest = new AdRequest.Builder().build();
        AdView mAdView;
        mAdView = findViewById(R.id.adView);
        mAdView.loadAd(adRequest);

//        getSupportActionBar().hide();
       activityMainLockerBinding.imBack.setOnClickListener(new View.OnClickListener() {
           @Override
           public void onClick(View view) {
               Intent intent = new Intent(MainActivityLocker.this,MainActivity.class);
               startActivity(intent);
           }
       });
        activityMainLockerBinding.activateLocker.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                ComponentName cn = null;
                DevicePolicyManager mgr =
                        null;
                try {
                    cn = new ComponentName(MainActivityLocker.this, ReceiverAdminLocker.class);
                    mgr = (DevicePolicyManager) getSystemService(DEVICE_POLICY_SERVICE);

                if (mgr.isAdminActive(cn)) {
                    Toast.makeText(MainActivityLocker.this, "already active", Toast.LENGTH_SHORT).show();
                }else {
                    launchDismissDlg();
                }
            }catch (Exception e) {
                    e.printStackTrace();
                }
            }
        });

        activityMainLockerBinding.deactivateLocker.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                ComponentName devAdminReceiver = new ComponentName(MainActivityLocker.this, ReceiverAdminLocker.class);
                DevicePolicyManager mDPM = (DevicePolicyManager) getSystemService(Context.DEVICE_POLICY_SERVICE);
                mDPM.removeActiveAdmin(devAdminReceiver);
                Intent intent = new Intent(MainActivityLocker.this, ServiceLock.class);
                stopService(intent);
            }
        });

    }

    private void DeviceAdmin() {
        try {

            ComponentName cn = new ComponentName(this, ReceiverAdminLocker.class);
            DevicePolicyManager mgr =
                    (DevicePolicyManager) getSystemService(DEVICE_POLICY_SERVICE);
            Intent intent22 = new Intent(MainActivityLocker.this, ServiceLock.class);
            startService(intent22);
            if (mgr.isAdminActive(cn)) {
                int msgId;
                Toast.makeText(this, "already active", Toast.LENGTH_SHORT).show();
                if (mgr.isActivePasswordSufficient()) {
                    msgId = R.string.compliant;
                } else {
                  msgId = R.string.not_compliant;
                }
//                Toast.makeText(this, +msgId, Toast.LENGTH_SHORT).show();
            } else {
                Intent intent = new Intent(DevicePolicyManager.ACTION_ADD_DEVICE_ADMIN);
                intent.putExtra(DevicePolicyManager.EXTRA_DEVICE_ADMIN, cn);
                intent.putExtra(DevicePolicyManager.EXTRA_ADD_EXPLANATION,
                        getString(R.string.device_admin_explanation));
                startActivity(intent);

            }
            finish();

        } catch (Exception e) {

        }
    }

    private void launchDismissDlg() {
        Dialog dialog;
        dialog = new Dialog(MainActivityLocker.this, android.R.style.Theme_Dialog);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setContentView(R.layout.dialogue_for_locker2);
        dialog.setCanceledOnTouchOutside(true);

        AppCompatButton no = (AppCompatButton) dialog.findViewById(R.id.no);
        AppCompatButton yes = (AppCompatButton) dialog.findViewById(R.id.yes);

        no.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                dialog.dismiss();
            }
        });

        yes.setOnClickListener(new View.OnClickListener() {
            @RequiresApi(api = Build.VERSION_CODES.O)
            @Override
            public void onClick(View v) {
                int greenColorValue = Color.parseColor("#273488");
                int i = 1;
                DeviceAdmin();
//                Intent intent = new Intent(MainActivityLocker.this, ServiceLock.class);
//                startService(intent);
                dialog.dismiss();
            }
        });
        dialog.setCanceledOnTouchOutside(false);
        dialog.getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_ALWAYS_HIDDEN);
        dialog.getWindow().setLayout(WindowManager.LayoutParams.MATCH_PARENT, WindowManager.LayoutParams.WRAP_CONTENT);
        dialog.show();
    }
}