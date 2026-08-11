package com.example.intentdemo
import android.app.Service
import android.content.Intent
import android.os.IBinder
import android.util.Log
class CounterService : Service() {
    companion object {
        private const val TAG = "CounterService"
        const val ACTION_COUNTER_UPDATE = "com.example.intentdemo.COUNTER_UPDATED"
        const val EXTRA_COUNTER_VALUE = "counter_value"
    }
    private var counter = 0
    private var isRunning = false
    private var thread: Thread? = null
    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (!isRunning) {
            isRunning = true
            thread = Thread {
                while (isRunning) {
                    counter++
                    Log.d(TAG, "Counter Value = $counter")
                    val broadcastIntent = Intent(ACTION_COUNTER_UPDATE).apply {
                        putExtra(EXTRA_COUNTER_VALUE, counter)
                        setPackage(packageName)
                    }
                    sendBroadcast(broadcastIntent)
                    try {
                        Thread.sleep(1000)   // 1 second delay
                    } catch (e: InterruptedException) {
                        break
                    }
                }
            }
            thread?.start()
        }
        return START_STICKY
    }
    override fun onDestroy() {
        super.onDestroy()
        isRunning = false
        thread?.interrupt()
        Log.d(TAG, "Service Stopped")
    }
    override fun onBind(intent: Intent?): IBinder? {
        return null
    }
}