package com.example.intentdemo

import android.app.Service
import android.content.Intent
import android.os.IBinder
import android.util.Log
import java.util.Timer
import java.util.TimerTask

class SimpleService : Service() {
    private var timerObject: Timer? = null
    private var counter = 0
    private var isStarted = false

    override fun onBind(intent: Intent?): IBinder? {
        return null
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if(isStarted){
            Log.d("Service Log", "Service already running")
        }else{
            isStarted = true
            timerObject = Timer()
            timerObject?.schedule(object : TimerTask() {
                override fun run() {
                    counter++
                    Log.d("Service Log", "Counter Value: $counter")
                }
            }, 0, 1000)

        }


        return START_STICKY
    }

    override fun onDestroy() {
        super.onDestroy()
        timerObject?.cancel()
        timerObject = null
        isStarted = false
        Log.d("Service Log", "Service Destroyed")
    }
}
