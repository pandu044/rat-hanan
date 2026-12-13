package com.hanan.remote

import android.app.admin.DevicePolicyManager
import android.content.ComponentName
import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.VideoView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat

class MainActivity : AppCompatActivity() {

    private var wsManager: WebSocketManager? = null
    private lateinit var flashlight: FlashlightController
    private lateinit var lockController: DeviceLockController
    private lateinit var videoController: VideoController
    private lateinit var commandHandler: CommandHandler

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val videoView = findViewById<VideoView>(R.id.videoView)
        flashlight = FlashlightController(this)
        lockController = DeviceLockController(this)
        videoController = VideoController(videoView)
        commandHandler = CommandHandler(this, flashlight, lockController, videoController)

        ActivityCompat.requestPermissions(this, arrayOf(
            android.Manifest.permission.CAMERA,
            android.Manifest.permission.POST_NOTIFICATIONS
        ), 100)

        findViewById<Button>(R.id.btnAdmin).setOnClickListener {
            if (!lockController.isAdminActive()) {
                val intent = Intent(DevicePolicyManager.ACTION_ADD_DEVICE_ADMIN).apply {
                    putExtra(
                        DevicePolicyManager.EXTRA_DEVICE_ADMIN,
                        ComponentName(this@MainActivity, HananDeviceAdminReceiver::class.java)
                    )
                }
                startActivity(intent)
            }
        }

        findViewById<Button>(R.id.btnConnect).setOnClickListener {
            val ip = findViewById<EditText>(R.id.etIp).text.toString().trim()
            val token = findViewById<EditText>(R.id.etToken).text.toString().trim()
            if (ip.isEmpty() || token.isEmpty()) return@setOnClickListener

            wsManager = WebSocketManager(
                "ws://$ip",
                token,
                onCommand = { json -> commandHandler.handle(json) },
                onConnectionChanged = { connected -> updateStatus(connected) }
            )
            wsManager?.connect()
        }

        findViewById<Button>(R.id.btnDisconnect).setOnClickListener {
            wsManager?.disconnect()
            updateStatus(false)
        }
    }

    private fun updateStatus(connected: Boolean) {
        runOnUiThread {
            val tv = findViewById<TextView>(R.id.tvStatus)
            tv.text = if (connected) "ONLINE" else "OFFLINE"
            tv.setTextColor(if (connected) 0xFF00FF88.toInt() else 0xFFFF0033.toInt())
        }
    }

    override fun onDestroy() {
        wsManager?.disconnect()
        super.onDestroy()
    }
}
