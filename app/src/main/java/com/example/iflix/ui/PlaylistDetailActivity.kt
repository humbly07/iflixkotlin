package com.example.iflix.ui

import android.os.Bundle
import android.widget.Button
import android.widget.ProgressBar
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.iflix.R
import com.example.iflix.repository.PlaylistRepository
import kotlinx.coroutines.launch

class PlaylistDetailActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_playlist_detail)

        val id = intent.getIntExtra("playlist_id", 0)
        val titleTv = findViewById<TextView>(R.id.playlistTitle)
        val descTv = findViewById<TextView>(R.id.playlistDescription)
        val progress = findViewById<ProgressBar>(R.id.playlistDetailProgress)

        val repo = PlaylistRepository()
        lifecycleScope.launch {
            progress.visibility = ProgressBar.VISIBLE
            val r = repo.get(this@PlaylistDetailActivity, id)
            progress.visibility = ProgressBar.GONE
            if (r.isSuccess) {
                val p = r.getOrNull()!!
                titleTv.text = p.title
                descTv.text = p.description
            }
        }

        findViewById<Button>(R.id.deletePlaylistButton).setOnClickListener {
            lifecycleScope.launch {
                val r = repo.delete(this@PlaylistDetailActivity, id)
                if (r.isSuccess) finish()
            }
        }
    }
}
