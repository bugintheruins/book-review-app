package service

import model.Book

class BookService {
    private val books = ArrayList<Book>()
    private var lastId = 0
    private fun getId(): Int = lastId++

    fun addBook(book: Book) {
        book.id = getId()
        book.isPrivate = false
        books.add(book)

    }
    fun getBooks(): List<Book> {
        return books
    }
    fun deleteBook(id: Int): Boolean {
        return books.removeIf { it.id == id }
    }

    fun updateBook(id: Int, updated: Book): Boolean {
        val index = books.indexOfFirst {it.id == id}
        if (index != -1) {
            updated.id = id
            books[index] = updated
                return true
            }
        return false
    }
    fun findBookbyID(id: Int): Book? {
        return books.find { it.id == id }
    }
}
