package com.photographygallery.app.ui

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.recyclerview.widget.RecyclerView
import com.photographygallery.app.R
import com.photographygallery.app.data.PhotoPost
import com.photographygallery.app.databinding.ItemPhotoBinding
import com.photographygallery.app.util.ImageCodec
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class PhotoAdapter(private val onEditClick: ((PhotoPost) -> Unit)? = null) :
    RecyclerView.Adapter<PhotoAdapter.PhotoViewHolder>() {

    private val items = mutableListOf<PhotoPost>()

    fun submitList(newItems: List<PhotoPost>) {
        items.clear()
        items.addAll(newItems)
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PhotoViewHolder {
        val binding = ItemPhotoBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return PhotoViewHolder(binding)
    }

    override fun onBindViewHolder(holder: PhotoViewHolder, position: Int) = holder.bind(items[position])
    override fun getItemCount(): Int = items.size

    inner class PhotoViewHolder(private val binding: ItemPhotoBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(post: PhotoPost) = with(binding) {
            photoTitle.text = post.photoTitle
            category.text = root.context.getString(R.string.category_format, post.category)
            rating.text = root.context.getString(R.string.rating_format, post.rating)
            usernameAndDate.text = root.context.getString(
                R.string.by_user_on_date,
                post.username,
                post.createdAt?.toDate()?.let(::formatDate) ?: root.context.getString(R.string.just_now)
            )
            description.text = post.description
            if (post.photoBase64.isNotBlank()) ImageCodec.loadDataUri(photo, post.photoBase64)
            else photo.setImageResource(android.R.drawable.ic_menu_report_image)
            editButton.isVisible = onEditClick != null
            editButton.setOnClickListener { onEditClick?.invoke(post) }
        }
    }

    private fun formatDate(date: Date): String =
        SimpleDateFormat("dd MMM yyyy, h:mm a", Locale.getDefault()).format(date)
}
