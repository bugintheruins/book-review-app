package service

import model.Review
import persistence.Serializer

class ReviewService(
    private val serializer: Serializer,
    private val bookService: BookService,
    private val reviewerService: ReviewerService
) {
    private var reviews = ArrayList<Review>()
    private var lastId = 0
    private fun getId(): Int = lastId++

    fun load() {
        val array = serializer.read(Array<Review>::class.java)
        reviews = array.toCollection(ArrayList())
        lastId = (reviews.maxOfOrNull { it.id } ?: -1) + 1
    }

    fun store() {
        serializer.write(reviews)
    }

    fun addReview(review: Review): Boolean {
        if (review.rating !in 1..5) return false
        if (bookService.findBookbyID(review.bookId) == null) return false
        if (reviewerService.findReviewerById(review.reviewerId) == null) return false
        review.id = getId()
        reviews.add(review)
        return true
    }

    fun getReviews(): List<Review> = reviews

    fun getReviewsForBook(bookId: Int): List<Review> =
        reviews.filter { it.bookId == bookId }



    fun deleteReview(id: Int): Boolean = reviews.removeIf { it.id == id }

    fun deleteReviewsForBook(bookId: Int) {
        reviews.removeIf { it.bookId == bookId }
    }


}