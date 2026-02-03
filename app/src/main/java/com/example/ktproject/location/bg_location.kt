package com.example.ktproject

import LocationModel
import android.Manifest
import android.app.*
import android.content.Intent
import android.os.*
import android.util.Log
import androidx.core.app.NotificationCompat
import com.google.android.gms.location.*
import io.realm.kotlin.Realm
import io.realm.kotlin.RealmConfiguration
import kotlinx.coroutines.*

class LocationService : Service() {

    private lateinit var fused: FusedLocationProviderClient

    override fun onCreate() {
        super.onCreate()

        startForegroundNotification()

        fused = LocationServices.getFusedLocationProviderClient(this)

        startLocationUpdates()
    }

    private fun startLocationUpdates() {

        val request = LocationRequest.Builder(
            Priority.PRIORITY_HIGH_ACCURACY,
            5000L
        )
            .setMinUpdateIntervalMillis(3000L)
            .build()

        try {

            fused.requestLocationUpdates(
                request,
                callback,
                Looper.getMainLooper()
            )

        } catch (e: SecurityException) {
            Log.e("LOCATION", "Permission missing")
        }
    }

    private val callback = object : LocationCallback() {

        override fun onLocationResult(result: LocationResult) {

            val loc = result.lastLocation ?: return

            Log.d("LOCATION", "Saved: ${loc.latitude}, ${loc.longitude}")

            CoroutineScope(Dispatchers.IO).launch {

                val bgRealm = Realm.open(
                    RealmConfiguration.create(schema = setOf(LocationModel::class))
                )

                bgRealm.write {

                    copyToRealm(
                        LocationModel().apply {
                            lat = loc.latitude
                            lng = loc.longitude
                            time = System.currentTimeMillis()
                        }
                    )
                }

                bgRealm.close()
            }
        }
    }

    private fun startForegroundNotification() {

        val channelId = "location_channel"

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {

            val channel = NotificationChannel(
                channelId,
                "Location Tracking",
                NotificationManager.IMPORTANCE_LOW
            )

            val manager = getSystemService(NotificationManager::class.java)
            manager.createNotificationChannel(channel)
        }

        val notification = NotificationCompat.Builder(this, channelId)
            .setContentTitle("Tracking Location")
            .setContentText("Location service running")
            .setSmallIcon(R.mipmap.ic_launcher)
            .setOngoing(true)
            .build()

        startForeground(1, notification)
    }

    override fun onBind(intent: Intent?): IBinder? = null
}
