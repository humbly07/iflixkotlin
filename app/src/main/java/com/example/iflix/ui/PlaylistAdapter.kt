package com.example.iflix.ui

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.iflix.R
import com.example.iflix.models.Playlist

class PlaylistAdapter(private val listener: OnItemClickListener) : ListAdapter<Playlist, PlaylistAdapter.VH>(DIFF) {
    interface OnItemClickListener { fun onItemClick(item: Playlist) }
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val v = LayoutInflater.from(parent.context).inflate(R.layout.item_playlist, parent, false)
        return VH(v)
    }
    override fun onBindViewHolder(holder: VH, position: Int) {
        val item = getItem(position)
        holder.title.text = item.title
        holder.itemView.setOnClickListener { listener.onItemClick(item) }
    }
    class VH(view: View) : RecyclerView.ViewHolder(view) { val title: TextView = view.findViewById(R.id.itemTitle) }
    companion object { private val DIFF = object : DiffUtil.ItemCallback<Playlist>() { override fun areItemsTheSame(a: Playlist, b: Playlist) = a.id==b.id; override fun areContentsTheSame(a: Playlist, b: Playlist)=a==b } }
}
