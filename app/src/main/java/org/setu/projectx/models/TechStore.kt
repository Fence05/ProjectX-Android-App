package org.setu.projectx.models

/**
 * Data class representing a single tech store or repair shop.
 * Kotlin automatically generates toString(), equals(), hashCode(), and copy().
 */
data class TechStore(
    var id: Long = 0L,
    var name: String = "",
    var city: String = "",
    var description: String = "",
    var priceLevel: Int = 1,        // 1 = cheap, 2 = median, 3 = expensive
    var latitude: Double = 0.0,
    var longitude: Double = 0.0,
    var note: String = "",
    var isFavorite: Boolean = false,
    var imageUri: String? = null
) {
    fun validate() {
        require(name.isNotBlank()) {
            "Store name must not be empty."
        }
        require(latitude.isFinite() && latitude in -90.0..90.0) {
            "Latitude must be between -90 and 90."
        }
        require(longitude.isFinite() && longitude in -180.0..180.0) {
            "Longitude must be between -180 and 180."
        }
    }
}
