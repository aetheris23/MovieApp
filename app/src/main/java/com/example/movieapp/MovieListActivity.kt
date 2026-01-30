package com.example.movieapp

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.text.Editable
import android.text.TextWatcher
import android.view.Menu
import android.view.MenuItem
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class MovieListActivity : AppCompatActivity() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var movieAdapter: MovieAdapter
    private lateinit var progressBar: ProgressBar
    private lateinit var errorLayout: LinearLayout
    private lateinit var retryButton: Button
    private lateinit var searchEditText: EditText
    private val searchHandler = Handler(Looper.getMainLooper())
    private var searchRunnable: Runnable? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_movie_list)

        recyclerView = findViewById(R.id.recyclerView)
        progressBar = findViewById(R.id.progressBar)
        errorLayout = findViewById(R.id.errorLayout)
        retryButton = findViewById(R.id.retryButton)
        searchEditText = findViewById(R.id.searchEditText)
        recyclerView.layoutManager = LinearLayoutManager(this)

        movieAdapter = MovieAdapter(emptyList()) { movie ->
            val intent = Intent(this, MovieDetailActivity::class.java)
            intent.putExtra("movie_title", movie.Title)
            startActivity(intent)
        }
        recyclerView.adapter = movieAdapter

        searchEditText.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}

            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                searchRunnable?.let { searchHandler.removeCallbacks(it) }
                searchRunnable = Runnable {
                    val query = s.toString()
                    if (query.length > 2) {
                        searchMovies(query)
                    } else if (query.isEmpty()) {
                        searchMovies("inception")
                    }
                }
                searchHandler.postDelayed(searchRunnable!!, 500) // 500ms delay
            }

            override fun afterTextChanged(s: Editable?) {}
        })

        retryButton.setOnClickListener { searchMovies(searchEditText.text.toString()) }

        searchMovies("inception") // Initial search
    }

    private fun searchMovies(query: String) {
        progressBar.visibility = View.VISIBLE
        errorLayout.visibility = View.GONE
        val apiKey = "29d920d5"
        RetrofitInstance.api.searchMovies(apiKey, query).enqueue(object : Callback<OmdbResponse> {
            override fun onResponse(call: Call<OmdbResponse>, response: Response<OmdbResponse>) {
                progressBar.visibility = View.GONE
                if (response.isSuccessful) {
                    response.body()?.let {
                        if (it.Response == "True") {
                            movieAdapter.updateMovies(it.Search)
                        } else {
                            Toast.makeText(this@MovieListActivity, "Movie not found", Toast.LENGTH_SHORT).show()
                        }
                    }
                } else {
                    showErrorView()
                }
            }

            override fun onFailure(call: Call<OmdbResponse>, t: Throwable) {
                progressBar.visibility = View.GONE
                showErrorView()
            }
        })
    }

    private fun showErrorView() {
        errorLayout.visibility = View.VISIBLE
    }

    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        menuInflater.inflate(R.menu.menu_movie_list, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.action_logout -> {
                val intent = Intent(this, MainActivity::class.java)
                intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                startActivity(intent)
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        searchRunnable?.let { searchHandler.removeCallbacks(it) }
    }
}
