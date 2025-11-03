package com.data.cloner.findphonefirstprojectbrother.SimChanger

import android.Manifest
import android.content.ComponentName
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.telephony.SubscriptionManager
import android.view.View
import android.widget.Toast
import androidx.annotation.RequiresPermission
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import com.data.cloner.findphonefirstprojectbrother.MainActivity
import com.data.cloner.findphonefirstprojectbrother.R
import com.data.cloner.findphonefirstprojectbrother.databinding.ActivitySimChangerHomeBinding
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.AdView


class SimChangerHomeActivity : AppCompatActivity() {
    private lateinit var binding: ActivitySimChangerHomeBinding
    var score: Int = 1
    var adRequest: AdRequest? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySimChangerHomeBinding.inflate(layoutInflater)
        setContentView(binding.root)
        adRequest = AdRequest.Builder().build()
        val mAdView: AdView
        mAdView = findViewById(R.id.adView)
        mAdView.loadAd(adRequest!!)

//        getSupportActionBar().hide();
        binding.imBack.setOnClickListener(View.OnClickListener {
            val intent = Intent(this@SimChangerHomeActivity, MainActivity::class.java)
            startActivity(intent)
        })
        binding.btnStart.setOnClickListener {
            if (Build.VERSION.SDK_INT > Build.VERSION_CODES.LOLLIPOP_MR1) {
                requestPermissionForReadPhoneState()
                val pm: PackageManager = this@SimChangerHomeActivity.packageManager
                val componentName = ComponentName(
                    this@SimChangerHomeActivity,
                    SimReceiver::class.java
                )
                pm.setComponentEnabledSetting(
                    componentName, PackageManager.COMPONENT_ENABLED_STATE_ENABLED,
                    PackageManager.DONT_KILL_APP
                )
                Toast.makeText(applicationContext, "activated", Toast.LENGTH_LONG).show()
            } else {
                setUpViews()
            }

        }
        binding.btnStop.setOnClickListener(View.OnClickListener {
            score = 12
            stopService(Intent(this, SimChangeService::class.java))
            val pm: PackageManager = this@SimChangerHomeActivity.getPackageManager()
            val componentName = ComponentName(
                this@SimChangerHomeActivity,
                SimReceiver::class.java
            )
            pm.setComponentEnabledSetting(
                componentName, PackageManager.COMPONENT_ENABLED_STATE_DISABLED,
                PackageManager.DONT_KILL_APP
            )
            Toast.makeText(applicationContext, "cancelled", Toast.LENGTH_LONG).show()
        })
        setUpClickListeners()
    }

    private fun setUpViews() {
        val sharedPreferences = getSharedPreferences("simData", MODE_PRIVATE)
        val simData = sharedPreferences.getStringSet("simData", setOf())
        if (simData != null) {
            if (simData.isNotEmpty() && simData.size >= 1) {
                binding.btnStart.visibility = View.GONE
//                binding.tickMark.visibility = View.VISIBLE
            }
        }
    }

    private fun setUpClickListeners() {
        binding.btnLogin.setOnClickListener {
            if (ActivityCompat.checkSelfPermission(
                    this,
                    Manifest.permission.READ_PHONE_STATE
                ) != PackageManager.PERMISSION_GRANTED
            ) {
                Toast.makeText(this, "Permission not granted", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            saveSimDataInSharedPreferences()
        }

        binding.btnReset.setOnClickListener {
            saveSimDataInSharedPreferences()
        }
    }

    @RequiresPermission(Manifest.permission.READ_PHONE_STATE)
    private fun saveSimDataInSharedPreferences() {
        val subscriptionManager = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            getSystemService(SubscriptionManager::class.java)
        } else {
            TODO("VERSION.SDK_INT < M")
        }
        val infoList = subscriptionManager?.activeSubscriptionInfoList

        val sharedPreferences = getSharedPreferences("simData", MODE_PRIVATE)
        val editor = sharedPreferences.edit()

        if (infoList != null) {
            when (infoList.size) {
                0 -> {
                    editor.putStringSet("simData", setOf())
                    Toast.makeText(this, "No SIM Card Detected", Toast.LENGTH_SHORT).show()
                }
                1 -> {
                    binding.btnStart.visibility = View.VISIBLE
//                    binding.tickMark.visibility = View.VISIBLE
                    binding.btnReset.visibility = View.GONE
                    editor.putStringSet("simData", setOf(infoList[0].subscriptionId.toString()))
                    Toast.makeText(this, "1 SIM Card Detected", Toast.LENGTH_SHORT).show()
                }
                2 -> {
                    binding.btnStart.visibility = View.VISIBLE
//                    binding.tickMark.visibility = View.VISIBLE
                    binding.btnReset.visibility = View.GONE
                    editor.putStringSet(
                        "simData",
                        setOf(
                            infoList[0].subscriptionId.toString(),
                            infoList[1].subscriptionId.toString()
                        )
                    )
                    Toast.makeText(this, "2 SIM Cards Detected", Toast.LENGTH_SHORT).show()
                }
                else -> {
                    editor.putStringSet("simData", setOf())
                    Toast.makeText(
                        this,
                        "More Than 2 SIM Card Detected, Ignored for Now",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
        } else {
            // Storing Empty Set in Shared Preferences
            editor.putStringSet("simData", setOf())
            Toast.makeText(this, "No SIM Card Detected/No Permission", Toast.LENGTH_SHORT).show()
        }
        editor.apply()
    }


    @RequiresPermission(Manifest.permission.READ_PHONE_STATE)
    private fun simDataObserver() {
        startService(Intent(this, SimChangeService::class.java))
        val subscriptionManager = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            getSystemService(SubscriptionManager::class.java)
        } else {
            TODO("VERSION.SDK_INT < M")
        }
        val infoList = subscriptionManager?.activeSubscriptionInfoList
        var currSet = setOf<String>()
        if (infoList != null) {
            for (info in infoList)
                currSet = currSet.plus(info.subscriptionId.toString())
        }

        val sharedPreferences = getSharedPreferences("simData", MODE_PRIVATE)
        val prevInfoList = sharedPreferences.getStringSet("simData", setOf())

        if (prevInfoList == null || infoList == null || infoList.size == 0) {
            // Could happen if no SIM detected or if the user had logged in prior to setting SIM state.
            Toast.makeText(applicationContext, "LOGOUT USER, NO SIM DETECTED", Toast.LENGTH_SHORT)
                .show()
//            binding.btnReset.visibility = View.VISIBLE
//            binding.tickMark.visibility = View.GONE
        } else {
            for (prevInfo in prevInfoList) {
                if (prevInfo !in currSet) {
                    Toast.makeText(
                        applicationContext,
                        "LOGOUT USER, NO SIM DETECTED",
                        Toast.LENGTH_SHORT
                    ).show()
//                    binding.btnReset.visibility = View.VISIBLE
//                    binding.tickMark.visibility = View.GONE
                }
            }
        }
    }

    private fun requestPermissionForReadPhoneState() {
        if (if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                checkSelfPermission(Manifest.permission.READ_PHONE_STATE) != PackageManager.PERMISSION_GRANTED
            } else {
                TODO("VERSION.SDK_INT < M")
            }
        ) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                requestPermissions(arrayOf(Manifest.permission.READ_PHONE_STATE), 1)
            }
        } else {
            simDataObserver()
        }
    }

    override fun onStop() {
        super.onStop()
        if (score == 12) {
            stopService(Intent(this, SimChangeService::class.java))
        }
    }

    override fun onPause() {
        super.onPause()
        if (score == 12) {
            stopService(Intent(this, SimChangeService::class.java))
        }
    }
}