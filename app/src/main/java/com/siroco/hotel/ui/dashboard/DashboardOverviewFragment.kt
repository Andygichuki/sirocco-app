package com.siroco.hotel.ui.dashboard

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.siroco.hotel.HotelApplication
import com.siroco.hotel.R
import com.siroco.hotel.databinding.FragmentDashboardOverviewBinding
import com.siroco.hotel.models.Comment
import com.siroco.hotel.models.FeedPost
import com.siroco.hotel.services.FirestoreService
import com.siroco.hotel.utils.DatabaseMock
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class DashboardOverviewFragment : Fragment() {

    private var _binding: FragmentDashboardOverviewBinding? = null
    private val binding get() = _binding!!
    private lateinit var feedAdapter: FeedAdapter
    private val firestoreService = FirestoreService()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentDashboardOverviewBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupRecyclerView()
        setupSwipeRefresh()
        observeFeed()
    }

    private fun setupRecyclerView() {
        feedAdapter = FeedAdapter(
            onLikeClicked = { post -> handleLike(post) },
            onCommentClicked = { post -> showCommentsBottomSheet(post) },
            onShareClicked = { post -> handleShare(post) }
        )
        binding.rvHotelFeed.adapter = feedAdapter
    }

    private fun handleLike(post: FeedPost) {
        val updatedPost = post.copy(
            isLiked = !post.isLiked,
            likesCount = if (post.isLiked) post.likesCount - 1 else post.likesCount + 1
        )
        
        val currentList = feedAdapter.currentList.toMutableList()
        val index = currentList.indexOfFirst { it.id == post.id }
        if (index != -1) {
            currentList[index] = updatedPost
            feedAdapter.submitList(currentList)
        }

        val message = if (updatedPost.isLiked) "You liked this post" else "Like removed"
        Toast.makeText(requireContext(), message, Toast.LENGTH_SHORT).show()
    }

    private fun showCommentsBottomSheet(post: FeedPost) {
        val bottomSheetDialog = BottomSheetDialog(requireContext(), R.style.BottomSheetDialogTheme)
        val view = layoutInflater.inflate(R.layout.bottom_sheet_comments, null)
        bottomSheetDialog.setContentView(view)

        val rvComments = view.findViewById<RecyclerView>(R.id.rvComments)
        val etComment = view.findViewById<EditText>(R.id.etComment)
        val tvPostComment = view.findViewById<TextView>(R.id.tvPostComment)
        
        val commentsAdapter = CommentsAdapter()
        rvComments.layoutManager = LinearLayoutManager(requireContext())
        rvComments.adapter = commentsAdapter

        // Mock comments for the post
        val mockComments = listOf(
            Comment(postId = post.id, userId = "1", userName = "Sarah Wilson", text = "This looks amazing! Can't wait to visit."),
            Comment(postId = post.id, userId = "2", userName = "Michael Chen", text = "Great photography!"),
            Comment(postId = post.id, userId = "3", userName = "Emily Davis", text = "Is this available for booking next week?")
        )
        commentsAdapter.submitList(mockComments)

        tvPostComment.setOnClickListener {
            val commentText = etComment.text.toString().trim()
            if (commentText.isNotEmpty()) {
                val userId = HotelApplication.prefs.getUserId() ?: ""
                
                viewLifecycleOwner.lifecycleScope.launch {
                    val user = firestoreService.getUserDetails(userId)
                    val newComment = Comment(
                        postId = post.id,
                        userId = userId,
                        userName = user?.fullName ?: "Me",
                        text = commentText
                    )
                    
                    val newList = commentsAdapter.currentList.toMutableList()
                    newList.add(newComment)
                    commentsAdapter.submitList(newList)
                    rvComments.smoothScrollToPosition(newList.size - 1)
                    
                    etComment.text.clear()
                    Toast.makeText(requireContext(), "Comment posted", Toast.LENGTH_SHORT).show()
                }
            }
        }

        bottomSheetDialog.show()
    }

    private fun handleShare(post: FeedPost) {
        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, "Check out this post from Siroco Hotel")
            putExtra(Intent.EXTRA_TEXT, "${post.authorName}: ${post.description}\n\nShared from Siroco Hotel App")
        }
        startActivity(Intent.createChooser(shareIntent, "Share post via"))
    }

    private fun setupSwipeRefresh() {
        binding.swipeRefresh.setOnRefreshListener {
            viewLifecycleOwner.lifecycleScope.launch {
                delay(1500)
                binding.swipeRefresh.isRefreshing = false
            }
        }
    }

    private fun observeFeed() {
        viewLifecycleOwner.lifecycleScope.launch {
            DatabaseMock.feedPosts.collectLatest { posts ->
                feedAdapter.submitList(posts)
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
