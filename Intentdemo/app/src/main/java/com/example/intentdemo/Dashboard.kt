package com.example.intentdemo

import android.Manifest
import android.content.ActivityNotFoundException
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.net.Uri
import android.os.BatteryManager
import android.os.Bundle
import android.provider.ContactsContract
import android.provider.MediaStore
import android.provider.Settings
import android.widget.Button
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import java.util.concurrent.TimeUnit

class Dashboard : AppCompatActivity() {

    private var miniPlayerDialog: AlertDialog? = null

    private val airplaneModeReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            if (intent?.action == Intent.ACTION_AIRPLANE_MODE_CHANGED) {
                val isAirplaneModeOn = intent.getBooleanExtra("state", false)
                if (isAirplaneModeOn) {
                    showAirplaneModeDialog("?? Airplane Mode was turned ON!")
                }
            }
        }
    }

    private val cameraLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == RESULT_OK) {
            Toast.makeText(this, "Image captured successfully", Toast.LENGTH_SHORT).show()
        }
    }

    private val requestPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted: Boolean ->
        if (isGranted) {
            openCamera()
        } else {
            Toast.makeText(this, "Camera permission required", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_dashboard)

        val btnBatteryInfo = findViewById<Button>(R.id.btnBatteryInfo)
        val contacts = findViewById<Button>(R.id.btnContacts)
        val dialer = findViewById<Button>(R.id.btnDialer)
        val google = findViewById<Button>(R.id.btnGoogle)
        val camera = findViewById<Button>(R.id.btnCamera)
        val btnStartWorker = findViewById<Button>(R.id.btnStartWorker)

        // Side-by-side Counter Service Buttons
        val btnStartService = findViewById<Button>(R.id.btnStartService)
        val btnStopService = findViewById<Button>(R.id.btnStopService)

        // Side-by-side Media Player Buttons
        val btnStartMusic = findViewById<Button>(R.id.btnStartMusic)
        val btnStopMusic = findViewById<Button>(R.id.btnStopMusic)

        val logout = findViewById<Button>(R.id.btnLogout)

        btnBatteryInfo.setOnClickListener { showBatteryDetails() }

        contacts.setOnClickListener {
            startActivity(Intent(Intent.ACTION_VIEW, ContactsContract.Contacts.CONTENT_URI))
        }

        dialer.setOnClickListener {
            startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:9876543210")))
        }

        google.setOnClickListener {
            startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://www.google.com")))
        }

        camera.setOnClickListener { checkAndLaunchCamera() }

        // 15-Minute Downloader WorkManager
        btnStartWorker.setOnClickListener {
            val pdfWorkRequest = PeriodicWorkRequestBuilder<BackgroundDownloader>(
                15, TimeUnit.MINUTES
            ).build()

            WorkManager.getInstance(this).enqueueUniquePeriodicWork(
                "PeriodicPDFDownloader",
                ExistingPeriodicWorkPolicy.UPDATE,
                pdfWorkRequest
            )

            Toast.makeText(this, "Downloader Scheduled (15-Min Interval)", Toast.LENGTH_SHORT).show()
        }

        // CounterService Listeners
        btnStartService.setOnClickListener {
            startService(Intent(this, CounterService::class.java))
            Toast.makeText(this, "Service Started (Check Logcat)", Toast.LENGTH_SHORT).show()
        }

        btnStopService.setOnClickListener {
            stopService(Intent(this, CounterService::class.java))
            Toast.makeText(this, "Service Stopped", Toast.LENGTH_SHORT).show()
        }

        // Media Player Listeners with Mini Player Popup
        btnStartMusic.setOnClickListener {
            startService(Intent(this, MediaPlayerService::class.java))
            showMiniPlayerDialog()
        }

        btnStopMusic.setOnClickListener {
            stopMusicPlayer()
        }

        logout.setOnClickListener { finish() }
    }

    private fun showMiniPlayerDialog() {
        miniPlayerDialog?.dismiss()

        miniPlayerDialog = AlertDialog.Builder(this)
            .setTitle("?? Small Media Player")
            .setMessage("? Now Playing: Default Ringtone\nLooping: Enabled\nStatus: Playing...")
            .setCancelable(false)
            .setPositiveButton("Stop Music") { dialog, _ ->
                stopMusicPlayer()
                dialog.dismiss()
            }
            .setNegativeButton("Minimize") { dialog, _ ->
                Toast.makeText(this, "Playing in background...", Toast.LENGTH_SHORT).show()
                dialog.dismiss()
            }
            .create()

        miniPlayerDialog?.show()
    }

    private fun stopMusicPlayer() {
        stopService(Intent(this, MediaPlayerService::class.java))
        miniPlayerDialog?.dismiss()
        Toast.makeText(this, "Media Player Stopped", Toast.LENGTH_SHORT).show()
    }

    override fun onResume() {
        super.onResume()
        registerReceiver(airplaneModeReceiver, IntentFilter(Intent.ACTION_AIRPLANE_MODE_CHANGED))
        checkInitialAirplaneStatus()
    }

    override fun onPause() {
        super.onPause()
        unregisterReceiver(airplaneModeReceiver)
    }

    override fun onDestroy() {
        super.onDestroy()
        miniPlayerDialog?.dismiss()
        // Stop downloading and background tasks when removed from recents/closed
        WorkManager.getInstance(this).cancelAllWork()
        stopService(Intent(this, CounterService::class.java))
        stopService(Intent(this, MediaPlayerService::class.java))
    }

    private fun checkInitialAirplaneStatus() {
        val isAirplaneModeOn = Settings.Global.getInt(
            contentResolver,
            Settings.Global.AIRPLANE_MODE_ON,
            0
        ) != 0

        if (isAirplaneModeOn) {
            showAirplaneModeDialog("?? Device is currently in Airplane Mode!")
        }
    }

    private fun showAirplaneModeDialog(message: String) {
        AlertDialog.Builder(this)
            .setTitle("Airplane Mode Alert")
            .setMessage(message)
            .setPositiveButton("OK", null)
            .show()
    }

    private fun checkAndLaunchCamera() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED) {
            openCamera()
        } else {
            requestPermissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    private fun openCamera() {
        val intent = Intent(MediaStore.ACTION_IMAGE_CAPTURE)
        try {
            cameraLauncher.launch(intent)
        } catch (e: ActivityNotFoundException) {
            Toast.makeText(this, "No camera app found on device", Toast.LENGTH_SHORT).show()
        }
    }

    private fun showBatteryDetails() {
        val batteryStatus: Intent? = registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
        if (batteryStatus == null) {
            Toast.makeText(this, "Unable to fetch battery status", Toast.LENGTH_SHORT).show()
            return
        }

        val level = batteryStatus.getIntExtra(BatteryManager.EXTRA_LEVEL, -1)
        val scale = batteryStatus.getIntExtra(BatteryManager.EXTRA_SCALE, -1)
        val batteryPct = if (level != -1 && scale != -1) (level / scale.toFloat() * 100).toInt() else -1

        val status = batteryStatus.getIntExtra(BatteryManager.EXTRA_STATUS, -1)
        val statusStr = when (status) {
            BatteryManager.BATTERY_STATUS_CHARGING -> "Charging"
            BatteryManager.BATTERY_STATUS_DISCHARGING -> "Discharging"
            BatteryManager.BATTERY_STATUS_FULL -> "Full"
            BatteryManager.BATTERY_STATUS_NOT_CHARGING -> "Not Charging"
            else -> "Unknown"
        }

        val chargePlug = batteryStatus.getIntExtra(BatteryManager.EXTRA_PLUGGED, -1)
        val plugSource = when (chargePlug) {
            BatteryManager.BATTERY_PLUGGED_AC -> "AC Charger"
            BatteryManager.BATTERY_PLUGGED_USB -> "USB Port"
            BatteryManager.BATTERY_PLUGGED_WIRELESS -> "Wireless"
            else -> "None (On Battery)"
        }

        val health = batteryStatus.getIntExtra(BatteryManager.EXTRA_HEALTH, -1)
        val healthStr = when (health) {
            BatteryManager.BATTERY_HEALTH_GOOD -> "Good"
            BatteryManager.BATTERY_HEALTH_OVERHEAT -> "Overheat"
            BatteryManager.BATTERY_HEALTH_DEAD -> "Dead"
            BatteryManager.BATTERY_HEALTH_OVER_VOLTAGE -> "Over Voltage"
            BatteryManager.BATTERY_HEALTH_COLD -> "Cold"
            else -> "Unknown"
        }

        val voltage = batteryStatus.getIntExtra(BatteryManager.EXTRA_VOLTAGE, -1)
        val temperature = batteryStatus.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, -1) / 10.0
        val tech = batteryStatus.getStringExtra(BatteryManager.EXTRA_TECHNOLOGY) ?: "Unknown"

        val message = """
            ? Battery Level: $batteryPct%
            ? Charging Status: $statusStr
            ? Power Source: $plugSource
            ? Health: $healthStr
            ? Voltage: $voltage mV
            ? Temperature: $temperature �C
            ? Technology: $tech
        """.trimIndent()

        AlertDialog.Builder(this)
            .setTitle("Complete Battery Information")
            .setMessage(message)
            .setPositiveButton("OK", null)
            .show()
    }
}