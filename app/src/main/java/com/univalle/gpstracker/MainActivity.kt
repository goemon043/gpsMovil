package com.univalle.gpstracker

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import com.google.android.gms.location.*
import com.mapbox.geojson.Point
import com.mapbox.maps.CameraOptions
import com.mapbox.maps.MapView
import com.mapbox.maps.Style
import com.mapbox.maps.plugin.annotation.annotations
import com.mapbox.maps.plugin.annotation.generated.CircleAnnotationManager
import com.mapbox.maps.plugin.annotation.generated.CircleAnnotationOptions
import com.mapbox.maps.plugin.annotation.generated.createCircleAnnotationManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {

    private lateinit var mapView: MapView
    private lateinit var button: Button
    private lateinit var fusedLocationClient: FusedLocationProviderClient
    private lateinit var circleManager: CircleAnnotationManager
    private lateinit var locationCallback: LocationCallback

    private var tracking = false
    private val userId = "Mateo"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        mapView = findViewById(R.id.mapView)
        button = findViewById(R.id.trackingButton)

        mapView.getMapboxMap().loadStyleUri(Style.MAPBOX_STREETS) {
            circleManager = mapView.annotations.createCircleAnnotationManager()
        }

        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this)

        locationCallback = object : LocationCallback() {
            override fun onLocationResult(result: LocationResult) {

                val loc = result.lastLocation ?: return

                val lat = loc.latitude
                val lng = loc.longitude

                mapView.getMapboxMap().setCamera(
                    CameraOptions.Builder()
                        .center(Point.fromLngLat(lng, lat))
                        .zoom(15.0)
                        .build()
                )

                circleManager.deleteAll()

                circleManager.create(
                    CircleAnnotationOptions()
                        .withPoint(Point.fromLngLat(lng, lat))
                        .withCircleColor("#0066cc")
                        .withCircleRadius(8.0)
                        .withCircleStrokeWidth(2.0)
                        .withCircleStrokeColor("#ffffff")
                )

                val locationData = LocationData(
                    userId,
                    lat,
                    lng,
                    loc.accuracy,
                    loc.bearing
                )

                CoroutineScope(Dispatchers.IO).launch {
                    try {
                        ApiService.instance.sendLocation(locationData)
                    } catch (e: Exception) {}
                }
            }
        }

        button.setOnClickListener {

            tracking = !tracking

            if (tracking) {

                val request = LocationRequest.Builder(3000L)
                    .setMinUpdateIntervalMillis(3000L)
                    .setPriority(Priority.PRIORITY_HIGH_ACCURACY)
                    .build()

                if (ContextCompat.checkSelfPermission(
                        this,
                        Manifest.permission.ACCESS_FINE_LOCATION
                    ) == PackageManager.PERMISSION_GRANTED
                ) {

                    fusedLocationClient.requestLocationUpdates(
                        request,
                        locationCallback,
                        mainLooper
                    )

                    button.text = "Detener"

                } else {

                    ActivityCompat.requestPermissions(
                        this,
                        arrayOf(Manifest.permission.ACCESS_FINE_LOCATION),
                        100
                    )

                    Toast.makeText(this, "Debes aceptar el permiso GPS", Toast.LENGTH_SHORT).show()
                }

            } else {

                fusedLocationClient.removeLocationUpdates(locationCallback)
                button.text = "Iniciar"
            }
        }
    }
}
