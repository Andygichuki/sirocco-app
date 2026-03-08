package com.siroco.hotel.ui.dashboard

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.siroco.hotel.R
import com.siroco.hotel.models.Comment
import java.text.SimpleDateFormat
import java.util.*

class CommentsAdapter : ListAdapter<Comment, CommentsAdapter.CommentViewHolder>(CommentDiffCallback()) {

    class CommentViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val ivUserProfile: ImageView = itemView.findViewById(R.id.ivUserProfile)
        val tvCommenterName: TextView = itemView.findViewById(R.id.tvCommenterName)
        val tvCommentText: TextView = itemView.findViewById(R.id.tvCommentText)
        val tvCommentTime: TextView = itemView.findViewById(R.id.tvCommentTime)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CommentViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_comment, parent, false)
        return CommentViewHolder(view)
    }

    override fun onBindViewHolder(holder: CommentViewHolder, position: Int) {
        val comment = getItem(position)
        holder.tvCommenterName.text = comment.userName
        holder.tvCommentText.text = comment.text
        
        val sdf = SimpleDateFormat("h'h'", Locale.getDefault())
        holder.tvCommentTime.text = sdf.format(Date(comment.timestamp))

        Glide.with(holder.itemView.context)
            .load(comment.userProfileImage ?: R.drawable.ic_profile)
            .circleCrop()
            .placeholder(R.drawable.ic_profile)
            .into(holder.ivUserProfile)
    }

    class CommentDiffCallback : DiffUtil.ItemCallback<Comment>() {
        override fun areItemsTheSame(oldItem: Comment, newItem: Comment): Boolean = oldItem.id == newItem.id
        override fun areContentsTheSame(oldItem: Comment, newItem: Comment): Boolean = oldItem == newItem
    }
}