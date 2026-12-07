package service

import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Assertions.*
import model.Book

private lateinit var emptyBookService: BookService
private lateinit var populatedBookService: BookService
private lateinit var book1: Book
private lateinit var book2: Book
private lateinit var book3: Book
private lateinit var book4: Book
private lateinit var book5: Book



class BookServiceTest {
    @BeforeEach
    fun setUp() {
        book1 = Book(0,"Test1", "Author1",1, "fiction", true)
        book2 = Book(0,"Test2", "Author2",2, "nonfiction", false)
        book3 = Book(0,"Test3", "Author3",5, "scifi", false)
        book4 = Book(0,"Test4", "Author4",4, "horror", true)
        book5 = Book(0,"Test5", "Author5",5, "romance", false)
        emptyBookService = BookService()
        populatedBookService = BookService()

        populatedBookService.addBook(book1)
        populatedBookService.addBook(book2)
        populatedBookService.addBook(book3)
        populatedBookService.addBook(book4)

    }
    @AfterEach
    fun tearDown() {
        println("test completed")
    }
@Nested
inner class AddBooks {

    @Test
    fun `add book to an empty service increases size correctly`() {
        assertEquals(0, emptyBookService.getBooks().size)
        emptyBookService.addBook(book1)
        assertEquals(1, emptyBookService.getBooks().size)
    }

    @Test
    fun `add book to a populated service increases size correctly`() {

        assertEquals(4, populatedBookService.getBooks().size)
        populatedBookService.addBook(book4)
        assertEquals(5, populatedBookService.getBooks().size)
    }

    @Test
    fun `add book stores correct values`() {
        emptyBookService.addBook(book1)
        val retrievedBook = populatedBookService.getBooks().first()
        assertEquals(book1.title, retrievedBook.title)
        assertEquals(book1.author, retrievedBook.author)
        assertEquals(book1.rating, retrievedBook.rating)
        assertEquals(book1.genre, retrievedBook.genre)
    }


    @Test
    fun `add book sets isPrivate to false`() {
        emptyBookService.addBook(book1)
        emptyBookService.addBook(book2)

        val retrievedBook1 = emptyBookService.getBooks()[0]
        val retrievedBook2 = emptyBookService.getBooks()[1]
        assertEquals(false, retrievedBook1.isPrivate)
        assertEquals(false, retrievedBook2.isPrivate)

    }

    @Test
    fun `ensure ids remain unique after multiple inserts`() {
        assertEquals(0, populatedBookService.getBooks()[0].id)
        assertEquals(1, populatedBookService.getBooks()[1].id)
        assertEquals(2, populatedBookService.getBooks()[2].id)
        assertEquals(3, populatedBookService.getBooks()[3].id)

    }
}
    @Nested
    inner class GetBooks {
        @Test
        fun `getBooks returns empty list when there are no books`() {
            assertTrue(emptyBookService.getBooks().isEmpty())
        }

        @Test
        fun `getBooks returns all books when sesrvice is populated`() {
            val books = populatedBookService.getBooks()
            assertEquals(4, books.size)
        }
    }
    @Nested
    inner class DeleteBooks {
        @Test
        fun `deleting an existing book returns true`(){
            assertTrue(populatedBookService.deleteBook(1))
        }

        @Test
        fun `deleting a non-existent book returns false`(){
            assertFalse(populatedBookService.deleteBook(5))
        }

        @Test
        fun `deleting an existing book reduces the bumber of books by one`(){
            val sizeBefore = populatedBookService.getBooks().size
            populatedBookService.deleteBook(2)
            assertEquals(sizeBefore - 1, populatedBookService.getBooks().size)
        }
        @Test
        fun `deleting a book removes the correct book`(){
            populatedBookService.deleteBook(1)
            assertFalse(populatedBookService.getBooks().any { it.id == 1 })
        }
        @Test
        fun `deleting one book does not delete other books`() {
            populatedBookService.deleteBook(3)
            assertTrue(populatedBookService.getBooks().any { it.id == 0 })
            assertTrue(populatedBookService.getBooks().any { it.id == 1 })
            assertTrue(populatedBookService.getBooks().any { it.id == 2 })

        }
    }
}