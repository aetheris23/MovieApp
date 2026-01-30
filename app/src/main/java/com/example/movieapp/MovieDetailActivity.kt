package com.example.movieapp

import android.os.Bundle
import android.view.MenuItem
import android.view.View
import android.widget.ImageView
import android.widget.ProgressBar
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.bumptech.glide.Glide
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class MovieDetailActivity : AppCompatActivity() {

    private lateinit var progressBar: ProgressBar
    private lateinit var contentScrollView: ScrollView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_movie_detail)

        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        progressBar = findViewById(R.id.detailProgressBar)
        contentScrollView = findViewById(R.id.contentScrollView)

        val movieTitle = intent.getStringExtra("movie_title")
        if (movieTitle == null) {
            Toast.makeText(this, "Movie title not found", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        fetchMovieDetails(movieTitle)
    }

    private fun fetchMovieDetails(title: String) {
        progressBar.visibility = View.VISIBLE
        contentScrollView.visibility = View.GONE

        val apiKey = "29d920d5"
        RetrofitInstance.api.getMovieDetails(apiKey, title).enqueue(object : Callback<Movie> {
            override fun onResponse(call: Call<Movie>, response: Response<Movie>) {
                progressBar.visibility = View.GONE
                if (response.isSuccessful) {
                    response.body()?.let {
                        contentScrollView.visibility = View.VISIBLE
                        displayMovieDetails(it)
                    } ?: showError()
                } else {
                    showError()
                }
            }

            override fun onFailure(call: Call<Movie>, t: Throwable) {
                progressBar.visibility = View.GONE
                showError()
            }
        })
    }

    private fun displayMovieDetails(movie: Movie) {
        findViewById<TextView>(R.id.movieTitle).text = movie.Title
        findViewById<TextView>(R.id.movieGenre).text = movie.Genre
        findViewById<TextView>(R.id.movieReleased).text = movie.Released
        findViewById<TextView>(R.id.moviePlot).text = movie.Plot

        val ratingTextView = findViewById<TextView>(R.id.movieRating)
        val imdbRating = movie.imdbRating
        if (imdbRating != null && imdbRating != "N/A") {
            ratingTextView.text = "Rating: $imdbRating/10"
        } else {
            ratingTextView.visibility = View.GONE
        }

        val posterImageView = findViewById<ImageView>(R.id.moviePoster)
        Glide.with(this)
            .load(movie.Poster)
            .into(posterImageView)
    }

    private fun showError() {
        Toast.makeText(this, "Failed to load movie details", Toast.LENGTH_LONG).show()
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            android.R.id.home -> {
                onBackPressed()
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }
}
