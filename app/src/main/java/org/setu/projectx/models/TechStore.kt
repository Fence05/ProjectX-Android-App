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
    fun validateNote() {
        require(note.length <= 500) { "Note is too long (maximum 500 characters)." }
        require(note.isNotBlank()) { "Note cannot be empty." }
    }
}
