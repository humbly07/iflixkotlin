package com.example.iflix.ui

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.ImageView
import android.widget.ProgressBar
import android.widget.TextView
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout
import com.example.iflix.R
import com.example.iflix.models.Playlist
import com.example.iflix.ui.viewmodel.PlaylistViewModel
import com.google.android.material.snackbar.Snackbar

/**
 * Enhanced Playlist List Activity with ViewModel and SwipeRefresh
 */
class PlaylistListActivity : AppCompatActivity(), PlaylistAdapter.OnItemClickListener {

    private val viewModel: PlaylistViewModel by viewModels()

    private lateinit var recycler: RecyclerView
    private lateinit var progress: ProgressBar
    private lateinit var swipeRefresh: SwipeRefreshLayout
    private lateinit var emptyStateView: View
    private lateinit var emptyIcon: ImageView
    private lateinit var emptyTitle: TextView
    private lateinit var emptyMessage: TextView
    private lateinit var emptyActionButton: com.google.android.material.button.MaterialButton
    private lateinit var adapter: PlaylistAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_playlist_list)

        initViews()
        setupToolbar()
        setupRecyclerView()
        setupSwipeRefresh()
        setupEmptyState()
        observeViewModel()

        // Initial load
        viewModel.loadPlaylists(this)
    }

    private fun initViews() {
        recycler = findViewById(R.id.playlistRecycler)
        progress = findViewById(R.id.playlistProgress)
        swipeRefresh = findViewById(R.id.swipeRefresh)
        
        // Get empty state views
        emptyStateView = findViewById(R.id.emptyState)
        emptyIcon = emptyStateView.findViewById(R.id.emptyIcon)
        emptyTitle = emptyStateView.findViewById(R.id.emptyTitle)
        emptyMessage = emptyStateView.findViewById(R.id.emptyMessage)
        emptyActionButton = emptyStateView.findViewById(R.id.emptyActionButton)
    }

    private fun setupToolbar() {
        val toolbar = findViewById<androidx.appcompat.widget.Toolbar>(R.id.toolbar)
        setSupportActionBar(toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        toolbar.setNavigationOnClickListener { onBackPressedDispatcher.onBackPressed() }
    }

    private fun setupRecyclerView() {
        adapter = PlaylistAdapter(this)
        recycler.layoutManager = LinearLayoutManager(this)
        recycler.adapter = adapter
        
        // Setup pagination scroll listener
        recycler.addOnScrollListener(object : RecyclerView.OnScrollListener() {
            override fun onScrolled(recyclerView: RecyclerView, dx: Int, dy: Int) {
                super.onScrolled(recyclerView, dx, dy)
                val layoutManager = recyclerView.layoutManager as LinearLayoutManager
                val visibleItemCount = layoutManager.childCount
                val totalItemCount = layoutManager.itemCount
                val firstVisibleItemPosition = layoutManager.findFirstVisibleItemPosition()

                if ((visibleItemCount + firstVisibleItemPosition) >= totalItemCount - 5
                    && firstVisibleItemPosition >= 0
                ) {
                    // Load more playlists if available
                    // viewModel.loadNextPage() // Uncomment when pagination is implemented
                }
            }
        })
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

    private fun observeViewModel() {
        // Observe loading state
        viewModel.isLoading.observe(this) { isLoading ->
            progress.visibility = if (isLoading && adapter.itemCount == 0) View.VISIBLE else View.GONE
            swipeRefresh.isRefreshing = false
        }

        // Observe playlist list
        viewModel.playlists.observe(this) { playlists ->
            adapter.submitList(playlists)
            updateEmptyState(playlists.isEmpty(), false)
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
                emptyIcon.setImageResource(android.R.drawable.ic_menu_gallery)
                emptyTitle.text = getString(R.string.no_playlists)
                emptyMessage.visibility = View.GONE
                emptyActionButton.visibility = View.GONE
            }
        } else {
            recycler.visibility = View.VISIBLE
            emptyStateView.visibility = View.GONE
        }
    }

    override fun onItemClick(item: Playlist) {
        val intent = Intent(this, PlaylistDetailActivity::class.java)
        intent.putExtra("playlist_id", item.id)
        startActivity(intent)
    }

    override fun onResume() {
        super.onResume()
        // Refresh data when returning to this screen
        if (adapter.itemCount == 0) {
            viewModel.loadPlaylists(this)
        }
    }
}
