package com.example.iflix.ui

import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.ProgressBar
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.iflix.R
import com.example.iflix.repository.ContentRepository
import kotlinx.coroutines.launch

class ContentDetailActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_content_detail)

        val id = intent.getIntExtra("content_id", 0)
        val titleTv = findViewById<TextView>(R.id.contentTitle)
        val descTv = findViewById<TextView>(R.id.contentDescription)
        val progress = findViewById<ProgressBar>(R.id.detailProgress)

        val repo = ContentRepository()
        lifecycleScope.launch {
            progress.visibility = View.VISIBLE
            val res = repo.get(this@ContentDetailActivity, id)
            progress.visibility = View.GONE
            if (res.isSuccess) {
                val c = res.getOrNull()!!
                titleTv.text = c.title
                descTv.text = c.description
            }
        }

        findViewById<Button>(R.id.editButton).setOnClickListener {
            // open create/edit activity with id
            val i = android.content.Intent(this, CreateContentActivity::class.java)
            i.putExtra("content_id", id)
            startActivity(i)
            finish()
        }

        findViewById<Button>(R.id.deleteButton).setOnClickListener {
            AlertDialog.Builder(this)
                .setTitle("Delete")
                .setMessage("Delete this content?")
                .setPositiveButton("Delete") { _, _ ->
                    lifecycleScope.launch {
                        val r = repo.delete(this@ContentDetailActivity, id)
                        if (r.isSuccess) {
                            com.google.android.material.snackbar.Snackbar
                                .make(findViewById(android.R.id.content), "Deleted", com.google.android.material.snackbar.Snackbar.LENGTH_SHORT)
                                .show()
                            finish()
                        } else {
                            com.google.android.material.snackbar.Snackbar
                                .make(findViewById(android.R.id.content), r.exceptionOrNull()?.localizedMessage ?: "Delete failed", com.google.android.material.snackbar.Snackbar.LENGTH_LONG)
                                .show()
                        }
                    }
                }
                .setNegativeButton("Cancel", null)
                .show()
        }
    }
}
