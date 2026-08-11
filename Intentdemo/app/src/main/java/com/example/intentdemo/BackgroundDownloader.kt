package com.example.intentdemo

import android.app.DownloadManager
import android.content.Context
import android.net.Uri
import android.os.Environment
import android.os.Handler
import android.os.Looper
import android.util.Log
import android.widget.Toast
import androidx.work.Worker
import androidx.work.WorkerParameters

class BackgroundDownloader(context: Context, params: WorkerParameters) : Worker(context, params) {

    override fun doWork(): Result {
        Log.d("BackgroundDownloader", "15-Minute PDF Downloader triggered...")

        return try {
            val pdfUrl = "https://www.w3.org/WAI/ER/tests/xhtml/testfiles/resources/pdf/dummy.pdf"

            val request = DownloadManager.Request(Uri.parse(pdfUrl))
                .setTitle("Periodic PDF Download")
                .setDescription("Downloading PDF every 15 minutes")
                .setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
                .setDestinationInExternalPublicDir(
                    Environment.DIRECTORY_DOWNLOADS,
                    "downloaded_doc_${System.currentTimeMillis()}.pdf"
                )

            val downloadManager = applicationContext.getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager
            downloadManager.enqueue(request)

            Handler(Looper.getMainLooper()).post {
                Toast.makeText(applicationContext, "PDF Download Started", Toast.LENGTH_SHORT).show()
            }

            Result.success()
        } catch (e: Exception) {
            Log.e("BackgroundDownloader", "PDF download failed", e)
            Result.failure()
        }
    }
}