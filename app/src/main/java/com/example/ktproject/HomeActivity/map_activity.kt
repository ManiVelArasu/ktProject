package com.example.ktproject

import LocationModel
import android.os.Bundle
import android.widget.Button
import androidx.appcompat.app.AppCompatActivity
import com.google.android.gms.maps.*
import com.google.android.gms.maps.model.*
import io.realm.kotlin.Realm
import io.realm.kotlin.RealmConfiguration
import kotlinx.coroutines.*

class MapActivity : AppCompatActivity(), OnMapReadyCallback {

    private lateinit var map: GoogleMap
    private lateinit var realm: Realm

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_map)

        val config = RealmConfiguration.create(
            schema = setOf(LocationModel::class)
        )

        realm = Realm.open(config)

        val mapFragment =
            supportFragmentManager.findFragmentById(R.id.map) as SupportMapFragment

        mapFragment.getMapAsync(this)

        findViewById<Button>(R.id.btnPlay).setOnClickListener {
            playHistory()
        }
    }

    override fun onMapReady(googleMap: GoogleMap) {
        map = googleMap

        val lat = intent.getDoubleExtra("lat", 0.0)
        val lng = intent.getDoubleExtra("lng", 0.0)

        if (lat != 0.0 && lng != 0.0) {

            val pos = LatLng(lat, lng)

            map.addMarker(MarkerOptions().position(pos))
            map.moveCamera(CameraUpdateFactory.newLatLngZoom(pos, 15f))
        }
    }


    private fun playHistory() {

        CoroutineScope(Dispatchers.IO).launch {

            val results = realm.query(LocationModel::class).find()

            val list = realm.copyFromRealm(results)

            list.forEach {

                withContext(Dispatchers.Main) {

                    val pos = LatLng(it.lat ?: 0.0, it.lng ?: 0.0)

                    map.clear()
                    map.addMarker(MarkerOptions().position(pos))
                    map.animateCamera(CameraUpdateFactory.newLatLngZoom(pos, 15f))
                }

                delay(1500)
            }
        }
    }


    override fun onDestroy() {
        super.onDestroy()
        realm.close()
    }
}

