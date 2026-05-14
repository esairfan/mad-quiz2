package com.example.database

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.database.databinding.ActivityMainBinding
import kotlinx.coroutines.launch
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var newsAdapter: NewsAdapter
    private lateinit var apiService: NewsApiService
    private val countries = mapOf(
        "Argentina" to "ar",
        "Australia" to "au",
        "Bangladesh" to "bd",
        "Brazil" to "br",
        "Canada" to "ca",
        "China" to "cn",
        "Colombia" to "co",
        "Egypt" to "eg",
        "France" to "fr",
        "Germany" to "de",
        "Greece" to "gr",
        "Hong Kong" to "hk",
        "India" to "in",
        "Indonesia" to "id",
        "Ireland" to "ie",
        "Israel" to "il",
        "Italy" to "it",
        "Japan" to "jp",
        "Malaysia" to "my",
        "Mexico" to "mx",
        "Netherlands" to "nl",
        "Norway" to "no",
        "Pakistan" to "pk",
        "Peru" to "pe",
        "Philippines" to "ph",
        "Portugal" to "pt",
        "Romania" to "ro",
        "Russia" to "ru",
        "Singapore" to "sg",
        "Spain" to "es",
        "Sweden" to "se",
        "Switzerland" to "ch",
        "Taiwan" to "tw",
        "Turkey" to "tr",
        "Ukraine" to "ua",
        "United Kingdom" to "gb",
        "United States" to "us"
    )
    private val categories = listOf("general", "world", "nation", "business", "technology", "entertainment", "sports", "science", "health")

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Set the toolbar
        setSupportActionBar(binding.toolbar)

        setupRetrofit()
        setupRecyclerView()
        setupSpinner()

        binding.btnRefresh.setOnClickListener {
            refreshNews()
        }

        binding.swipeRefresh.setOnRefreshListener {
            refreshNews()
        }
        
        // Initial fetch
        refreshNews()
    }

    private fun setupRetrofit() {
        val retrofit = Retrofit.Builder()
            .baseUrl("https://gnews.io/api/v4/")
            .addConverterFactory(GsonConverterFactory.create())
            .build()
        apiService = retrofit.create(NewsApiService::class.java)
    }

    private fun setupRecyclerView() {
        newsAdapter = NewsAdapter { article ->
            val intent = Intent(this, DetailActivity::class.java).apply {
                putExtra("title", article.title)
                putExtra("description", article.description)
                putExtra("content", article.content)
                putExtra("image", article.image)
                putExtra("source", article.source.name)
                putExtra("date", article.publishedAt)
                putExtra("url", article.url)
            }
            startActivity(intent)
        }
        binding.rvNews.apply {
            layoutManager = LinearLayoutManager(this@MainActivity)
            adapter = newsAdapter
        }
    }

    private fun setupSpinner() {
        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, countries.keys.toList())
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        binding.spinnerCountry.adapter = adapter

        binding.spinnerCountry.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                // Fetch news when country changes
                refreshNews()
            }
            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }
    }

    private fun refreshNews() {
        val countryCode = countries[binding.spinnerCountry.selectedItem?.toString()] ?: "us"
        // Randomly pick a category to ensure content variety on every refresh
        val randomCategory = categories.random()
        fetchNews(countryCode, randomCategory)
    }

    private fun fetchNews(countryCode: String, category: String) {
        if (!binding.swipeRefresh.isRefreshing) {
            binding.progressBar.visibility = View.VISIBLE
        }
        
        lifecycleScope.launch {
            try {
                val response = apiService.getTopHeadlines(country = countryCode, category = category)
                if (response.isSuccessful && response.body() != null) {
                    val articles = response.body()!!.articles
                    newsAdapter.setArticles(articles)
                    if (articles.isEmpty()) {
                        Toast.makeText(this@MainActivity, "No news found for this selection", Toast.LENGTH_SHORT).show()
                    }
                } else {
                    Toast.makeText(this@MainActivity, getString(R.string.failed_to_load_news), Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                Toast.makeText(this@MainActivity, getString(R.string.loading_error, e.message), Toast.LENGTH_SHORT).show()
            } finally {
                binding.progressBar.visibility = View.GONE
                binding.swipeRefresh.isRefreshing = false
            }
        }
    }
}
