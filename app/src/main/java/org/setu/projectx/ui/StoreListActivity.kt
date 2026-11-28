package org.setu.projectx.ui

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import org.setu.projectx.AppData
import org.setu.projectx.R
import org.setu.projectx.models.TechStore

class StoreListActivity : AppCompatActivity() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var adapter: TechStoreAdapter
    private lateinit var searchEditText: EditText
    private lateinit var searchButton: Button
    private lateinit var filterButton: Button

    private var currentQuery = ""
    private var currentFilter = FilterType.ALL

    enum class FilterType {
        ALL, FAVORITES, PRICE_1, PRICE_2, PRICE_3
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_store_list)

        recyclerView = findViewById(R.id.storesRecyclerView)
        searchEditText = findViewById(R.id.searchEditText)
        searchButton = findViewById<Button>(R.id.searchButton)
        filterButton = findViewById<Button>(R.id.filterButton)

        adapter = TechStoreAdapter(
            stores = AppData.TechStores.findAll(),
            onEdit = { store ->
                editStore(store)
            },
            onDelete = { store ->
                deleteStore(store)
            },
            onFavoriteToggle = { store ->
                toggleFavorite(store)
            }
        )

        recyclerView.layoutManager = LinearLayoutManager(this)
        recyclerView.adapter = adapter

        searchButton.setOnClickListener {
            currentQuery = searchEditText.text.toString().trim()
            filterStores()
        }

        searchEditText.setOnEditorActionListener { _, _, _ ->
            currentQuery = searchEditText.text.toString().trim()
            filterStores()
            true
        }

        filterButton.setOnClickListener {
            showFilterDialog()
        }

        val returnButton = findViewById<Button>(R.id.returnButton)
        returnButton.setOnClickListener {
            startActivity(
                Intent(this, MainActivity::class.java)
            )
        }
    }

    override fun onResume() {
        super.onResume()
        if (::adapter.isInitialized) {
            filterStores()
        }
    }

    private fun filterStores() {
        val allStores = AppData.TechStores.findAll()
        val filtered = allStores.filter { store ->
            val matchesQuery = currentQuery.isBlank() ||
                store.name.contains(currentQuery, ignoreCase = true) ||
                store.city.contains(currentQuery, ignoreCase = true) ||
                store.description.contains(currentQuery, ignoreCase = true)

            val matchesFilter = when (currentFilter) {
                FilterType.ALL -> true
                FilterType.FAVORITES -> store.isFavorite
                FilterType.PRICE_1 -> store.priceLevel == 1
                FilterType.PRICE_2 -> store.priceLevel == 2
                FilterType.PRICE_3 -> store.priceLevel == 3
            }

            matchesQuery && matchesFilter
        }
        adapter.updateStores(filtered)
    }

    private fun showFilterDialog() {
        val options = arrayOf(
            getString(R.string.filter_all),
            getString(R.string.filter_favorites),
            getString(R.string.filter_price_1),
            getString(R.string.filter_price_2),
            getString(R.string.filter_price_3)
        )

        val checkedItem = when (currentFilter) {
            FilterType.ALL -> 0
            FilterType.FAVORITES -> 1
            FilterType.PRICE_1 -> 2
            FilterType.PRICE_2 -> 3
            FilterType.PRICE_3 -> 4
        }

        AlertDialog.Builder(this)
            .setTitle(R.string.filter_title)
            .setSingleChoiceItems(options, checkedItem) { dialog, which ->
                currentFilter = when (which) {
                    0 -> FilterType.ALL
                    1 -> FilterType.FAVORITES
                    2 -> FilterType.PRICE_1
                    3 -> FilterType.PRICE_2
                    4 -> FilterType.PRICE_3
                    else -> FilterType.ALL
                }
                filterStores()
                dialog.dismiss()
            }
            .setNegativeButton(R.string.btn_cancel, null)
            .show()
    }

    private fun editStore(store: TechStore) {
        val intent = Intent(this, MainActivity::class.java)
        intent.putExtra("id", store.id)
        startActivity(intent)
    }

    private fun deleteStore(store: TechStore) {
        AppData.TechStores.delete(store.id)
        filterStores()
    }

    private fun toggleFavorite(store: TechStore) {
        AppData.TechStores.toggleFavorite(store.id)
        filterStores()
    }
}
