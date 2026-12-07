package model

data class Book (
    var id: Int,
    var title: String,
    var author: String,
    var rating: Int,
    var genre: String,
    var isPrivate: Boolean,
)