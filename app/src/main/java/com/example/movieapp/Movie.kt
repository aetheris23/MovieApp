package com.example.movieapp

data class MovieSearchResult(
    val Title: String,
    val Year: String,
    val imdbID: String,
    val Type: String,
    val Poster: String
)

data class Movie(
    val Title: String,
    val Year: String,
    val Released: String,
    val Genre: String,
    val Plot: String,
    val Poster: String,
    val imdbRating: String
)

data class OmdbResponse(
    val Search: List<MovieSearchResult>,
    val totalResults: String,
    val Response: String
)
