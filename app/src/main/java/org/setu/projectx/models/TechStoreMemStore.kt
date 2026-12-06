package org.setu.projectx.models

import com.google.firebase.firestore.FirebaseFirestore
import com.google.gson.GsonBuilder
import com.google.gson.reflect.TypeToken
import java.io.File
import java.util.concurrent.atomic.AtomicLong
import org.setu.projectx.data.SampleStores
import timber.log.Timber

class TechStoreMemStore(private val file: File) {
    private val stores = ArrayList<TechStore>()
    private val lastId = AtomicLong(0L)

    private val gson = GsonBuilder()
        .setPrettyPrinting()
        .create()

    init {
        load()
    }

    private fun load() {
        if (!file.exists() || file.length() == 0L) {
            SampleStores.all.forEach { create(it) }
            return
        }

        val type = object : TypeToken<ArrayList<TechStore>>() {}.type

        val loaded: ArrayList<TechStore> =
            gson.fromJson(file.readText(), type) ?: arrayListOf()

        stores.clear()
        stores.addAll(loaded)

        lastId.set(stores.maxOfOrNull { it.id } ?: 0L)
    }

    private fun save() {
        file.parentFile?.mkdirs()
        file.writeText(gson.toJson(stores))
    }

    fun findAll(): List<TechStore> {
        Timber.i("Finding all stores. Total count: ${stores.size}")
        return stores
    }

    fun findFavorites(): List<TechStore> {
        val favorites = stores.filter { s -> s.isFavorite }
        Timber.i("Finding favorite stores. Favorite count: ${favorites.size}")
        return favorites
    }

    fun create(store: TechStore) {
        store.id = lastId.incrementAndGet()
        stores.add(store)
        save()
        Timber.i("Created store [id=${store.id}, name=${store.name}, city=${store.city}]")
    }

    fun update(store: TechStore): Boolean {
        val foundStore = findOne(store.id)
        return if (foundStore != null) {
            foundStore.name = store.name
            foundStore.city = store.city
            foundStore.priceLevel = store.priceLevel
            foundStore.latitude = store.latitude
            foundStore.longitude = store.longitude
            foundStore.note = store.note
            foundStore.isFavorite = store.isFavorite
            foundStore.imageUri = store.imageUri
            save()
            syncFirestore(foundStore)
            Timber.i("Updated store [id=${store.id}, name=${store.name}]")
            true
        } else {
            Timber.w("Failed to update store: store with id=${store.id} not found")
            false
        }
    }

    fun delete(id: Long): Boolean {
        val foundStore = findOne(id)
        return if (foundStore != null) {
            stores.remove(foundStore)
            save()
            try {
                val db = FirebaseFirestore.getInstance()
                db.collection("favorite_stores").document(id.toString()).delete()
            } catch (e: Throwable) {
                Timber.e(e, "Error deleting store id=$id from Firestore")
            }
            Timber.i("Deleted store with id=$id")
            true
        } else {
            Timber.w("Failed to delete store: store with id=$id not found")
            false
        }
    }

    fun findOne(id: Long): TechStore? {
        val store = stores.find { s -> s.id == id }
        if (store != null) {
            Timber.d("Found store with id=$id: ${store.name}")
        } else {
            Timber.d("Store with id=$id not found")
        }
        return store
    }

    fun toggleFavorite(id: Long): Boolean {
        val foundStore = findOne(id)
        return if (foundStore != null) {
            foundStore.isFavorite = !foundStore.isFavorite
            save()
            syncFirestore(foundStore)
            Timber.i("Toggled favorite for store id=$id, isFavorite=${foundStore.isFavorite}")
            true
        } else {
            Timber.w("Failed to toggle favorite: store with id=$id not found")
            false
        }
    }

    private fun syncFirestore(store: TechStore) {
        try {
            val db = FirebaseFirestore.getInstance()
            val storeRef = db.collection("favorite_stores").document(store.id.toString())
            if (store.isFavorite) {
                storeRef.set(store)
            } else {
                storeRef.delete()
            }
        } catch (e: Throwable) {
            Timber.e(e, "Error syncing favorite store id=${store.id} with Firestore")
        }
    }
}
