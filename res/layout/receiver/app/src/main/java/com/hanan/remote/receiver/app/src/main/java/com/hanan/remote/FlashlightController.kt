package com.hanan.remote

import android.content.Context
import android.hardware.camera2.CameraAccessException
import android.hardware.camera2.CameraCharacteristics
import android.hardware.camera2.CameraManager
import android.os.Handler
import android.os.Looper
import android.util.Log

class FlashlightController(context: Context) {

    private val cameraManager = context.getSystemService(Context.CAMERA_SERVICE) as CameraManager
    private val cameraId: String? = try {
        cameraManager.cameraIdList.firstOrNull { id ->
            cameraManager.getCameraCharacteristics(id)
                .get(CameraCharacteristics.FLASH_INFO_AVAILABLE) == true
        }
    } catch (e: CameraAccessException) {
        Log.e("HANAN_FLASH", "Camera access failed", e)
        null
    }

    private var blinkHandler: Handler? = null
    private var blinkRunnable: Runnable? = null

    fun turnOn() { stopBlink(); setTorch(true) }
    fun turnOff() { stopBlink(); setTorch(false) }

    fun startBlink(intervalMs: Long = 500L) {
        stopBlink()
        blinkHandler = Handler(Looper.getMainLooper())
        blinkRunnable = object : Runnable {
            var state = false
            override fun run() {
                state = !state
                setTorch(state)
                blinkHandler?.postDelayed(this, intervalMs)
            }
        }
        blinkHandler?.post(blinkRunnable!!)
    }

    private fun stopBlink() {
        blinkRunnable?.let { blinkHandler?.removeCallbacks(it) }
        blinkHandler = null
        blinkRunnable = null
    }

    private fun setTorch(enabled: Boolean) {
        val id = cameraId ?: return
        try {
            cameraManager.setTorchMode(id, enabled)
        } catch (e: CameraAccessException) {
            Log.e("HANAN_FLASH", "setTorchMode failed", e)
        }
    }
}
