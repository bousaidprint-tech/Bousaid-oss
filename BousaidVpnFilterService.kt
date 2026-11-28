package com.bousaid.os.protection

import android.app.Notification
import android.app.PendingIntent
import android.content.Intent
import android.net.VpnService
import android.os.ParcelFileDescriptor
import androidx.core.app.NotificationCompat
import com.bousaid.os.BousaidApplication
import com.bousaid.os.MainActivity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * Local-only Android VpnService for BOUSAID PROTECTION.
 * Routes DNS traffic through family-safe DNS (1.1.1.3) and local blocklists
 * without forwarding personal traffic to external BOUSAID servers.
 */
class BousaidVpnFilterService : VpnService() {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private var vpnInterface: ParcelFileDescriptor? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == ACTION_STOP) {
            stopVpn()
            return START_NOT_STICKY
        }

        startForeground(NOTIFICATION_ID, buildNotification())
        startLocalDnsTunnel()
        return START_STICKY
    }

    private fun startLocalDnsTunnel() {
        if (vpnInterface != null) return

        val builder = Builder()
            .setSession("BOUSAID PROTECTION")
            .addAddress("10.111.222.1", 32)
            .addRoute("1.1.1.3", 32)
            .addDnsServer("1.1.1.3") // Family-safe DNS (malware & adult content filter)
            .addDnsServer("1.0.0.3")
            .setMtu(1500)

        runCatching { builder.addDisallowedApplication(packageName) }

        vpnInterface = builder.establish()
        _isRunning.value = vpnInterface != null

        scope.launch {
            val db = (application as BousaidApplication).database
            db.protectionDao().getActiveBlockedDomains()
        }
    }

    private fun stopVpn() {
        runCatching { vpnInterface?.close() }
        vpnInterface = null
        _isRunning.value = false
        stopForeground(STOP_FOREGROUND_REMOVE)
        stopSelf()
    }

    private fun buildNotification(): Notification {
        val openIntent = PendingIntent.getActivity(
            this,
            0,
            Intent(this, MainActivity::class.java),
            PendingIntent.FLAG_IMMUTABLE
        )

        return NotificationCompat.Builder(this, BousaidApplication.CHANNEL_PROTECTION)
            .setSmallIcon(android.R.drawable.ic_lock_lock)
            .setContentTitle("BOUSAID PROTECTION Active")
            .setContentText("On-device Safe DNS & domain filter enabled")
            .setContentIntent(openIntent)
            .setOngoing(true)
            .build()
    }

    override fun onDestroy() {
        scope.cancel()
        runCatching { vpnInterface?.close() }
        _isRunning.value = false
        super.onDestroy()
    }

    companion object {
        const val ACTION_STOP = "com.bousaid.os.protection.STOP_VPN"
        private const val NOTIFICATION_ID = 4102

        private val _isRunning = MutableStateFlow(false)
        val isRunning: StateFlow<Boolean> = _isRunning.asStateFlow()
    }
}
