package com.screenmirror.remotetv.smartremotecontrol.service

import android.app.*
import com.screenmirror.remotetv.smartremotecontrol.R
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.PixelFormat
import android.hardware.display.DisplayManager
import android.hardware.display.VirtualDisplay
import android.media.Image
import android.media.ImageReader
import android.media.projection.MediaProjection
import android.media.projection.MediaProjectionManager
import android.os.IBinder
import android.util.DisplayMetrics
import android.view.WindowManager
import androidx.core.app.NotificationCompat
import java.io.ByteArrayOutputStream
import java.nio.ByteBuffer
import androidx.core.graphics.createBitmap

class ScreenRecorderService : Service() {
    private var mediaProjection: MediaProjection? = null
    private var virtualDisplay: VirtualDisplay? = null
    private var imageReader: ImageReader? = null
    private var mirrorWebServer: MirrorWebServer? = null
    private var handlerThread: android.os.HandlerThread? = null
    private var handler: android.os.Handler? = null

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == "STOP") {
            stopSelf()
            return START_NOT_STICKY
        }

        val resultCode = intent?.getIntExtra("code", -1) ?: -1
        val resultData: Intent? = intent?.getParcelableExtra("data")

        if (resultCode == Activity.RESULT_OK && resultData != null) {
            createNotificationChannel()
            val notification = NotificationCompat.Builder(this, "screen_mirror")
                .setContentTitle(getString(R.string.service_screen_mirroring_title))
                .setContentText(getString(R.string.service_screen_mirroring_text))
                .setSmallIcon(android.R.drawable.ic_menu_camera)
                .build()
            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.Q) {
                startForeground(1, notification, android.content.pm.ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PROJECTION)
            } else {
                startForeground(1, notification)
            }

            startMirroring(resultCode, resultData)
        }

        return START_NOT_STICKY
    }

        private fun startMirroring(resultCode: Int, resultData: Intent) {
        val projectionManager = getSystemService(MEDIA_PROJECTION_SERVICE) as MediaProjectionManager
        
        try {
            mediaProjection = projectionManager.getMediaProjection(resultCode, resultData)
        } catch (e: SecurityException) {
            stopSelf()
            return
        }

        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            mediaProjection?.registerCallback(object : MediaProjection.Callback() {
                override fun onStop() {
                    stopSelf()
                }
            }, null)
        }

        val windowManager = getSystemService(WINDOW_SERVICE) as WindowManager
        val metrics = DisplayMetrics()
        windowManager.defaultDisplay.getMetrics(metrics)
        
        // Scale down to save bandwidth and CPU (720p)
        val density = metrics.densityDpi
        val width = 720
        val height = (metrics.heightPixels * (720f / metrics.widthPixels)).toInt()

        imageReader = ImageReader.newInstance(width, height, PixelFormat.RGBA_8888, 2)
        virtualDisplay = mediaProjection?.createVirtualDisplay(
            "ScreenMirror",
            width, height, density,
            DisplayManager.VIRTUAL_DISPLAY_FLAG_AUTO_MIRROR,
            imageReader?.surface, null, null
        )

        mirrorWebServer = MirrorWebServer(8080)
        try {
            mirrorWebServer?.start()
        } catch (e: Exception) {
            e.printStackTrace()
        }

        handlerThread = android.os.HandlerThread("ScreenRecorder")
        handlerThread?.start()
        handler = android.os.Handler(handlerThread!!.looper)

        imageReader?.setOnImageAvailableListener({ reader ->
            val image: Image? = try { reader.acquireLatestImage() } catch (_: Exception) { null }
            if (image != null) {
                val planes = image.planes
                val buffer: ByteBuffer = planes[0].buffer
                val pixelStride = planes[0].pixelStride
                val rowStride = planes[0].rowStride
                val rowPadding = rowStride - pixelStride * width

                val bitmapWidth = width + rowPadding / pixelStride
                val bitmap = createBitmap(bitmapWidth, height)
                bitmap.copyPixelsFromBuffer(buffer)
                
                val croppedBitmap = Bitmap.createBitmap(bitmap, 0, 0, width, height)
                
                val baos = ByteArrayOutputStream()
                croppedBitmap.compress(Bitmap.CompressFormat.JPEG, 40, baos)
                mirrorWebServer?.broadcastFrame(baos.toByteArray())
                
                image.close()
            }
        }, handler)
    }

    private fun createNotificationChannel() {
        val channel = NotificationChannel("screen_mirror", getString(R.string.service_screen_mirroring_title), NotificationManager.IMPORTANCE_LOW)
        val manager = getSystemService(NotificationManager::class.java)
        manager.createNotificationChannel(channel)
    }

    override fun onDestroy() {
        super.onDestroy()
        virtualDisplay?.release()
        imageReader?.close()
        mediaProjection?.stop()
        mirrorWebServer?.stop()
        handlerThread?.quitSafely()
    }
}

