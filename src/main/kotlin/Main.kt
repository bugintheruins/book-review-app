import io.github.oshai.kotlinlogging.KotlinLogging
import service.BookService
import model.Book
import persistence.XMLSerializer
import persistence.JSONSerializer
import utils.readNextBoolean
import utils.readNextInt
import utils.readNextLine
import java.io.File


//val bookService = BookService(XMLSerializer(File("books.xml")))
val bookService = BookService(JSONSerializer(File("books.json")))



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

            0 -> logger.info { "Exiting Book App" }



            else -> println("Invalid Option")
        }
    } while (input != 0)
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
        Book(0, title, author, rating, genre, true)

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

fun deleteBook() {
    val id = readNextInt("enter ID to delete: ")

    if (bookService.deleteBook(id)){
        println ("Your Book was Deleted")
    }
    else {
        println("no book found")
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
fun save(){
    try {
        bookService.store()
    } catch (e:Exception){
        System.err.println("Error writing to file $e")
    }
}
fun load(){
    try {
        bookService.load()
    } catch (e:Exception){
        System.err.println("Error reading from file $e")
    }
}