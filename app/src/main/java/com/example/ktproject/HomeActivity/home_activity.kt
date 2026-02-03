package com.example.ktproject

import LocationModel
import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.*
import android.util.Log
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.ktproject.Adapter.LocationAdapter
import io.realm.kotlin.Realm
import io.realm.kotlin.RealmConfiguration
import kotlinx.coroutines.*

class HomeActivity : AppCompatActivity() {

    private lateinit var realm: Realm
    private lateinit var recycler: RecyclerView

    private val handler = Handler(Looper.getMainLooper())

    // Recycler refresh runnable
    private val runnable = object : Runnable {
        override fun run() {

            CoroutineScope(Dispatchers.IO).launch {

                val results = realm.query(LocationModel::class).find()

                val list = realm.copyFromRealm(results) // ✅ Required

                Log.d("REALM", "COUNT = ${list.size}")

                withContext(Dispatchers.Main) {

                    recycler.adapter = LocationAdapter(list) { item ->

                        Log.d("CLICK", "Clicked: ${item.lat}, ${item.lng}")

                        val intent = Intent(this@HomeActivity, MapActivity::class.java)
                        intent.putExtra("lat", item.lat ?: 0.0)
                        intent.putExtra("lng", item.lng ?: 0.0)
                        startActivity(intent)
                    }
                }
            }

            handler.postDelayed(this, 3000)
        }
    }



    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        recycler = findViewById(R.id.recycler)
        recycler.layoutManager = LinearLayoutManager(this)

        val config = RealmConfiguration.create(
            schema = setOf(LocationModel::class)
        )

        realm = Realm.open(config)

        // ✅ CALL ONLY HERE
        checkLocationPermission()

        loadData()
    }
    // STEP 1: Ask location permission
    private fun checkLocationPermission() {

        val fine = ContextCompat.checkSelfPermission(
            this,
            Manifest.permission.ACCESS_FINE_LOCATION
        )

        val coarse = ContextCompat.checkSelfPermission(
            this,
            Manifest.permission.ACCESS_COARSE_LOCATION
        )

        if (fine != PackageManager.PERMISSION_GRANTED &&
            coarse != PackageManager.PERMISSION_GRANTED
        ) {

            ActivityCompat.requestPermissions(
                this,
                arrayOf(
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                ),
                101
            )

        } else {

            checkForegroundPermission()
        }
    }

    // STEP 2: Ask foreground permission (Android 14+)
    private fun checkForegroundPermission() {

        if (Build.VERSION.SDK_INT >= 34) {

            if (ContextCompat.checkSelfPermission(
                    this,
                    Manifest.permission.FOREGROUND_SERVICE_LOCATION
                ) != PackageManager.PERMISSION_GRANTED
            ) {

                ActivityCompat.requestPermissions(
                    this,
                    arrayOf(Manifest.permission.FOREGROUND_SERVICE_LOCATION),
                    202
                )

            } else {

                startLocationService()
            }

        } else {

            startLocationService()
        }
    }

    // Permission result handler
    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)

        // Location permission
        if (requestCode == 101 && grantResults.isNotEmpty()) {

            if (grantResults[0] == PackageManager.PERMISSION_GRANTED) {

                checkForegroundPermission()

            } else {

                Toast.makeText(
                    this,
                    "Location permission required",
                    Toast.LENGTH_LONG
                ).show()
            }
        }

        // Foreground permission
        if (requestCode == 202 && grantResults.isNotEmpty()) {

            if (grantResults[0] == PackageManager.PERMISSION_GRANTED) {

                startLocationService()

            } else {

                Toast.makeText(
                    this,
                    "Foreground location permission required",
                    Toast.LENGTH_LONG
                ).show()
            }
        }
    }

    // Start Foreground Location Service
    private fun startLocationService() {

        val intent = Intent(this, LocationService::class.java)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            startForegroundService(intent)
        } else {
            startService(intent)
        }
    }

    // Recycler auto refresh
    private fun loadData() {
        handler.post(runnable)
    }

    override fun onDestroy() {
        super.onDestroy()
        handler.removeCallbacks(runnable)
        realm.close()
    }
}
