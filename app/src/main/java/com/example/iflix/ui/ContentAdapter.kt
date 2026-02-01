package com.example.iflix.ui

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.bumptech.glide.load.resource.drawable.DrawableTransitionOptions
import com.example.iflix.R
import com.example.iflix.models.Content

/**
 * Adapter for displaying content items with thumbnail images using Glide
 */
class ContentAdapter(
    private val listener: OnItemClickListener,
    private val showDescription: Boolean = false
) : ListAdapter<Content, ContentAdapter.VH>(DIFF) {

    interface OnItemClickListener {
        fun onItemClick(item: Content)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val v = LayoutInflater.from(parent.context).inflate(R.layout.item_content, parent, false)
        return VH(v)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        val item = getItem(position)
        holder.bind(item, showDescription)
        holder.itemView.setOnClickListener { listener.onItemClick(item) }
    }

    /**
     * ViewHolder for content items
     */
    inner class VH(view: View) : RecyclerView.ViewHolder(view) {
        private val thumbnail: ImageView = view.findViewById(R.id.itemThumbnail)
        private val title: TextView = view.findViewById(R.id.itemTitle)
        private val description: TextView = view.findViewById(R.id.itemDescription)
        private val contentType: TextView = view.findViewById(R.id.itemContentType)

        fun bind(item: Content, showDesc: Boolean) {
            title.text = item.title ?: "Untitled"

            // Show description if enabled and available
            if (showDesc && !item.description.isNullOrEmpty()) {
                description.visibility = View.VISIBLE
                description.text = item.description
            } else {
                description.visibility = View.GONE
            }

            // Set content type badge
            contentType.text = item.contentType?.replaceFirstChar { it.uppercase() } ?: "Content"

            // Load thumbnail using Glide
            loadThumbnail(item.thumbnail)
        }

        private fun loadThumbnail(thumbnailUrl: String?) {
            Glide.with(itemView.context)
                .load(thumbnailUrl)
                .placeholder(R.drawable.ic_launcher_foreground)
                .error(R.drawable.ic_launcher_foreground)
                .transition(DrawableTransitionOptions.withCrossFade())
                .centerCrop()
                .into(thumbnail)
        }
    }

    companion object {
        private val DIFF = object : DiffUtil.ItemCallback<Content>() {
            override fun areItemsTheSame(oldItem: Content, newItem: Content) = oldItem.id == newItem.id
            override fun areContentsTheSame(oldItem: Content, newItem: Content) = oldItem == newItem
        }
    }
}

