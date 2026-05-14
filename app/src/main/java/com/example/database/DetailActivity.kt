package com.example.database

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.bumptech.glide.Glide
import com.example.database.databinding.ActivityDetailBinding

class DetailActivity : AppCompatActivity() {
    private lateinit var binding: ActivityDetailBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val title = intent.getStringExtra("title")
        val description = intent.getStringExtra("description")
        val content = intent.getStringExtra("content")
        val image = intent.getStringExtra("image")
        val source = intent.getStringExtra("source")
        val date = intent.getStringExtra("date")
        val url = intent.getStringExtra("url")

        binding.tvDetailTitle.text = title
        binding.tvDetailDescription.text = description
        binding.tvDetailContent.text = content
        binding.tvDetailSourceDate.text = "$source | $date"

        Glide.with(this)
            .load(image)
            .placeholder(android.R.drawable.ic_menu_report_image)
            .into(binding.ivDetailImage)

        binding.btnReadFull.setOnClickListener {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
            startActivity(intent)
        }
    }
}
