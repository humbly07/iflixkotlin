package com.example.iflix.ui

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.iflix.R
import com.example.iflix.models.Comment
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Adapter for displaying comments with timestamps
 */
class CommentAdapter(
    private val listener: OnItemClickListener
) : ListAdapter<Comment, CommentAdapter.VH>(DIFF) {

    interface OnItemClickListener {
        fun onItemClick(item: Comment)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val v = LayoutInflater.from(parent.context).inflate(R.layout.item_comment, parent, false)
        return VH(v)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        val item = getItem(position)
        holder.bind(item)
        holder.itemView.setOnClickListener { listener.onItemClick(item) }
    }

    inner class VH(view: View) : RecyclerView.ViewHolder(view) {
        private val text: TextView = view.findViewById(R.id.commentText)
        private val timestamp: TextView = view.findViewById(R.id.commentTimestamp)

        fun bind(item: Comment) {
            text.text = item.comment ?: ""

            // Format timestamp
            item.createdAt?.let { createdAt ->
                try {
                    // Try to parse the date string
                    val date = parseDate(createdAt)
                    timestamp.text = formatRelativeTime(date)
                } catch (e: Exception) {
                    timestamp.text = createdAt
                }
            } ?: run {
                timestamp.visibility = View.GONE
            }
        }

        private fun parseDate(dateString: String): Date {
            // Try common date formats
            val formats = listOf(
                "yyyy-MM-dd HH:mm:ss",
                "yyyy-MM-dd'T'HH:mm:ss",
                "yyyy-MM-dd'T'HH:mm:ssZ",
                "yyyy-MM-dd",
                "MMM dd, yyyy HH:mm",
                "MMM dd, yyyy"
            )

            for (format in formats) {
                try {
                    val sdf = SimpleDateFormat(format, Locale.getDefault())
                    return sdf.parse(dateString) ?: continue
                } catch (e: Exception) {
                    continue
                }
            }

            // If no format matches, return current date
            return Date()
        }

        private fun formatRelativeTime(date: Date): String {
            val now = System.currentTimeMillis()
            val diff = now - date.time

            return when {
                diff < 60_000 -> "Just now"
                diff < 3_600_000 -> "${diff / 60_000} minutes ago"
                diff < 86_400_000 -> "${diff / 3_600_000} hours ago"
                diff < 604_800_000 -> "${diff / 86_400_000} days ago"
                else -> {
                    val sdf = SimpleDateFormat("MMM dd, yyyy", Locale.getDefault())
                    sdf.format(date)
                }
            }
        }
    }

    companion object {
        private val DIFF = object : DiffUtil.ItemCallback<Comment>() {
            override fun areItemsTheSame(oldItem: Comment, newItem: Comment) = oldItem.id == newItem.id
            override fun areContentsTheSame(oldItem: Comment, newItem: Comment) = oldItem == newItem
        }
    }
}

