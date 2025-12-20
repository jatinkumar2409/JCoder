package com.example.utils.postUtils

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.IBinder
import android.util.Log
import androidx.core.app.NotificationCompat
import com.example.utils.R
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import java.io.File
import java.util.ArrayList

class PostUploadService : Service(){
    override fun onBind(p0: Intent?): IBinder? = null
    var scope = CoroutineScope(Dispatchers.IO)
    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val nm = getSystemService(NOTIFICATION_SERVICE) as NotificationManager
        val caption = intent?.getStringExtra("caption") ?: ""
        val tags = intent?.getStringExtra("tags") ?: ""
        val token = intent?.getStringExtra("token") ?: ""
        val filePaths = intent?.getStringArrayListExtra("urisAsString") ?: ArrayList()
        val contentType = intent?.getStringExtra("contentType") ?: ""
        val uris = filePaths.map { Uri.parse(it) }

        Log.d("PostUploadService", "startForeground called")
        Log.d("token" , "token is $token")
        createNotificationChannel()
        try {
            startForeground(1 , showNotification("Uploading Post" , true ,true))
            Log.d("PostUploadService", "startForeground completed")
        }catch (e : Exception){
            Log.d("tag" , " fore exception is ${e.message}")
        }
        Log.d("PostUploadService", "Service started with intent: $caption")
        if(contentType == "video") scope = CoroutineScope(Dispatchers.Main)
       scope.launch {
            try {
                val files = filePaths.map { File(it) }
                Log.d("PostUploadService", files.joinToString())
                    val resp = PostUploader.uplaodPost(uris, caption, tags, token , contentType)
                    if (resp.isNotEmpty()) {
                        nm.notify(2, showNotification(resp, false, false))
                        stopForeground(STOP_FOREGROUND_REMOVE)
                        stopSelf()
                    }
            }catch (e : Exception){
                Log.d("tag" , "exception is ${e.message}")
                nm.notify(2 , showNotification("Upload failed" , false , false))
                stopForeground(STOP_FOREGROUND_REMOVE)
                stopSelf()
            }
        }
        return START_STICKY
    }

    override fun onDestroy() {
        Log.d("PostUploadService", "startForeground destroyed")
        super.onDestroy()
        scope.cancel()
    }
   private fun showNotification(text : String , isLooping : Boolean , setOngoing : Boolean) : Notification{
       Log.d("PostUploadService", "Notification is calling")
       return NotificationCompat.Builder(this , "postUpload")
           .setContentTitle("Uploading Post")
           .setContentText(text)
           .setSmallIcon(R.drawable.baseline_upload_24)
           .setProgress(0 , 0 , isLooping)
           .setOngoing(setOngoing)
           .build()

   }
    fun createNotificationChannel(){
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                "postUpload",
                "Uploads",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Background uploads"
                setShowBadge(false)
            }

            val manager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            manager.createNotificationChannel(channel)
        }
    }
}