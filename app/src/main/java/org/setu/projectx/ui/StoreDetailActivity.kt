package org.setu.projectx.ui

import android.os.Bundle
import android.widget.Button
import android.widget.TextView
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

    private var storeId: Long = -1L
    private var currentStore: TechStore? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_store_detail)

        storeId = intent.getLongExtra("id", -1L)
        Timber.d("StoreDetailActivity created for store id=$storeId")

        detailTitle = findViewById(R.id.detailTitle)
        detailCity = findViewById(R.id.detailCity)
        detailCoordinates = findViewById(R.id.detailCoordinates)
        detailDescription = findViewById(R.id.detailDescription)
        detailFavoriteButton = findViewById(R.id.detailFavoriteButton)
        detailReturnButton = findViewById(R.id.detailReturnButton)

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
        if (storeId != -1L) {
            currentStore = AppData.TechStores.findOne(storeId)
        }
        currentStore?.let { store ->
            detailTitle.text = store.name
            detailCity.text = "City: ${store.city}"
            detailCoordinates.text = "Lat: ${store.latitude}, Long: ${store.longitude}"
            detailDescription.text = store.description
            updateFavoriteButton()
        }
    }

    private fun updateFavoriteButton() {
        val isFav = currentStore?.isFavorite == true
        detailFavoriteButton.setText(
            if (isFav) R.string.remove_favorite else R.string.save_favorite
        )
    }
}
