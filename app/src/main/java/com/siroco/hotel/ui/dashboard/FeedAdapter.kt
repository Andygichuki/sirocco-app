package com.siroco.hotel.ui.dashboard

import android.content.Intent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.siroco.hotel.R
import com.siroco.hotel.models.FeedPost

class FeedAdapter(
    private val onLikeClicked: (FeedPost) -> Unit,
    private val onCommentClicked: (FeedPost) -> Unit,
    private val onShareClicked: (FeedPost) -> Unit
) : ListAdapter<FeedPost, FeedAdapter.FeedViewHolder>(FeedDiffCallback()) {

    class FeedViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val ivAuthorProfile: ImageView = itemView.findViewById(R.id.ivAuthorProfile)
        val tvAuthorName: TextView = itemView.findViewById(R.id.tvAuthorName)
        val ivPostImage: ImageView = itemView.findViewById(R.id.ivPostImage)
        val tvLikesCount: TextView = itemView.findViewById(R.id.tvLikesCount)
        val tvPostDescription: TextView = itemView.findViewById(R.id.tvPostDescription)
        val tvPostTime: TextView = itemView.findViewById(R.id.tvPostTime)
        val ivLike: ImageView = itemView.findViewById(R.id.ivLike)
        val ivComment: ImageView = itemView.findViewById(R.id.ivComment)
        val ivShare: ImageView = itemView.findViewById(R.id.ivShare)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): FeedViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_feed_post, parent, false)
        return FeedViewHolder(view)
    }

    override fun onBindViewHolder(holder: FeedViewHolder, position: Int) {
        val post = getItem(position)
        
        holder.tvAuthorName.text = post.authorName
        holder.tvLikesCount.text = "${post.likesCount} likes"
        holder.tvPostDescription.text = post.description
        holder.tvPostTime.text = post.timeAgo

        // Priority to imageResId if provided (for local mock data)
        if (post.imageResId != null) {
            holder.ivPostImage.setImageResource(post.imageResId)
        } else if (post.imageUrl != null) {
            Glide.with(holder.itemView.context)
                .load(post.imageUrl)
                .placeholder(R.drawable.safari_bg)
                .centerCrop()
                .into(holder.ivPostImage)
        } else {
            holder.ivPostImage.setImageResource(R.drawable.safari_bg)
        }

        // Default author image if none provided
        post.authorImage?.let {
            holder.ivAuthorProfile.setImageResource(it)
        } ?: run {
            holder.ivAuthorProfile.setImageResource(R.drawable.ic_profile)
        }

        // Like icon state
        if (post.isLiked) {
            holder.ivLike.setImageResource(android.R.drawable.btn_star_big_on)
        } else {
            holder.ivLike.setImageResource(android.R.drawable.btn_star_big_off)
        }

        // Interaction Listeners
        holder.ivLike.setOnClickListener {
            onLikeClicked(post)
        }

        holder.ivComment.setOnClickListener {
            onCommentClicked(post)
        }

        holder.ivShare.setOnClickListener {
            onShareClicked(post)
        }
        
        // Add a simple fade-in animation
        holder.itemView.alpha = 0f
        holder.itemView.animate().alpha(1f).setDuration(500).start()
    }

    class FeedDiffCallback : DiffUtil.ItemCallback<FeedPost>() {
        override fun areItemsTheSame(oldItem: FeedPost, newItem: FeedPost): Boolean {
            return oldItem.id == newItem.id
        }

        override fun areContentsTheSame(oldItem: FeedPost, newItem: FeedPost): Boolean {
            return oldItem == newItem
        }
    }
}
