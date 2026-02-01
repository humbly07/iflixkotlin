package com.example.iflix.ui

import android.os.Bundle
import android.view.View
import android.widget.ImageView
import android.widget.ProgressBar
import android.widget.TextView
import androidx.activity.viewModels
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout
import com.example.iflix.R
import com.example.iflix.models.Comment
import com.example.iflix.ui.viewmodel.CommentViewModel
import com.google.android.material.snackbar.Snackbar

/**
 * Enhanced Comment List Activity with ViewModel, SwipeRefresh, and Comment Deletion
 */
class CommentListActivity : AppCompatActivity(), CommentAdapter.OnItemClickListener {

    private val viewModel: CommentViewModel by viewModels()

    private lateinit var recycler: RecyclerView
    private lateinit var progress: ProgressBar
    private lateinit var swipeRefresh: SwipeRefreshLayout
    private lateinit var emptyStateView: View
    private lateinit var emptyIcon: ImageView
    private lateinit var emptyTitle: TextView
    private lateinit var emptyMessage: TextView
    private lateinit var emptyActionButton: com.google.android.material.button.MaterialButton
    private lateinit var commentInput: com.google.android.material.textfield.TextInputEditText
    private lateinit var commentSubmit: com.google.android.material.floatingactionbutton.FloatingActionButton
    private lateinit var adapter: CommentAdapter

    private var contentId: Int = 0
    private var currentUserId: Int = 0
    private var userRole: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_comment_list)

        contentId = intent.getIntExtra("content_id", 0)
        if (contentId == 0) {
            finish()
            return
        }

        // Get current user info from SharedPreferences
        val prefs = getSharedPreferences("app_prefs", MODE_PRIVATE)
        currentUserId = prefs.getInt("user_id", 0)
        userRole = prefs.getString("user_role", null)

        initViews()
        setupToolbar()
        setupRecyclerView()
        setupSwipeRefresh()
        setupEmptyState()
        setupCommentInput()
        observeViewModel()

        // Initial load
        viewModel.loadComments(this, contentId)
    }

    private fun initViews() {
        recycler = findViewById(R.id.commentRecycler)
        progress = findViewById(R.id.commentProgress)
        swipeRefresh = findViewById(R.id.swipeRefresh)
        
        // Get empty state views
        emptyStateView = findViewById(R.id.emptyState)
        emptyIcon = emptyStateView.findViewById(R.id.emptyIcon)
        emptyTitle = emptyStateView.findViewById(R.id.emptyTitle)
        emptyMessage = emptyStateView.findViewById(R.id.emptyMessage)
        emptyActionButton = emptyStateView.findViewById(R.id.emptyActionButton)
        
        commentInput = findViewById(R.id.commentInput)
        commentSubmit = findViewById(R.id.commentSubmit)
    }

    private fun setupToolbar() {
        val toolbar = findViewById<androidx.appcompat.widget.Toolbar>(R.id.toolbar)
        setSupportActionBar(toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        toolbar.setNavigationOnClickListener { onBackPressedDispatcher.onBackPressed() }
    }

    private fun setupRecyclerView() {
        adapter = CommentAdapter(this)
        recycler.layoutManager = LinearLayoutManager(this)
        recycler.adapter = adapter
    }

    private fun setupSwipeRefresh() {
        swipeRefresh.setColorSchemeResources(
            R.color.purple_500,
            R.color.purple_700,
            R.color.teal_200
        )
        swipeRefresh.setOnRefreshListener {
            viewModel.refresh(this)
        }
    }

    private fun setupEmptyState() {
        emptyActionButton.setOnClickListener {
            viewModel.refresh(this)
        }
    }

    private fun setupCommentInput() {
        commentSubmit.setOnClickListener {
            val text = commentInput.text.toString().trim()
            if (text.isNotEmpty()) {
                viewModel.createComment(this, contentId, text)
                commentInput.setText("")
            }
        }
    }

    private fun observeViewModel() {
        // Observe loading state
        viewModel.isLoading.observe(this) { isLoading ->
            progress.visibility = if (isLoading && adapter.itemCount == 0) View.VISIBLE else View.GONE
            swipeRefresh.isRefreshing = false
        }

        // Observe comment list
        viewModel.comments.observe(this) { comments ->
            adapter.submitList(comments)
            updateEmptyState(comments.isEmpty(), false)
        }

        // Observe error state
        viewModel.error.observe(this) { error ->
            error?.let {
                Snackbar.make(
                    findViewById(android.R.id.content),
                    it,
                    Snackbar.LENGTH_LONG
                ).setAction(R.string.retry) {
                    viewModel.refresh(this)
                }.show()
                viewModel.clearError()
            }
        }

        // Observe operation result
        viewModel.operationResult.observe(this) { success ->
            if (success) {
                viewModel.resetOperationResult()
            }
        }
    }

    private fun updateEmptyState(isEmpty: Boolean, isError: Boolean) {
        if (isEmpty) {
            recycler.visibility = View.GONE
            emptyStateView.visibility = View.VISIBLE

            if (isError) {
                emptyIcon.setImageResource(android.R.drawable.ic_dialog_alert)
                emptyTitle.text = getString(R.string.error_loading)
                emptyMessage.visibility = View.VISIBLE
                emptyMessage.text = getString(R.string.error_network)
                emptyActionButton.visibility = View.VISIBLE
                emptyActionButton.text = getString(R.string.retry)
            } else {
                emptyIcon.setImageResource(android.R.drawable.ic_menu_edit)
                emptyTitle.text = getString(R.string.no_comments)
                emptyMessage.visibility = View.GONE
                emptyActionButton.visibility = View.GONE
            }
        } else {
            recycler.visibility = View.VISIBLE
            emptyStateView.visibility = View.GONE
        }
    }

    override fun onItemClick(item: Comment) {
        // Check if user can delete this comment
        if (viewModel.canDeleteComment(item, currentUserId, userRole)) {
            showDeleteConfirmation(item)
        }
    }

    private fun showDeleteConfirmation(comment: Comment) {
        AlertDialog.Builder(this)
            .setTitle(R.string.delete_comment)
            .setMessage(R.string.confirm_delete_comment)
            .setPositiveButton(R.string.delete) { _, _ ->
                viewModel.deleteComment(this, comment.id)
            }
            .setNegativeButton(R.string.cancel, null)
            .show()
    }
}
