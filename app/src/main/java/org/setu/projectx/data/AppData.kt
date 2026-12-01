package org.setu.projectx

import android.content.Context
import org.setu.projectx.models.TechStoreMemStore
import java.io.File

object AppData {

    lateinit var TechStores: TechStoreMemStore
        private set

    fun initialize(context: Context) {
        val file = File(
            context.filesDir,
            "tech_stores.json"
        )

        TechStores = TechStoreMemStore(file)
    }

    init {
        try {
            val tempFile = File.createTempFile("tech_stores_test", ".json")
            TechStores = TechStoreMemStore(tempFile)
        } catch (_: Throwable) {
            // Ignored on Android runtime where context is provided via initialize()
        }
    }
}
