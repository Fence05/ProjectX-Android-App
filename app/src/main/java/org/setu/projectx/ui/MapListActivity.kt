package org.setu.projectx.ui

import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Bundle
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.Marker
import org.osmdroid.views.overlay.CopyrightOverlay
import org.setu.projectx.AppData
import org.setu.projectx.R
import org.setu.projectx.models.TechStore

class MapListActivity : AppCompatActivity() {
    private lateinit var mapView: MapView

    private lateinit var txtTitle: TextView
    private lateinit var txtDescription: TextView
    private lateinit var imgPlace: ImageView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_map_list)

        // Initialise views
        mapView = findViewById(R.id.mapList)
        txtTitle = findViewById(R.id.mapTitleText)
        txtDescription = findViewById(R.id.mapDescText)
        imgPlace = findViewById(R.id.mapImageView)

        // Configure OpenStreetMap
        mapView.setTileSource(TileSourceFactory.MAPNIK)
        mapView.setMultiTouchControls(true)

        // Show map attribution
        mapView.overlays.add(CopyrightOverlay(this))

        // Load placemarks
        loadMarkers()
    }

    private fun loadMarkers() {

        // checker to see if store is part of favorites
        val onlyFavorites = intent.getBooleanExtra("onlyFavorites", false)
        val stores = if (onlyFavorites) {
            supportActionBar?.title = "Favorite Stores Map"
            AppData.TechStores.findFavorites()
        } else {
            AppData.TechStores.findAll()
        }

        stores.forEach { store ->

            val position = GeoPoint(
                store.latitude,
                store.longitude
            )

            val marker = Marker(mapView)

            marker.position = position
            marker.title = store.name
            marker.snippet = store.description

            marker.setAnchor(
                Marker.ANCHOR_CENTER,
                Marker.ANCHOR_BOTTOM
            )

            // Handle marker selection
            marker.setOnMarkerClickListener { _, _ ->

                displayPlace(store)

                // Return true to consume the click
                true
            }

            mapView.overlays.add(marker)
        }

        // Centre map on first placemark and display its details
        stores.firstOrNull()?.let { first ->

            mapView.controller.setZoom(12.0)

            mapView.controller.setCenter(
                GeoPoint(first.latitude, first.longitude)
            )

            displayPlace(first)
        }

        mapView.invalidate()
    }

    private fun displayPlace(store: TechStore) {

        txtTitle.text = store.name
        txtDescription.text = store.description

        val imageUri = store.imageUri?.let { if (it.isNotBlank()) Uri.parse(it) else null }
        setImageSafely(imgPlace, imageUri)
    }

    private fun setImageSafely(imageView: ImageView, uri: Uri?) {
        if (uri == null) {
            imageView.setImageResource(android.R.drawable.ic_menu_gallery)
            return
        }
        try {
            val options = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            contentResolver.openInputStream(uri)?.use { stream ->
                BitmapFactory.decodeStream(stream, null, options)
            }
            if (options.outWidth > 4096 || options.outHeight > 4096 || (options.outWidth.toLong() * options.outHeight > 16_000_000L)) {
                imageView.setImageDrawable(null)
            } else {
                imageView.setImageURI(uri)
            }
        } catch (_: Throwable) {
            imageView.setImageDrawable(null)
        }
    }

    override fun onResume() {
        super.onResume()
        mapView.onResume()
    }

    override fun onPause() {
        mapView.onPause()
        super.onPause()
    }

    override fun onDestroy() {
        mapView.onDetach()
        super.onDestroy()
    }

    override fun onLowMemory() {
        super.onLowMemory()

        mapView.tileProvider.clearTileCache()
        mapView.invalidate()
    }
}
