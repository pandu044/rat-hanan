package com.hanan.remote

import android.os.Handler
import android.os.Looper
import android.util.Log
import okhttp3.*
import org.json.JSONObject
import java.util.concurrent.TimeUnit

class WebSocketManager(
    private val serverUrl: String,
    private val token: String,
    private val onCommand: (JSONObject) -> Unit,
    private val onConnectionChanged: (Boolean) -> Unit
) {
    private val client = OkHttpClient.Builder()
        .pingInterval(30, TimeUnit.SECONDS)
        .build()

    private var webSocket: WebSocket? = null
    private var shouldReconnect = true
    private var reconnectAttempt = 0

    fun connect() {
        shouldReconnect = true
        doConnect()
    }

    private fun doConnect() {
        val request = Request.Builder()
            .url(serverUrl)
            .addHeader("Authorization", "Bearer $token")
            .build()

        webSocket = client.newWebSocket(request, object : WebSocketListener() {
            override fun onOpen(ws: WebSocket, response: Response) {
                reconnectAttempt = 0
                onConnectionChanged(true)
                ws.send(JSONObject().apply {
                    put("type", "handshake")
                    put("role", "receiver")
                    put("token", token)
                }.toString())
            }

            override fun onMessage(ws: WebSocket, text: String) {
                try {
                    val json = JSONObject(text)
                    if (json.optString("type") == "command") onCommand(json)
                } catch (e: Exception) {
                    Log.e("HANAN_WS", "Parse error", e)
                }
            }

            override fun onFailure(ws: WebSocket, t: Throwable, response: Response?) {
                onConnectionChanged(false)
                scheduleReconnect()
            }

            override fun onClosed(ws: WebSocket, code: Int, reason: String) {
                onConnectionChanged(false)
                if (shouldReconnect) scheduleReconnect()
            }
        })
    }

    private fun scheduleReconnect() {
        if (!shouldReconnect) return
        val delay = minOf(1000L * (1 shl reconnectAttempt), 30000L)
        reconnectAttempt++
        Handler(Looper.getMainLooper()).postDelayed({
            if (shouldReconnect) doConnect()
        }, delay)
    }

    fun disconnect() {
        shouldReconnect = false
        webSocket?.close(1000, "User disconnect")
        webSocket = null
    }
}
