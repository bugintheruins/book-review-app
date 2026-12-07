package service

import model.Book
import persistence.Serializer

class BookService (serializerType: Serializer){
    private var serializer: Serializer = serializerType
    private var books = ArrayList<Book>()
    private var lastId = 0
    private fun getId(): Int = lastId++


    //fixed issue with ids overlapping when first loading
    fun load() {
        val array = serializer.read(Array<Book>::class.java)
        books = array.toCollection(ArrayList())
        lastId = (books.maxOfOrNull { it.id } ?: -1) + 1
    }
    fun store(){
        serializer.write(books)
    }

    fun addBook(book: Book) {
        book.id = getId()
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

    fun numberOfBooks(): Int {
        return books.size
    }

    fun numberOfPrivateBooks(): Int{
        var count = 0
        for (book in books) {
            if (book.isPrivate) {
                count++
            }
        }
        return count
    }

    fun numberOfPublicBooks(): Int{
        var count = 0
        for (book in books) {
            if (!book.isPrivate) {
                count++
            }
        }
        return count
    }

    fun privateBook(id: Int): Boolean {
        val book = findBookbyID(id)
        if (book != null) {
            book.isPrivate = true
            return true
        }
        return false
    }
    fun getPublicBooks(): List<Book> {
        val result = ArrayList<Book>()
        for (book in books) {
            if (!book.isPrivate){
                result.add(book)
            }
        }
        return result
    }
    fun getPrivateBooks(): List<Book> {
        val result = ArrayList<Book>()
        for (book in books) {
            if (book.isPrivate){
                result.add(book)
            }
        }
        return result
    }
    fun getBooksByGenre(genre: String): List<Book> {
        val result = ArrayList<Book>()
        for (book in books) {
            if (book.genre.equals(genre, ignoreCase = true)) {
                result.add(book)
            }
        }
        return result
    }
    fun getBooksByRating(rating: Int): List<Book> {
        val result = ArrayList<Book>()
        for (book in books) {
            if (book.rating.equals(rating)){
                result.add(book)
            }
        }
        return result
    }

}
