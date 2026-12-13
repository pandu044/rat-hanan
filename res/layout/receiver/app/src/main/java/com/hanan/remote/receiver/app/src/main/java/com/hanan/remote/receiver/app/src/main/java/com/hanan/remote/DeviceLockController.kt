package com.hanan.remote

import android.app.admin.DevicePolicyManager
import android.content.ComponentName
import android.content.Context
import android.util.Log

class DeviceLockController(private val context: Context) {

    private val dpm = context.getSystemService(Context.DEVICE_POLICY_SERVICE) as DevicePolicyManager
    private val adminComponent = ComponentName(context, HananDeviceAdminReceiver::class.java)

    fun isAdminActive(): Boolean = dpm.isAdminActive(adminComponent)

    fun lockDevice(): Boolean {
        if (!isAdminActive()) {
            Log.e("HANAN_LOCK", "Device admin not active")
            return false
        }
        return try {
            dpm.lockNow()
            true
        } catch (e: SecurityException) {
            Log.e("HANAN_LOCK", "SecurityException", e)
            false
        }
    }
}
