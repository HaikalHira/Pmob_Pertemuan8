package com.ekal.post_pertemuan8

data class Book(
    val id: String? = null,
    val title: String? = null,
    val releaseDate: String? = null,
    val description: String? = null,
    var isCompleted: Boolean = false
)