package service

import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Assertions.*
import model.Book
import persistence.XMLSerializer
import java.io.File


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
        book3 = Book(0,"Test3", "Author3",5, "sc-ifi", false)
        book4 = Book(0,"Test4", "Author4",4, "horror", true)
        book5 = Book(0,"Test5", "Author5",5, "romance", false)
        emptyBookService = BookService(XMLSerializer(File("books.xml")))
        populatedBookService = BookService(XMLSerializer(File("books.xml")))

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
        fun `getBooks returns all books when service is populated`() {
            val books = populatedBookService.getBooks()
            assertEquals(4, books.size)
        }

        @Test
        fun`getPublicBooks returns only nonprivate books`(){
            populatedBookService.privateBook(book1.id)
            populatedBookService.privateBook(book2.id)

            val publicList = populatedBookService.getPublicBooks()
            assertEquals(1, publicList.size)
            assertTrue(publicList.all { !it.isPrivate})
        }
        @Test
        fun `getPublicBooks returns empty list when no books are stored`() {
            val publicList = emptyBookService.getPublicBooks()
            assertTrue(publicList.isEmpty())
        }
        @Test
        fun `getPublicBooks returns empty list when all books are private`() {
            populatedBookService.privateBook(book1.id)
            populatedBookService.privateBook(book2.id)
            populatedBookService.privateBook(book3.id)
            populatedBookService.privateBook(book4.id)

            val publicList = populatedBookService.getPublicBooks()

            assertTrue(publicList.isEmpty())
        }

        @Test
        fun`getPrivateBooks returns only private books`(){

            val privateList = populatedBookService.getPrivateBooks()
            assertEquals(2, privateList.size)
            assertTrue(privateList.all { it.isPrivate})
        }

        @Test
        fun `getPrivateBooks returns empty list when no books are stored`() {
            val privateList = emptyBookService.getPrivateBooks()
            assertTrue(privateList.isEmpty())}


@Test
fun `getBooksByGenre handles empty list`() {
    val result = emptyBookService.getBooksByGenre("Horror")
    assertTrue(result.isEmpty())
}
        @Test
        fun `getBooksByGenre returns all matching Books when all match`() {
            emptyBookService.addBook(Book(0, "A", "Author A", 1, "Horror", false))
            emptyBookService.addBook(Book(0, "B", "Author B", 2, "Horror", false))
            emptyBookService.addBook(Book(0, "C", "Author C", 3, "Horror", false))

            assertEquals(3, emptyBookService.numberOfBooks())
            val result = emptyBookService.getBooksByGenre("Horror")

            assertEquals(3, result.size)
            assertTrue(result.all { it.genre == "Horror" })
        }

        @Test
        fun `getBooksByGenre returns no books when the Genre is not in the list` () {
            val result = populatedBookService.getBooksByGenre("Invalid Genre")
            assertTrue(result.isEmpty())
        }

        @Test
        fun `getBooksByGenre returns matching genres regardless of case` () {
            val result = populatedBookService.getBooksByGenre("Fiction")
            assertEquals(1, result.size)
            assertTrue(result.all { it.genre == "fiction" })
        }

        @Test
        fun `getBooksByGenre excludes books whose categories do not match`() {
            assertEquals(4, populatedBookService.numberOfBooks())

            val result = populatedBookService.getBooksByGenre("Fiction")
            assertEquals(1, result.size)

            assertTrue(result.contains(book1))
            assertFalse(result.contains(book2))
            assertFalse(result.contains(book3))
            assertFalse(result.contains(book4))
        }
        @Test
        fun `getBooksByRating returns all matching Books when all match`() {
            emptyBookService.addBook(Book(0, "A", "Author A", 3, "Horror", false))
            emptyBookService.addBook(Book(0, "B", "Author B", 3, "Horror", false))
            emptyBookService.addBook(Book(0, "C", "Author C", 3, "Horror", false))

            assertEquals(3, emptyBookService.numberOfBooks())
            val result = emptyBookService.getBooksByRating(3)

            assertEquals(3, result.size)
            assertTrue(result.all { it.rating == 3 })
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
        fun `deleting an existing book reduces the number of books by one`(){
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
    @Nested
    inner class UpdateBooks {
        @Test
        fun `updating an existing book returns true`(){
            val updated = Book(1, "new title", "new author", 1, "comedy", false)
            assertTrue(populatedBookService.updateBook(1, updated))

        }
        @Test
        fun `updating a non-existent book returns false`(){
            val updated = Book(10, "New Title", "New Author", 2, "Baking", false)
            assertFalse(populatedBookService.updateBook(10, updated))
        }

        @Test
        fun `updating an empty service returns false`(){
            val updated = Book(1,"New Title", "New Author", 2, "Baking", false)
            assertFalse(emptyBookService.updateBook(1, updated))
        }

        @Test
        fun `updating a book changes its stored values`(){
            val updated = Book(1,"New Title", "New Author", 2, "Baking", false)
            populatedBookService.updateBook(1, updated)
            val retrieved = populatedBookService.findBookbyID(1)
            assertEquals("New Title",retrieved?.title)
            assertEquals("New Author", retrieved?.author)
            assertEquals(2, retrieved?.rating)
            assertEquals("Baking", retrieved?.genre)
            assertFalse(retrieved?.isPrivate?: true)


        }



        @Test
        fun `updating a book does not change the number of books`() {
            val sizeBefore = populatedBookService.getBooks().size
            val updated = Book(1, "New Title", "New Author", 2, "Baking", false)
            populatedBookService.updateBook(1, updated)
            assertEquals(sizeBefore, populatedBookService.getBooks().size)
        }
        @Test
        fun `updating an existing book preserves its id`(){
            val updated = Book(99, "new title", "new author", 2, "Baking", false)
            populatedBookService.updateBook(1, updated)
            assertEquals(1, populatedBookService.getBooks()[1].id)
        }
    }
    @Nested
    inner class CountBooks{
        @Test
        fun `count books on a populated list returns full list`(){
            populatedBookService.numberOfBooks()
            assertEquals(4, populatedBookService.numberOfBooks())
        }
        @Test
        fun `count books on an empty list returns zero`(){
            emptyBookService.numberOfBooks()
            assertEquals(0, emptyBookService.numberOfBooks())
        }

        @Test
        fun `count private books returns all private books only`(){
            populatedBookService.numberOfPrivateBooks()
            assertEquals(2, populatedBookService.numberOfPrivateBooks())
        }
        @Test
        fun `count public books returns all public books only`(){
            populatedBookService.numberOfPublicBooks()
            assertEquals(2, populatedBookService.numberOfPublicBooks())

        }
    }


}