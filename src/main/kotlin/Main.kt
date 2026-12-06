import service.BookService
import model.Book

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
    return readlnOrNull()?.toIntOrNull() ?: -1

}

fun runMenu () {
    var input : Int
    do {
        input = mainMenu()
        when(input) {
            1 -> addBook()
            2 -> listBooks()
            3 -> println("Update book will be coded here")
            4 -> println("Delete book will be coded here")
            -1 -> println("Exiting App")
            else -> println("Invalid Option")
        }
    } while (input != -1)
}
fun main() {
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