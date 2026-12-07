package com.niko.proxy

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Intent
import android.net.ProxyInfo
import android.net.Uri
import android.net.VpnService
import android.os.Build

class ProxyVpnService : VpnService() {
    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val proxyUrl = intent?.getStringExtra("PROXY_URL") ?: return START_NOT_STICKY
        
        val uri = Uri.parse(proxyUrl)
        val host = uri.host ?: return START_NOT_STICKY
        val port = uri.port
        val userInfo = uri.userInfo?.split(":")
        val user = userInfo?.getOrNull(0)
        val pass = userInfo?.getOrNull(1)

        startForeground(1, buildNotification())

        val builder = Builder()
        builder.setSession("NIKO PROXY VPN")
        builder.addAddress("10.0.0.2", 32)
        builder.addRoute("0.0.0.0", 0)
        
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val proxyInfo = if (user != null && pass != null) {
                ProxyInfo.buildDirectProxy(host, port, listOf(user, pass))
            } else {
                ProxyInfo.buildDirectProxy(host, port)
            }
            builder.setHttpProxy(proxyInfo)
        }

        try {
            builder.establish()
        } catch (e: Exception) {
            e.printStackTrace()
        }

        return START_STICKY
    }

    private fun buildNotification(): Notification {
        val channelId = "vpn_channel"
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val chan = NotificationChannel(channelId, "VPN Service", NotificationManager.IMPORTANCE_LOW)
            getSystemService(NotificationManager::class.java).createNotificationChannel(chan)
        }
        return Notification.Builder(this, channelId)
            .setContentTitle("NIKO PROXY")
            .setContentText("Koneksi VPN Aktif")
            .setSmallIcon(android.R.drawable.ic_lock_lock)
            .build()
    }
}
