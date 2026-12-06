package org.setu.projectx.ui.favorites

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import org.setu.projectx.models.TechStore
import org.setu.projectx.AppData
import org.setu.projectx.R
import org.setu.projectx.ui.detail.StoreDetailActivity
import org.setu.projectx.ui.map.MapListActivity
import org.setu.projectx.ui.map.MapPickerActivity
import org.setu.projectx.ui.edit.EditNoteActivity
import org.setu.projectx.ui.list.TechStoreAdapter
import org.setu.projectx.ui.main.MainActivity

class FavoritesActivity : AppCompatActivity() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var adapter: TechStoreAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.favorites_store_list)

        recyclerView = findViewById(R.id.favoritesRecyclerView)

        adapter = TechStoreAdapter(
            stores = AppData.TechStores.findFavorites(),
            onEdit = { store ->
                editStore(store)
            },
            onDelete = { store ->
                deleteStore(store)
            },
            onFavoriteToggle = { store ->
                toggleFavorite(store)
            },
            onNoteEdit = { store ->
                editNote(store)
            },
            onLocationClick = { store ->
                openMapPicker(store)
            }
        )

        recyclerView.layoutManager = LinearLayoutManager(this)
        recyclerView.adapter = adapter

        // view favorited stores on the map
        val mapFavoritesButton = findViewById<Button>(R.id.mapFavoritesButton)
        mapFavoritesButton.setOnClickListener {
            val intent = Intent(this, MapListActivity::class.java).apply {
                putExtra("onlyFavorites", true)
            }
            startActivity(intent)
        }

        val returnButton = findViewById<Button>(R.id.returnButtonFavorites)
        returnButton.setOnClickListener {
            startActivity(
                Intent(this, MainActivity::class.java)
            )
        }
    }

    override fun onResume() {
        super.onResume()

        if (::adapter.isInitialized) {
            adapter.updateStores(
                AppData.TechStores.findFavorites()
            )
        }
    }

    private fun openMapPicker(store: TechStore) {
        val intent = Intent(this, MapPickerActivity::class.java)
        intent.putExtra("latitude", store.latitude)
        intent.putExtra("longitude", store.longitude)
        startActivity(intent)
    }

    private fun editNote(store: TechStore) {
        val intent = Intent(this, EditNoteActivity::class.java)
        intent.putExtra("id", store.id)
        startActivity(intent)
    }

    private fun editStore(store: TechStore) {
        val intent = Intent(this, StoreDetailActivity::class.java)
        intent.putExtra("id", store.id)
        startActivity(intent)
    }

    private fun deleteStore(store: TechStore) {
        AppData.TechStores.delete(store.id)
        adapter.updateStores(
            AppData.TechStores.findFavorites()
        )
    }

    private fun toggleFavorite(store: TechStore) {
        AppData.TechStores.toggleFavorite(store.id)
        adapter.updateStores(
            AppData.TechStores.findFavorites()
        )
    }
}
