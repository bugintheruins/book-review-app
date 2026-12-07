import io.github.oshai.kotlinlogging.KotlinLogging
import service.BookService
import model.Book
import model.Review
import model.Reviewer
import persistence.XMLSerializer
import persistence.JSONSerializer
import service.ReviewService
import service.ReviewerService
import utils.readNextBoolean
import utils.readNextInt
import utils.readNextLine
import java.io.File


//val bookService = BookService(XMLSerializer(File("books.xml")))
val bookService = BookService(JSONSerializer(File("books.json")))

val reviewerService = ReviewerService(JSONSerializer(File("reviewers.json")))

val reviewService = ReviewService(
    JSONSerializer(File("reviews.json")),
    bookService,
    reviewerService
)


fun mainMenu(): Int {

    print(""" 
         > ----------------------------------
         > |        BOOK REVIEW APP         |
         > ----------------------------------
         > | BOOK MENU                      |
         > |   1) Add a Book                |
         > |   2) List all books            |
         > |   3) Update a book             |
         > |   4) Delete a book             |
         > ----------------------------------
         > |  5) Save Book                  |
         > |  6) Load Books                 |
         > ----------------------------------
         > |  7) Add a Reviewer             |
         > |  8) Add a Review               |
         > |  9) List reviews               |
         > |  10) List reviewers            |
         > |  11) List reviews for a book   |
         > |  12) Delete a Review           |
         > ----------------------------------
         > |   0) Exit                      |
         > ----------------------------------
         > ==>> """.trimMargin(">"))
    return readNextInt("==>>")

}

fun runMenu () {
    var input : Int
    do {
        input = mainMenu()
        when(input) {
            1 -> addBook()
            2 -> listBooks()
            3 -> updateBook()
            4 -> deleteBook()

            5 -> save()
            6 -> load()

            7 -> addReviewer()
            8 -> addReview()
            9 -> listReviews()
            10 -> listReviewers()
            11 -> listReviewsForBook()
            12 -> deleteReview()

//autosave on exit
            0 ->{ save()
                logger.info { "Exiting Book App" }}



            else -> println("Invalid Option")
        }
    } while (input != 0)
}

private val logger = KotlinLogging.logger {}
//autoload on open
fun main() {
    logger.info { "Book App Started"}
    load()
    runMenu()
}

fun addBook(){
    print("Title: ")
    val title = readlnOrNull() ?: ""
    print("Author: ")
    val author = readlnOrNull() ?: ""
    print("Rating (1-5): ")
    val rating = readlnOrNull()?.toIntOrNull() ?: 1
    print("Genre: ")
    val genre = readlnOrNull() ?: ""
    val isPrivate = readNextBoolean("Keep Private?")
    bookService.addBook(
        Book(0, title, author, rating, genre, isPrivate)

    )
    println("book added")
}

fun listBooks() {
    val books = bookService.getBooks()
    if (books.isEmpty()) {
        println("No books found, want to add some?")
    } else {
        books.forEach { book ->
            println("${book.id}] ${book.title} by ${book.author}. Rating: ${book.rating} out of 5 | Genre: ${book.genre} | Is it Private? ${book.isPrivate}")
        }
    }
}
fun listReviews() {
    val reviews = reviewService.getReviews()
    if (reviews.isEmpty()) {
        println("No reviews found")
    } else {
        reviews.forEach { review ->
            val title = bookService.findBookbyID(review.bookId)?.title ?: "Unknown book"
            val username = reviewerService.findReviewerById(review.reviewerId)?.username ?: "Unknown reviewer"
            println("${review.id}] $title reviewed by $username | Rating: ${review.rating}/5")
        }
    }
}
fun listReviewers(){
    val reviewers = reviewerService.getReviewers()
    if (reviewers.isEmpty()) {
        println("No reviewers found")
    } else {
        reviewers.forEach { reviewer ->
            println("${reviewer.id}] username: ${reviewer.username}")
        }
    }
}

fun deleteBook() {
    val id = readNextInt("enter ID to delete: ")

    if (bookService.deleteBook(id)){
        reviewService.deleteReviewsForBook(id)
        println ("Your Book was Deleted")
    }
    else {
        println("no book found")
    }
}
fun deleteReview(){
    val id = readNextInt("enter ID to delete: ")
    if(reviewService.deleteReview(id)){
    reviewService.deleteReview(id)
    println ("Your Review was Deleted")
} else {
    println("no review found")
    }
}

fun updateBook(){
    val id = readNextInt("Enter ID to update: ")
    val title = readNextLine("Title: ")
    val author = readNextLine("Author: ")
    val rating = readNextInt("Rating: ")
    val genre = readNextLine("Genre: ")
    val isPrivate = readNextBoolean("Is Private?: ")

    val updated = Book(id, title, author, rating, genre, isPrivate)

if (bookService.updateBook(id, updated)){
    println ("Your book was Updated")
} else{
    println("Book not found")
}

}

fun addReviewer() {
    val name = readNextLine("Reviewer name: ")
    reviewerService.addReviewer(Reviewer(0, name))
    println("Reviewer added")
}

fun addReview() {
    val bookId = readNextInt("Book ID: ")
    val reviewerId = readNextInt("Reviewer ID: ")
    val rating = readNextInt("Rating (1-5): ")
    val comment = readNextLine("Comment: ")

    if (reviewService.addReview(Review(0, bookId, reviewerId, rating, comment))) {
        println("Review added")
    } else {
        println("Could not add review. Check the ids and that the rating is 1-5.")
    }
}

fun listReviewsForBook() {
    val bookId = readNextInt("Book ID: ")
    val reviews = reviewService.getReviewsForBook(bookId)
    if (reviews.isEmpty()) {
        println("No reviews for that book")
    } else {
        reviews.forEach { r ->
            val name = reviewerService.findReviewerById(r.reviewerId)?.username ?: "Unknown"
            println("${r.rating}/5 by $name: ${r.reviewBody}")
        }
    }
}


fun loadFile(file: File, loader: () -> Unit) {
    if (file.exists()) {
        try {
            loader()
        } catch (e: Exception) {
            System.err.println("Error reading ${file.name}: $e")
        }
    }
}

fun load() {
    loadFile(File("books.json")) { bookService.load() }
    loadFile(File("reviewers.json")) { reviewerService.load() }
    loadFile(File("reviews.json")) { reviewService.load() }
}

fun save() {
    try {
        bookService.store()
        reviewerService.store()
        reviewService.store()
    } catch (e: Exception) {
        System.err.println("Error writing to file $e")
    }
}