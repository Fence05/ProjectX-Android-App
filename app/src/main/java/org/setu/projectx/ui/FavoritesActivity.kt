package org.setu.projectx.ui

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import org.setu.projectx.models.TechStore
import org.setu.projectx.AppData
import org.setu.projectx.R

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

    private fun editNote(store: TechStore) {
        val intent = Intent(this, EditNoteActivity::class.java)
        intent.putExtra("id", store.id)
        startActivity(intent)
    }

    private fun editStore(store: TechStore) {
        val intent = Intent(this, MainActivity::class.java)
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
