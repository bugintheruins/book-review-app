package model

class Review (
    var id: Int = 0,
    var bookId: Int = 0,
    var reviewerId: Int = 0,
    var rating: Int = 0,
    var reviewBody: String = ""
)