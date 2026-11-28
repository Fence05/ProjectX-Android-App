package org.setu.projectx.models

import java.util.concurrent.atomic.AtomicLong
import timber.log.Timber

class TechStoreMemStore {
    private val stores = ArrayList<TechStore>()
    private val lastId = AtomicLong(0L)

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
        store.validate()
        store.id = lastId.incrementAndGet()
        stores.add(store)
        Timber.i("Created store [id=${store.id}, name=${store.name}, city=${store.city}]")
    }

    fun update(store: TechStore): Boolean {
        store.validate()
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
            Timber.i("Toggled favorite for store id=$id, isFavorite=${foundStore.isFavorite}")
            true
        } else {
            Timber.w("Failed to toggle favorite: store with id=$id not found")
            false
        }
    }
}
