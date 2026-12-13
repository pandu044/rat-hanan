package com.hanan.remote

import android.content.Context
import android.util.Log
import org.json.JSONObject

class CommandHandler(
    private val context: Context,
    private val flashlight: FlashlightController,
    private val lockController: DeviceLockController,
    private val videoController: VideoController
) {
    fun handle(json: JSONObject) {
        val action = json.optString("action")
        Log.i("HANAN_CMD", "Received: $action")

        when (action) {
            "flashlight_on" -> flashlight.turnOn()
            "flashlight_off" -> flashlight.turnOff()
            "flashlight_blink" -> flashlight.startBlink(json.optLong("interval", 500L))
            "device_lock" -> lockController.lockDevice()
            "video_play" -> {
                val url = json.optString("url")
                if (url.isNotBlank()) videoController.playFromUrl(url)
            }
            "video_stop" -> videoController.stop()
            else -> Log.w("HANAN_CMD", "Unknown: $action")
        }
    }
}
