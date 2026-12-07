package service
import model.Reviewer
import persistence.Serializer
class ReviewerService (serializerType: Serializer){
private var serializer: Serializer = serializerType
    private var reviewers = ArrayList<Reviewer>()
    private var lastId = 0
    private fun getId(): Int = lastId++

    fun load() {
        val array = serializer.read(Array<Reviewer>::class.java)
        reviewers = array.toCollection(ArrayList())
        lastId = (reviewers.maxOfOrNull { it.id } ?: -1) + 1
    }
    fun store() {
        serializer.write(reviewers)
    }

    fun addReviewer(reviewer: Reviewer) {
        reviewer.id = getId()
        reviewers.add(reviewer)
    }
    fun getReviewers(): List<Reviewer>{
        return reviewers
    }
    fun findReviewerById(id: Int): Reviewer? = reviewers.find { it.id == id }

}
