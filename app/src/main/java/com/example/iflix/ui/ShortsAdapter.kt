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
 * Adapter for TikTok-style Shorts vertical scrolling
 */
class ShortsAdapter(
    private val listener: OnItemClickListener
) : ListAdapter<Content, ShortsAdapter.VH>(DIFF) {

    interface OnItemClickListener {
        fun onLikeClick(item: Content)
        fun onCommentClick(item: Content)
        fun onShareClick(item: Content)
        fun onProfileClick(item: Content)
        fun onItemClick(item: Content)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val v = LayoutInflater.from(parent.context).inflate(R.layout.item_shorts, parent, false)
        return VH(v)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        val item = getItem(position)
        holder.bind(item)
        holder.itemView.setOnClickListener { listener.onItemClick(item) }
    }

    inner class VH(view: View) : RecyclerView.ViewHolder(view) {
        private val thumbnail: ImageView = view.findViewById(R.id.shortsThumbnail)
        private val title: TextView = view.findViewById(R.id.shortsTitle)
        private val creatorName: TextView = view.findViewById(R.id.shortsCreatorName)
        private val creatorAvatar: ImageView = view.findViewById(R.id.shortsCreatorAvatar)
        private val viewCount: TextView = view.findViewById(R.id.shortsViewCount)
        private val likeCount: TextView = view.findViewById(R.id.shortsLikeCount)
        private val commentCount: TextView = view.findViewById(R.id.shortsCommentCount)
        private val likeIcon: ImageView = view.findViewById(R.id.shortsLikeIcon)
        
        private var isLiked = false

        fun bind(item: Content) {
            // Title
            title.text = item.title ?: "Untitled Short"
            
            // Creator info
            creatorName.text = item.creatorName ?: "@creator"
            
            // View count
            viewCount.text = item.getFormattedViewCount()
            
            // Like count
            likeCount.text = formatCount(item.likeCount)
            commentCount.text = formatCount(item.commentCount)
            
            // Load thumbnail
            loadThumbnail(item.thumbnail)
            
            // Load creator avatar
            loadAvatar(item.creatorAvatar)
            
            // Setup click listeners
            setupClickListeners(item)
        }

        private fun loadThumbnail(url: String?) {
            Glide.with(itemView.context)
                .load(url)
                .placeholder(R.drawable.ic_launcher_foreground)
                .error(R.drawable.ic_launcher_foreground)
                .transition(DrawableTransitionOptions.withCrossFade())
                .centerCrop()
                .into(thumbnail)
        }

        private fun loadAvatar(url: String?) {
            Glide.with(itemView.context)
                .load(url)
                .placeholder(R.drawable.ic_launcher_foreground)
                .error(R.drawable.ic_launcher_foreground)
                .transition(DrawableTransitionOptions.withCrossFade())
                .circleCrop()
                .into(creatorAvatar)
        }

        private fun setupClickListeners(item: Content) {
            likeIcon.setOnClickListener {
                isLiked = !isLiked
                likeIcon.setImageResource(
                    if (isLiked) R.drawable.ic_favorite_filled 
                    else R.drawable.ic_favorite_border
                )
                listener.onLikeClick(item)
            }
            
            itemView.findViewById<View>(R.id.shortsCommentLayout).setOnClickListener {
                listener.onCommentClick(item)
            }
            
            itemView.findViewById<View>(R.id.shortsShareLayout).setOnClickListener {
                listener.onShareClick(item)
            }
            
            creatorAvatar.setOnClickListener {
                listener.onProfileClick(item)
            }
        }

        private fun formatCount(count: Int): String {
            return when {
                count >= 1_000_000 -> String.format("%.1fM", count / 1_000_000.0)
                count >= 1_000 -> String.format("%.1fK", count / 1_000.0)
                else -> count.toString()
            }
        }
    }

    companion object {
        private val DIFF = object : DiffUtil.ItemCallback<Content>() {
            override fun areItemsTheSame(oldItem: Content, newItem: Content) = oldItem.id == newItem.id
            override fun areContentsTheSame(oldItem: Content, newItem: Content) = oldItem == newItem
        }
    }
}
