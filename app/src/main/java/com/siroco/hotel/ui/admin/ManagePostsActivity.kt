package com.siroco.hotel.ui.admin

import android.os.Bundle
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.siroco.hotel.HotelApplication
import com.siroco.hotel.R
import com.siroco.hotel.databinding.ActivityManagePostsBinding
import com.siroco.hotel.models.Comment
import com.siroco.hotel.models.FeedPost
import com.siroco.hotel.services.FirestoreService
import com.siroco.hotel.ui.dashboard.CommentsAdapter
import com.siroco.hotel.ui.dashboard.FeedAdapter
import com.siroco.hotel.utils.DatabaseMock
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class ManagePostsActivity : AppCompatActivity() {

    private lateinit var binding: ActivityManagePostsBinding
    private lateinit var feedAdapter: FeedAdapter
    private val firestoreService = FirestoreService()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityManagePostsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupToolbar()
        setupRecyclerView()
        setupSwipeRefresh()
        observeFeed()
    }

    private fun setupToolbar() {
        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        binding.toolbar.setNavigationOnClickListener { onBackPressed() }
    }

    private fun setupRecyclerView() {
        feedAdapter = FeedAdapter(
            onLikeClicked = { post -> /* Admin can just view likes */ },
            onCommentClicked = { post -> showCommentsBottomSheet(post) },
            onShareClicked = { post -> /* Admin can view shares if tracked */ }
        )
        binding.rvPosts.layoutManager = LinearLayoutManager(this)
        binding.rvPosts.adapter = feedAdapter
    }

    private fun showCommentsBottomSheet(post: FeedPost) {
        val bottomSheetDialog = BottomSheetDialog(this, R.style.BottomSheetDialogTheme)
        val view = layoutInflater.inflate(R.layout.bottom_sheet_comments, null)
        bottomSheetDialog.setContentView(view)

        val rvComments = view.findViewById<RecyclerView>(R.id.rvComments)
        val etComment = view.findViewById<EditText>(R.id.etComment)
        val tvPostComment = view.findViewById<TextView>(R.id.tvPostComment)
        
        val commentsAdapter = CommentsAdapter()
        rvComments.layoutManager = LinearLayoutManager(this)
        rvComments.adapter = commentsAdapter

        // Mock comments
        val mockComments = listOf(
            Comment(postId = post.id, userId = "1", userName = "Sarah Wilson", text = "This looks amazing! Can't wait to visit."),
            Comment(postId = post.id, userId = "2", userName = "Michael Chen", text = "Great photography!")
        )
        commentsAdapter.submitList(mockComments)

        tvPostComment.setOnClickListener {
            val commentText = etComment.text.toString().trim()
            if (commentText.isNotEmpty()) {
                val userId = HotelApplication.prefs.getUserId() ?: ""
                lifecycleScope.launch {
                    val user = firestoreService.getUserDetails(userId)
                    val newComment = Comment(
                        postId = post.id,
                        userId = userId,
                        userName = "Admin (${user?.fullName ?: "Me"})",
                        text = commentText
                    )
                    val newList = commentsAdapter.currentList.toMutableList()
                    newList.add(newComment)
                    commentsAdapter.submitList(newList)
                    rvComments.smoothScrollToPosition(newList.size - 1)
                    etComment.text.clear()
                }
            }
        }

        bottomSheetDialog.show()
    }

    private fun setupSwipeRefresh() {
        binding.swipeRefresh.setOnRefreshListener {
            lifecycleScope.launch {
                delay(1000)
                binding.swipeRefresh.isRefreshing = false
            }
        }
    }

    private fun observeFeed() {
        lifecycleScope.launch {
            DatabaseMock.feedPosts.collectLatest { posts ->
                feedAdapter.submitList(posts)
            }
        }
    }
}