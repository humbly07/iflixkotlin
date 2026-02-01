package com.example.iflix.ui

import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.ProgressBar
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.iflix.R
import com.example.iflix.repository.PlaylistRepository
import kotlinx.coroutines.launch

class CreatePlaylistActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_create_playlist)

        val titleEt = findViewById<EditText>(R.id.playlistTitleInput)
        val descEt = findViewById<EditText>(R.id.playlistDescriptionInput)
        val submit = findViewById<Button>(R.id.playlistSubmitButton)
        val progress = findViewById<ProgressBar>(R.id.playlistCreateProgress)

        val repo = PlaylistRepository()
        val id = intent.getIntExtra("playlist_id", 0)

        if (id != 0) {
            lifecycleScope.launch {
                progress.visibility = View.VISIBLE
                val r = repo.get(this@CreatePlaylistActivity, id)
                progress.visibility = View.GONE
                if (r.isSuccess) {
                    val p = r.getOrNull()!!
                    titleEt.setText(p.title)
                    descEt.setText(p.description)
                }
            }
        }

        submit.setOnClickListener {
            val title = titleEt.text.toString().trim()
            val desc = descEt.text.toString().trim()
            if (title.isEmpty()) return@setOnClickListener
            lifecycleScope.launch {
                progress.visibility = View.VISIBLE
                val r = if (id == 0) repo.create(this@CreatePlaylistActivity, title, desc, 0) else repo.update(this@CreatePlaylistActivity, id, title, desc, 0)
                progress.visibility = View.GONE
                if (r.isSuccess) finish()
            }
        }
    }
}
