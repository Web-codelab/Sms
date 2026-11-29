package com.webcodelab.smsvault

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.card.MaterialCardView

class YoutubeSongAdapter(
    private val onSongClicked: (YoutubeVideoItem) -> Unit
) : ListAdapter<YoutubeVideoItem, YoutubeSongAdapter.SongViewHolder>(DiffCallback()) {

    class DiffCallback : DiffUtil.ItemCallback<YoutubeVideoItem>() {
        override fun areItemsTheSame(oldItem: YoutubeVideoItem, newItem: YoutubeVideoItem): Boolean {
            return oldItem.videoId == newItem.videoId
        }
        override fun areContentsTheSame(oldItem: YoutubeVideoItem, newItem: YoutubeVideoItem): Boolean {
            return oldItem == newItem
        }
    }

    class SongViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val card: MaterialCardView = view.findViewById(R.id.cardSongItem)
        val tvTitle: TextView = view.findViewById(R.id.tvSongTitle)
        val tvChannel: TextView = view.findViewById(R.id.tvSongChannel)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): SongViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_youtube_song, parent, false)
        return SongViewHolder(view)
    }

    override fun onBindViewHolder(holder: SongViewHolder, position: Int) {
        val item = getItem(position)
        holder.tvTitle.text = item.title
        holder.tvChannel.text = item.channelTitle
        holder.card.setOnClickListener { onSongClicked(item) }
    }
}
