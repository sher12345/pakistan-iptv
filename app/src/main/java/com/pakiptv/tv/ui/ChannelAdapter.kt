package com.pakiptv.tv.ui

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.pakiptv.tv.R
import com.pakiptv.tv.data.Channel

class ChannelAdapter(
    private val onClick: (Channel) -> Unit
) : ListAdapter<Channel, ChannelAdapter.ChannelViewHolder>(DIFF) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ChannelViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_channel, parent, false)
        return ChannelViewHolder(view, onClick)
    }

    override fun onBindViewHolder(holder: ChannelViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    class ChannelViewHolder(
        itemView: View,
        private val onClick: (Channel) -> Unit
    ) : RecyclerView.ViewHolder(itemView) {

        private val logo: android.widget.ImageView = itemView.findViewById(R.id.channelLogo)
        private val name: android.widget.TextView = itemView.findViewById(R.id.channelName)
        private val group: android.widget.TextView = itemView.findViewById(R.id.channelGroup)

        fun bind(channel: Channel) {
            name.text = channel.name
            group.text = channel.groupTitle ?: ""
            group.visibility = if (channel.groupTitle.isNullOrBlank()) View.GONE else View.VISIBLE

            if (!channel.logoUrl.isNullOrBlank()) {
                Glide.with(logo.context)
                    .load(channel.logoUrl)
                    .placeholder(R.drawable.ic_tv_placeholder)
                    .error(R.drawable.ic_tv_placeholder)
                    .into(logo)
            } else {
                logo.setImageResource(R.drawable.ic_tv_placeholder)
            }

            itemView.setOnClickListener { onClick(channel) }
        }
    }

    companion object {
        private val DIFF = object : DiffUtil.ItemCallback<Channel>() {
            override fun areItemsTheSame(oldItem: Channel, newItem: Channel) =
                oldItem.streamUrl == newItem.streamUrl

            override fun areContentsTheSame(oldItem: Channel, newItem: Channel) =
                oldItem == newItem
        }
    }
}
