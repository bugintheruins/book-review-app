package model

data class Book (
    var id: Int = 0,
    var title: String = "",
    var author: String = "",
    var rating: Int = 0,
    var genre: String = "",
    var isPrivate: Boolean = false,
)