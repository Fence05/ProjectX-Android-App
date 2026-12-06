package org.setu.projectx.ui.list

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
import org.setu.projectx.ui.detail.StoreDetailActivity
import org.setu.projectx.ui.main.MainActivity
import timber.log.Timber

class StoreListActivity : AppCompatActivity() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var adapter: TechStoreAdapter
    private lateinit var searchEditText: EditText
    private lateinit var searchButton: Button
    private lateinit var filterButton: Button

    private var currentQuery = ""
    private var currentFilter = FilterType.ALL

    enum class FilterType {
        ALL, PRICE_1, PRICE_2, PRICE_3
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
            onDetails = { store ->
                viewDetails(store)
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
                FilterType.PRICE_1 -> store.priceLevel == 1
                FilterType.PRICE_2 -> store.priceLevel == 2
                FilterType.PRICE_3 -> store.priceLevel == 3
            }

            matchesQuery && matchesFilter
        }
        Timber.d("Filtering stores. Query: '$currentQuery', Filter: $currentFilter, Result count: ${filtered.size}")
        adapter.updateStores(filtered)
    }

    private fun showFilterDialog() {
        val options = arrayOf(
            getString(R.string.filter_all),
            getString(R.string.filter_price_1),
            getString(R.string.filter_price_2),
            getString(R.string.filter_price_3)
        )

        val checkedItem = when (currentFilter) {
            FilterType.ALL -> 0
            FilterType.PRICE_1 -> 1
            FilterType.PRICE_2 -> 2
            FilterType.PRICE_3 -> 3
        }

        AlertDialog.Builder(this)
            .setTitle(R.string.filter_title)
            .setSingleChoiceItems(options, checkedItem) { dialog, which ->
                currentFilter = when (which) {
                    0 -> FilterType.ALL
                    1 -> FilterType.PRICE_1
                    2 -> FilterType.PRICE_2
                    3 -> FilterType.PRICE_3
                    else -> FilterType.ALL
                }
                Timber.d("Selected filter option index $which, filter updated to $currentFilter")
                filterStores()
                dialog.dismiss()
            }
            .setNegativeButton(R.string.btn_cancel, null)
            .show()
    }

    private fun viewDetails(store: TechStore) {
        Timber.i("Viewing details for store id=${store.id}, name=${store.name}")
        val intent = Intent(this, StoreDetailActivity::class.java)
        intent.putExtra("id", store.id)
        startActivity(intent)
    }
}
