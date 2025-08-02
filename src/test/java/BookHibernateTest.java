import com.synergy.entity.Author;
import com.synergy.entity.Book;
import jakarta.persistence.criteria.CriteriaQuery;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import org.hibernate.cfg.Configuration;
import org.junit.jupiter.api.*;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class BookHibernateTest {
    private static SessionFactory sessionFactory;
    private Session session;

    @BeforeAll
    public static void setUp(){
        Configuration configuration = new Configuration();
        configuration.configure("hibernate-test.cfg.xml")
                .addAnnotatedClass(Author.class)
                .addAnnotatedClass(Book.class);
        sessionFactory = configuration.buildSessionFactory();
    }

    @BeforeEach
    public void openSession() {
        session = sessionFactory.openSession();
        session.beginTransaction();
        session.createMutationQuery("DELETE FROM Book").executeUpdate();
        session.createMutationQuery("DELETE FROM Author").executeUpdate();
        session.getTransaction().commit();
    }

    @AfterEach
    public void closeSession() {
        if (session != null) {
            session.close();
        }
    }

    @AfterAll
    public static void tearDown() {
        if (sessionFactory != null) {
            sessionFactory.close();
        }
    }

    @Test
    @Order(1)
    @DisplayName("Test creation of author")
    public void testCreateAuthor() {
        Transaction tx = session.beginTransaction();
        Author author = new Author("Herman Melville");
        session.persist(author);
        tx.commit();

        assertNotNull(author.getId());
    }

    @Test
    @Order(2)
    @DisplayName("Test getting author by id")
    public void testGetAuthorById() {
        Transaction tx = session.beginTransaction();
        Author author = new Author("Herman Melville");
        session.persist(author);
        tx.commit();

        Author foundAuthor = session.find(Author.class, author.getId());

        assertAll(
                () -> assertNotNull(foundAuthor),
                () -> assertEquals("Herman Melville", foundAuthor.getFullName())
        );
    }

    @Test
    @Order(3)
    @DisplayName("Test creation book with author")
    public void testCreateBookWithAuthor() {
        Transaction tx = session.beginTransaction();
        Author author = new Author("Herman Melville");
        session.persist(author);

        Book book = new Book("Whale", author, 1869);
        session.persist(book);
        tx.commit();

        assertAll(
                () -> assertNotNull(book.getId()),
                () -> assertEquals("Herman Melville", book.getAuthor().getFullName())
        );
    }

    @Test
    @Order(4)
    @DisplayName("Test of getting all books")
    public void testGetAllBooks() {
        Transaction tx = session.beginTransaction();
        Author author1 = new Author("Herman Melville");
        Author author2 = new Author("George Orwell");
        session.persist(author1);
        session.persist(author2);

        Book book1 = new Book("Moby Dick", author1,1851);
        Book book2 = new Book("1984", author2, 1949);
        session.persist(book1);
        session.persist(book2);
        tx.commit();

        CriteriaQuery<Book> query = session.getCriteriaBuilder()
                .createQuery(Book.class);
        query.from(Book.class);
        List<Book> books = session.createQuery(query).getResultList();

        assertAll(
                () -> assertEquals(2, books.size(), "Should be 2 books"),
                () -> assertTrue(books.stream().anyMatch(b -> b.getTitle().equals("Moby Dick")),
                        "Should be 'Moby Dick'"),
                () -> assertTrue(books.stream().anyMatch(b -> b.getTitle().equals("1984")),
                        "Should be '1984'")
        );
    }

    @Test
    @Order(5)
    @DisplayName("Test deletion of book")
    public void testDeleteBook() {
        Transaction tx = session.beginTransaction();
        Author author = new Author("George Orwell");
        session.persist(author);

        Book book = new Book("1984", author,1);
        session.persist(book);
        tx.commit();

        tx = session.beginTransaction();
        session.remove(book);
        tx.commit();

        Book deletedBook = session.find(Book.class, book.getId());
        assertNull(deletedBook, "Book should be null");
    }
}
