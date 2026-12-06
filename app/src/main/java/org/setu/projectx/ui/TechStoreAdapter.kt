package org.setu.projectx.ui

import android.graphics.BitmapFactory
import android.net.Uri
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import org.setu.projectx.models.TechStore
import org.setu.projectx.R

class TechStoreAdapter(
    private var stores: List<TechStore>,
    private val onDetails: ((TechStore) -> Unit)? = null,
    private val onEdit: ((TechStore) -> Unit)? = null,
    private val onDelete: ((TechStore) -> Unit)? = null,
    private val onFavoriteToggle: ((TechStore) -> Unit)? = null,
    private val onNoteEdit: ((TechStore) -> Unit)? = null,
    private val onImageSelect: ((TechStore) -> Unit)? = null
) : RecyclerView.Adapter<TechStoreAdapter.MainHolder>() {

    class MainHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val storeImage: ImageView = itemView.findViewById(R.id.storeImage)
        val storeTitle: TextView = itemView.findViewById(R.id.storeTitle)
        val cityText: TextView = itemView.findViewById(R.id.cityText)
        val coordinatesText: TextView = itemView.findViewById(R.id.coordinatesText)
        val descriptionText: TextView = itemView.findViewById(R.id.descriptionText)
        val userFinishedNote: TextView? = itemView.findViewById(R.id.userFinishedNote)
        val userOwnNotes: TextView? = itemView.findViewById(R.id.userOwnNotes)
        val button_Edit_Note: Button? = itemView.findViewById(R.id.button_Edit_Note)
        val button_Select_Image: Button? = itemView.findViewById(R.id.button_Select_Image)
        val favoritesButton: Button? = itemView.findViewById(R.id.FavoritesButton)
        val detailsButton: Button? = itemView.findViewById(R.id.detailsButton)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MainHolder {
        val layoutId = if (onNoteEdit != null) R.layout.favorites_card_store else R.layout.card_store
        val view = LayoutInflater.from(parent.context)
            .inflate(layoutId, parent, false)
        return MainHolder(view)
    }

    override fun onBindViewHolder(
        holder: MainHolder,
        position: Int
    ) {
        val store = stores[position]

        val imageUri = store.imageUri?.let { if (it.isNotBlank()) Uri.parse(it) else null }
        setImageSafely(holder.storeImage, imageUri)

        holder.storeTitle.text = "${store.id}: ${store.name}"
        holder.cityText.text = store.city
        holder.coordinatesText.text = "Lat: ${store.latitude}, Long: ${store.longitude}"
        holder.descriptionText.text = store.description

        val noteTextView = holder.userFinishedNote ?: holder.userOwnNotes
        if (store.note.isNotEmpty()) {
            noteTextView?.text = store.note
            noteTextView?.visibility = View.VISIBLE
        } else {
            noteTextView?.visibility = View.GONE
        }

        holder.favoritesButton?.setText(
            if (store.isFavorite) R.string.remove_favorite else R.string.save_favorite
        )

        holder.detailsButton?.setOnClickListener { onDetails?.invoke(store) }
        holder.itemView.setOnClickListener { onEdit?.invoke(store) }
        holder.favoritesButton?.setOnClickListener { onFavoriteToggle?.invoke(store) }
        holder.button_Edit_Note?.setOnClickListener { onNoteEdit?.invoke(store) }
    }

    private fun setImageSafely(imageView: ImageView, uri: Uri?) {
        if (uri == null) {
            imageView.setImageResource(android.R.drawable.ic_menu_gallery)
            return
        }
        try {
            val options = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            imageView.context.contentResolver.openInputStream(uri)?.use { stream ->
                BitmapFactory.decodeStream(stream, null, options)
            }
            if (options.outWidth > 4096 || options.outHeight > 4096 || (options.outWidth.toLong() * options.outHeight > 16_000_000L)) {
                imageView.setImageDrawable(null)
            } else {
                imageView.setImageURI(uri)
            }
        } catch (_: Throwable) {
            imageView.setImageDrawable(null)
        }
    }

    override fun getItemCount(): Int {
        return stores.size
    }

    fun updateStores(newStores: List<TechStore>) {
        stores = newStores
        notifyDataSetChanged()
    }
}
