package com.example.iflix.ui

import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.ProgressBar
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.iflix.R
import com.example.iflix.repository.ContentRepository
import kotlinx.coroutines.launch

class CreateContentActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_create_content)

        val titleEt = findViewById<EditText>(R.id.inputTitle)
        val descEt = findViewById<EditText>(R.id.inputDescription)
        val submit = findViewById<Button>(R.id.submitButton)
        val progress = findViewById<ProgressBar>(R.id.createProgress)

        val repo = ContentRepository()
        val contentId = intent.getIntExtra("content_id", 0)

        if (contentId != 0) {
            // load existing
            lifecycleScope.launch {
                progress.visibility = View.VISIBLE
                val r = repo.get(this@CreateContentActivity, contentId)
                progress.visibility = View.GONE
                if (r.isSuccess) {
                    val c = r.getOrNull()!!
                    titleEt.setText(c.title)
                    descEt.setText(c.description)
                }
            }
        }

        submit.setOnClickListener {
            val title = titleEt.text.toString().trim()
            val desc = descEt.text.toString().trim()
            if (title.isEmpty()) return@setOnClickListener
            lifecycleScope.launch {
                progress.visibility = View.VISIBLE
                val res = if (contentId == 0) repo.create(this@CreateContentActivity, title, desc) else repo.update(this@CreateContentActivity, contentId, title, desc)
                progress.visibility = View.GONE
                if (res.isSuccess) {
                    com.google.android.material.snackbar.Snackbar
                        .make(findViewById(android.R.id.content), "Saved", com.google.android.material.snackbar.Snackbar.LENGTH_SHORT)
                        .show()
                    finish()
                } else {
                    com.google.android.material.snackbar.Snackbar
                        .make(findViewById(android.R.id.content), res.exceptionOrNull()?.localizedMessage ?: "Save failed", com.google.android.material.snackbar.Snackbar.LENGTH_LONG)
                        .show()
                }
            }
        }
    }
}
