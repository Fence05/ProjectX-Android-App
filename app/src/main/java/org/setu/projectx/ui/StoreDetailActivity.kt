package org.setu.projectx.ui

import android.content.Intent
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Bundle
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import org.setu.projectx.AppData
import org.setu.projectx.R
import org.setu.projectx.models.TechStore
import timber.log.Timber

class StoreDetailActivity : AppCompatActivity() {

    private lateinit var detailTitle: TextView
    private lateinit var detailCity: TextView
    private lateinit var detailCoordinates: TextView
    private lateinit var detailDescription: TextView
    private lateinit var detailFavoriteButton: Button
    private lateinit var detailReturnButton: Button
    private lateinit var imagePreview: ImageView

    private var storeId: Long = 0L
    private var currentStore: TechStore? = null
    private var selectedImageUri: Uri? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_store_detail)

        storeId = intent.getLongExtra("id", 0L)
        Timber.d("StoreDetailActivity created for store id=$storeId")

        detailTitle = findViewById(R.id.detailTitle)
        detailCity = findViewById(R.id.detailCity)
        detailCoordinates = findViewById(R.id.detailCoordinates)
        detailDescription = findViewById(R.id.detailDescription)
        detailFavoriteButton = findViewById(R.id.detailFavoriteButton)
        detailReturnButton = findViewById(R.id.detailReturnButton)
        imagePreview = findViewById(R.id.imageViewStore)

        val imagePicker = registerForActivityResult(ActivityResultContracts.OpenDocument()) { uri: Uri? ->
            if (uri != null) {
                try {
                    contentResolver.takePersistableUriPermission(
                        uri,
                        Intent.FLAG_GRANT_READ_URI_PERMISSION
                    )
                } catch (_: SecurityException) {
                    // Some providers may not grant persistable access
                }

                selectedImageUri = uri
                setImageSafely(imagePreview, uri)
                currentStore?.let { store ->
                    store.imageUri = uri.toString()
                    AppData.TechStores.update(store)
                    Timber.i("Updated image URI for store id=${store.id}: $uri")
                }
            }
        }

        findViewById<Button>(R.id.imagePickButton).setOnClickListener {
            imagePicker.launch(arrayOf("image/*"))
        }

        val mapPicker = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
            if (result.resultCode == RESULT_OK) {
                val data = result.data ?: return@registerForActivityResult
                val lat = data.getDoubleExtra("latitude", 0.0)
                val lon = data.getDoubleExtra("longitude", 0.0)

                currentStore?.let { store ->
                    store.latitude = lat
                    store.longitude = lon
                    AppData.TechStores.update(store)
                    detailCoordinates.text = "Lat: ${store.latitude}, Long: ${store.longitude}"
                    Timber.i("Updated location for store id=${store.id}: lat=$lat, lon=$lon")
                }
            }
        }

        findViewById<Button>(R.id.buttonLoc).setOnClickListener {
            val intent = Intent(this, MapPickerActivity::class.java).apply {
                currentStore?.let {
                    putExtra("latitude", it.latitude)
                    putExtra("longitude", it.longitude)
                }
            }
            mapPicker.launch(intent)
        }

        loadStoreData()

        detailFavoriteButton.setOnClickListener {
            currentStore?.let { store ->
                AppData.TechStores.toggleFavorite(store.id)
                currentStore = AppData.TechStores.findOne(store.id)
                updateFavoriteButton()
                Timber.d("Toggled favorite for store id=${store.id}, isFavorite=${currentStore?.isFavorite}")
            }
        }

        detailReturnButton.setOnClickListener {
            finish()
        }
    }

    private fun loadStoreData() {
        if (storeId > 0L) {
            currentStore = AppData.TechStores.findOne(storeId)
        }
        currentStore?.let { store ->
            detailTitle.text = store.name
            detailCity.text = "City: ${store.city}"
            detailCoordinates.text = "Lat: ${store.latitude}, Long: ${store.longitude}"
            detailDescription.text = store.description
            updateFavoriteButton()

            selectedImageUri = store.imageUri?.let { if (it.isNotBlank()) Uri.parse(it) else null }
            setImageSafely(imagePreview, selectedImageUri)
        }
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

    private fun updateFavoriteButton() {
        val isFav = currentStore?.isFavorite == true
        detailFavoriteButton.setText(
            if (isFav) R.string.remove_favorite else R.string.save_favorite
        )
    }
}
