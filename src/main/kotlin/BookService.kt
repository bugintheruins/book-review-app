package service

import model.Book


class BookService {
    private val books = ArrayList<Book>()
    private var lastId = 0
    private fun getId(): Int = lastId++

    fun addBook(book: Book) {
        book.id = getId()
        books.add(book)

    }
    fun getBooks(): List<Book> {
        return books
    }
}