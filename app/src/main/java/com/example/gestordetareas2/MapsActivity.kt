package com.example.gestordetareas2

import android.Manifest
import android.content.pm.PackageManager
import android.location.Geocoder
import android.os.Build
import android.os.Bundle
import android.util.Log
import android.widget.ImageButton
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import com.google.android.gms.location.LocationServices
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.OnMapReadyCallback
import com.google.android.gms.maps.SupportMapFragment
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.MarkerOptions
import java.util.Locale

class MapsActivity : AppCompatActivity(), OnMapReadyCallback {

    private lateinit var map: GoogleMap

    private lateinit var btnBack: ImageButton
    private lateinit var btnZoomIn: ImageButton
    private lateinit var btnZoomOut: ImageButton
    private lateinit var btnMyLocation: ImageButton

    private lateinit var tvLocationAddress: TextView
    private lateinit var tvLocationUpdated: TextView

    private lateinit var btnDirections: LinearLayout
    private lateinit var btnShare: LinearLayout
    private lateinit var btnCopyCoords: LinearLayout

    private val fusedLocation by lazy {
        LocationServices.getFusedLocationProviderClient(this)
    }

    private val LOCATION_PERMISSION = 100

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_maps)

        initViews()

        val mapFragment = supportFragmentManager
            .findFragmentById(R.id.map) as SupportMapFragment

        mapFragment.getMapAsync(this)

        setupListeners()
    }

    private fun initViews() {
        btnBack = findViewById(R.id.btnBack)
        btnZoomIn = findViewById(R.id.btnZoomIn)
        btnZoomOut = findViewById(R.id.btnZoomOut)
        btnMyLocation = findViewById(R.id.btnMyLocation)

        tvLocationAddress = findViewById(R.id.tvLocationAddress)
        tvLocationUpdated = findViewById(R.id.tvLocationUpdated)

        btnDirections = findViewById(R.id.btnDirections)
        btnShare = findViewById(R.id.btnShare)
        btnCopyCoords = findViewById(R.id.btnCopyCoords)
    }

    private fun setupListeners() {

        btnBack.setOnClickListener { finish() }

        btnZoomIn.setOnClickListener {
            if (::map.isInitialized) map.animateCamera(CameraUpdateFactory.zoomIn())
        }

        btnZoomOut.setOnClickListener {
            if (::map.isInitialized) map.animateCamera(CameraUpdateFactory.zoomOut())
        }

        btnMyLocation.setOnClickListener {
            moveToCurrentLocation()
        }

        btnCopyCoords.setOnClickListener {
            Toast.makeText(this, "Función copiar (pendiente)", Toast.LENGTH_SHORT).show()
        }

        btnShare.setOnClickListener {
            Toast.makeText(this, "Función compartir (pendiente)", Toast.LENGTH_SHORT).show()
        }

        btnDirections.setOnClickListener {
            Toast.makeText(this, "Abrir Google Maps (pendiente)", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onMapReady(googleMap: GoogleMap) {
        map = googleMap
        enableLocation()
        moveToCurrentLocation()
    }

    private fun enableLocation() {

        if (ActivityCompat.checkSelfPermission(
                this,
                Manifest.permission.ACCESS_FINE_LOCATION
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            ActivityCompat.requestPermissions(
                this,
                arrayOf(Manifest.permission.ACCESS_FINE_LOCATION),
                LOCATION_PERMISSION
            )
            return
        }

        try {
            map.isMyLocationEnabled = true
        } catch (e: SecurityException) {
            Log.e("MapsActivity", "Error permisos ubicación", e)
        }
    }

    private fun moveToCurrentLocation() {

        if (ActivityCompat.checkSelfPermission(
                this,
                Manifest.permission.ACCESS_FINE_LOCATION
            ) != PackageManager.PERMISSION_GRANTED
        ) return

        fusedLocation.lastLocation.addOnSuccessListener { location ->

            if (location == null) {
                Toast.makeText(this, "Ubicación no disponible", Toast.LENGTH_SHORT).show()
                return@addOnSuccessListener
            }

            val latLng = LatLng(location.latitude, location.longitude)

            if (::map.isInitialized) {
                map.clear()
                map.addMarker(MarkerOptions().position(latLng).title("Mi ubicación"))
                map.animateCamera(CameraUpdateFactory.newLatLngZoom(latLng, 16f))
            }

            val geocoder = Geocoder(this, Locale.getDefault())

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                // API 33+ — versión con callback (no deprecada)
                geocoder.getFromLocation(location.latitude, location.longitude, 1) { addresses ->
                    val direccion = addresses.firstOrNull()
                        ?.getAddressLine(0) ?: "Dirección no disponible"
                    runOnUiThread {
                        tvLocationAddress.text = direccion
                        tvLocationUpdated.text = "● Actualizado ahora"
                    }
                }
            } else {
                // API 32 e inferior
                try {
                    @Suppress("DEPRECATION")
                    val addressList = geocoder.getFromLocation(
                        location.latitude,
                        location.longitude,
                        1
                    )
                    val direccion = addressList?.firstOrNull()
                        ?.getAddressLine(0) ?: "Dirección no disponible"
                    tvLocationAddress.text = direccion
                    tvLocationUpdated.text = "● Actualizado ahora"
                } catch (e: Exception) {
                    Log.e("MapsActivity", "Error Geocoder", e)
                    tvLocationAddress.text = "Error obteniendo dirección"
                }
            }
        }
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)

        if (requestCode == LOCATION_PERMISSION &&
            grantResults.isNotEmpty() &&
            grantResults[0] == PackageManager.PERMISSION_GRANTED
        ) {
            enableLocation()
            moveToCurrentLocation()
        } else {
            Toast.makeText(this, "Permiso de ubicación denegado", Toast.LENGTH_SHORT).show()
        }
    }
}