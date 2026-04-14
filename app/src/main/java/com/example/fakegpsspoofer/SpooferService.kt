package com.example.fakegpsspoofer

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.location.Location
import android.location.LocationManager
import android.os.Build
import android.os.IBinder
import android.os.SystemClock
import androidx.core.app.NotificationCompat
import kotlinx.coroutines.*
import kotlin.math.*

class SpooferService : Service() {

    private lateinit var locationManager: LocationManager
    private var spoofJob: Job? = null
    private val scope = CoroutineScope(Dispatchers.IO)
    
    private val providers = listOf(LocationManager.GPS_PROVIDER, LocationManager.NETWORK_PROVIDER)

    companion object {
        const val ACTION_START = "ACTION_START"
        const val ACTION_STOP = "ACTION_STOP"
        const val EXTRA_LAT = "EXTRA_LAT"
        const val EXTRA_LON = "EXTRA_LON"
        const val EXTRA_WALK = "EXTRA_WALK"
    }

    override fun onCreate() {
        super.onCreate()
        locationManager = getSystemService(Context.LOCATION_SERVICE) as LocationManager
        createNotificationChannel()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_START -> {
                val lat = intent.getDoubleExtra(EXTRA_LAT, 0.0)
                val lon = intent.getDoubleExtra(EXTRA_LON, 0.0)
                val isWalking = intent.getBooleanExtra(EXTRA_WALK, false)
                startSpoofing(lat, lon, isWalking)
            }
            ACTION_STOP -> {
                stopSpoofing()
            }
        }
        return START_STICKY
    }

    private fun startSpoofing(baseLat: Double, baseLon: Double, isWalking: Boolean) {
        val notification = NotificationCompat.Builder(this, "spoof_channel")
            .setContentTitle("GPS Spoofer Pro")
            .setContentText(if (isWalking) "Simulação de caminhada ativa" else "Localização fixa ativa")
            .setSmallIcon(android.R.drawable.ic_menu_mylocation)
            .setOngoing(true)
            .build()
        
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            startForeground(1, notification, ServiceInfo.FOREGROUND_SERVICE_TYPE_LOCATION)
        } else {
            startForeground(1, notification)
        }

        try {
            providers.forEach { provider ->
                try {
                    locationManager.removeTestProvider(provider)
                } catch (e: Exception) {}
                
                locationManager.addTestProvider(
                    provider,
                    false, false, false, false, true, true, true, 
                    1, 1
                )
                locationManager.setTestProviderEnabled(provider, true)
            }
        } catch (e: SecurityException) {
            stopSpoofing()
            return
        }

        var currentLat = baseLat
        var currentLon = baseLon
        var angle = 0.0

        spoofJob?.cancel()
        spoofJob = scope.launch {
            while (isActive) {
                val currentTime = System.currentTimeMillis()
                val elapsedNanos = SystemClock.elapsedRealtimeNanos()

                if (isWalking) {
                    // Simula caminhada circular aleatória (aproximadamente 2-3 metros por segundo)
                    val radius = 0.00002 // aprox 2 metros em coordenadas
                    angle += 0.5 
                    currentLat = baseLat + (radius * sin(angle))
                    currentLon = baseLon + (radius * cos(angle))
                } else {
                    currentLat = baseLat
                    currentLon = baseLon
                }

                providers.forEach { provider ->
                    val mockLocation = Location(provider).apply {
                        latitude = currentLat
                        longitude = currentLon
                        altitude = 0.0
                        time = currentTime
                        accuracy = 1.0f
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.JELLY_BEAN_MR1) {
                            elapsedRealtimeNanos = elapsedNanos
                        }
                    }
                    try {
                        locationManager.setTestProviderLocation(provider, mockLocation)
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }
                }
                delay(1000)
            }
        }
    }

    private fun stopSpoofing() {
        spoofJob?.cancel()
        try {
            providers.forEach { provider ->
                try {
                    locationManager.removeTestProvider(provider)
                } catch (e: Exception) {}
            }
        } catch (e: Exception) {}
        stopForeground(STOP_FOREGROUND_REMOVE)
        stopSelf()
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                "spoof_channel",
                "GPS Spoof Service",
                NotificationManager.IMPORTANCE_LOW
            )
            val manager = getSystemService(NotificationManager::class.java)
            manager.createNotificationChannel(channel)
        }
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onDestroy() {
        stopSpoofing()
        super.onDestroy()
    }
}
