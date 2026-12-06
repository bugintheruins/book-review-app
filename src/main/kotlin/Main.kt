import io.github.oshai.kotlinlogging.KotlinLogging
import service.BookService
import model.Book
import utils.readNextInt


val bookService = BookService()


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
            -1 -> logger.info { "Exiting Book App" }

            else -> println("Invalid Option")
        }
    } while (input != -1)
}

private val logger = KotlinLogging.logger {}

fun main() {
    logger.info { "Book App Started"}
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
    bookService.addBook(
        Book(0, title, author, rating, genre)

    )
    println("book added")
}

fun listBooks() {
    println(bookService.getBooks())
}

fun deleteBook() {
    print ("enter ID to delete: ")
    val id = readln().toInt()

    if (bookService.deleteBook(id)){
        println ("Your Book was Deleted")
    }
    else {
        println("no book found")
    }
}

fun updateBook(){
    print("Enter ID to update: ")
    val id = readln().toInt()

    print("Title: ")
    val title = readlnOrNull() ?: ""

    print("Author: ")
    val author = readlnOrNull() ?: ""

    print("Rating: ")
    val rating = readlnOrNull()?.toIntOrNull() ?: 1

    print("Genre: ")
    val genre = readlnOrNull() ?: ""

    val updated = Book(id, title, author, rating, genre)
}