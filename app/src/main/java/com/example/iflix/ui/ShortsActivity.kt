package com.example.iflix.ui

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import androidx.viewpager2.widget.ViewPager2
import com.example.iflix.R
import com.example.iflix.models.Content
import com.example.iflix.ui.viewmodel.ContentViewModel
import com.google.android.material.snackbar.Snackbar

/**
 * TikTok-style Shorts Activity with vertical video scrolling
 */
class ShortsActivity : AppCompatActivity() {

    private val viewModel: ContentViewModel by viewModels()
    private lateinit var viewPager: ViewPager2
    private lateinit var progress: View
    private lateinit var backButton: View

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_shorts)

        initViews()
        setupViewPager()
        observeViewModel()
        loadShorts()
    }

    private fun initViews() {
        viewPager = findViewById(R.id.shortsViewPager)
        progress = findViewById(R.id.shortsLoadingProgress)
        backButton = findViewById(R.id.shortsBackButton)

        backButton.setOnClickListener {
            finish()
        }
    }

    private fun setupViewPager() {
        val adapter = ShortsAdapterImpl(this, object : ShortsAdapter.OnItemClickListener {
            override fun onLikeClick(item: Content) {
                // Handle like - would call API
                Snackbar.make(
                    findViewById(android.R.id.content),
                    "Liked!",
                    Snackbar.LENGTH_SHORT
                ).show()
            }

            override fun onCommentClick(item: Content) {
                // Navigate to comments
                val intent = Intent(this@ShortsActivity, CommentListActivity::class.java)
                intent.putExtra("content_id", item.id)
                startActivity(intent)
            }

            override fun onShareClick(item: Content) {
                // Share content
                val shareIntent = Intent(Intent.ACTION_SEND).apply {
                    type = "text/plain"
                    putExtra(Intent.EXTRA_SUBJECT, item.title)
                    putExtra(Intent.EXTRA_TEXT, "Check out this short: ${item.title}")
                }
                startActivity(Intent.createChooser(shareIntent, "Share via"))
            }

            override fun onProfileClick(item: Content) {
                // Navigate to profile
                Snackbar.make(
                    findViewById(android.R.id.content),
                    "Profile: ${item.creatorName}",
                    Snackbar.LENGTH_SHORT
                ).show()
            }

            override fun onItemClick(item: Content) {
                // Toggle play/pause or show details
            }
        })
        
        viewPager.adapter = adapter
        viewPager.orientation = ViewPager2.ORIENTATION_VERTICAL
        
        // Register page change callback
        viewPager.registerOnPageChangeCallback(object : ViewPager2.OnPageChangeCallback() {
            override fun onPageSelected(position: Int) {
                super.onPageSelected(position)
                // Track view for analytics
            }
        })
    }

    private fun observeViewModel() {
        viewModel.isLoading.observe(this) { isLoading ->
            progress.visibility = if (isLoading) View.VISIBLE else View.GONE
        }

        viewModel.error.observe(this) { error ->
            error?.let {
                Snackbar.make(
                    findViewById(android.R.id.content),
                    it,
                    Snackbar.LENGTH_LONG
                ).setAction(R.string.retry) {
                    loadShorts()
                }.show()
                viewModel.clearError()
            }
        }

        viewModel.shorts.observe(this) { shorts ->
            (viewPager.adapter as? ShortsAdapterImpl)?.submitList(shorts)
        }
    }

    private fun loadShorts() {
        viewModel.loadShorts(this)
    }

    override fun onResume() {
        super.onResume()
        // Resume any video playback if implemented
    }

    override fun onPause() {
        super.onPause()
        // Pause video playback if implemented
    }
}

/**
 * Simple adapter implementation for ViewPager2
 */
class ShortsAdapterImpl(
    private val activity: AppCompatActivity,
    private val listener: ShortsAdapter.OnItemClickListener
) : ListAdapter<Content, ShortsAdapterImpl.VH>(DIFF) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val v = LayoutInflater.from(parent.context).inflate(R.layout.item_shorts, parent, false)
        return VH(v)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        holder.bind(getItem(position), listener)
    }

    class VH(view: View) : RecyclerView.ViewHolder(view) {
        private val thumbnail: android.widget.ImageView = view.findViewById(R.id.shortsThumbnail)
        private val title: android.widget.TextView = view.findViewById(R.id.shortsTitle)
        private val creatorName: android.widget.TextView = view.findViewById(R.id.shortsCreatorName)
        private val creatorAvatar: android.widget.ImageView = view.findViewById(R.id.shortsCreatorAvatar)
        private val viewCount: android.widget.TextView = view.findViewById(R.id.shortsViewCount)
        private val likeCount: android.widget.TextView = view.findViewById(R.id.shortsLikeCount)
        private val commentCount: android.widget.TextView = view.findViewById(R.id.shortsCommentCount)
        private val likeIcon: android.widget.ImageView = view.findViewById(R.id.shortsLikeIcon)

        private var isLiked = false

        fun bind(item: Content, listener: ShortsAdapter.OnItemClickListener) {
            title.text = item.title ?: "Untitled Short"
            creatorName.text = item.creatorName ?: "@creator"
            viewCount.text = item.getFormattedViewCount()
            likeCount.text = formatCount(item.likeCount)
            commentCount.text = formatCount(item.commentCount)

            // Load thumbnail
            com.bumptech.glide.Glide.with(itemView.context)
                .load(item.thumbnail)
                .placeholder(R.drawable.ic_launcher_foreground)
                .error(R.drawable.ic_launcher_foreground)
                .centerCrop()
                .into(thumbnail)

            // Load creator avatar
            com.bumptech.glide.Glide.with(itemView.context)
                .load(item.creatorAvatar)
                .placeholder(R.drawable.ic_launcher_foreground)
                .circleCrop()
                .into(creatorAvatar)

            // Setup click listeners
            likeIcon.setOnClickListener {
                isLiked = !isLiked
                likeIcon.setImageResource(
                    if (isLiked) R.drawable.ic_favorite_filled 
                    else R.drawable.ic_favorite_border
                )
                listener.onLikeClick(item)
            }
            
            itemView.findViewById<View>(R.id.shortsCommentLayout)?.setOnClickListener {
                listener.onCommentClick(item)
            }
            
            itemView.findViewById<View>(R.id.shortsShareLayout)?.setOnClickListener {
                listener.onShareClick(item)
            }
            
            creatorAvatar.setOnClickListener {
                listener.onProfileClick(item)
            }
            
            itemView.setOnClickListener {
                listener.onItemClick(item)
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
