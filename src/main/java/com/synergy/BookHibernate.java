package com.synergy;

import com.synergy.entity.Author;
import com.synergy.entity.Book;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.JoinType;
import jakarta.persistence.criteria.Root;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import org.hibernate.cfg.Configuration;

import java.util.List;

public class BookHibernate {
    private static SessionFactory sessionFactory;

    public static void main(String[] args) {
        try {
            sessionFactory = new Configuration()
                    .configure("hibernate-ms.cfg.xml")
                    .addAnnotatedClass(Book.class)
                    .addAnnotatedClass(Author.class)
                    .buildSessionFactory();

            // Create authors and books
            Author author1 = createAuthor("Herman Melville");
            Author author2 = createAuthor("George Orwell");
            Book book1 = createBook("Moby Dick",author1, 1851);
            Book book2 = createBook("1984", author2, 1949);
            System.out.println("Books added: " + book1 + ", " + book2);

            // Read books
            List<Book> books = getAllBooks();
            System.out.println("Book's list: :");
            books.forEach(System.out::println);

            // Read authors
            List<Author> authors = getAllAuthors();
            System.out.println("List of authors and their books :");
            authors.forEach(a -> {
                System.out.println(a);
                a.getBooks().forEach(b -> System.out.println("Book: " + b));
            });

            // Update author
            updateAuthorName(author1.getId(), "Herman Alan Melville");
            System.out.println("Author updated: " + getAuthorById(author1.getId()));


            // Update book
            if (book1.getId() != null) {
                updateBookYear(book1.getId(), 1852);
                System.out.println("Book updated (ID: " + book1.getId() + ")");
            }

            // Delete book
            if (book2.getId() != null) {
                deleteBook(book2.getId());
                System.out.println("Book deleted (ID: " + book2.getId() + ")");
            }

            // Checking remaining books
            System.out.println("Refreshed book's list:");
            getAllBooks().forEach(System.out::println);

        } catch (Exception e) {
            System.err.println("Connection error: " + e.getMessage());
        } finally {
            if (sessionFactory != null) {
                sessionFactory.close();
            }
        }
    }

    /**
     * Create author
     * @param fullName full name of author
     * @return entity of created author
     **/
    private static Author createAuthor(String fullName) {
        try (Session session = sessionFactory.openSession()) {
            Transaction transaction = session.beginTransaction();
            Author author = new Author(fullName);
            session.persist(author);
            transaction.commit();
            return author;
        }
    }

    /**
     * Get all authors
     **/
    private static List<Author> getAllAuthors() {
        try (Session session = sessionFactory.openSession()) {
            CriteriaBuilder cb = session.getCriteriaBuilder();
            CriteriaQuery<Author> query = cb.createQuery(Author.class);
            Root<Author> root = query.from(Author.class);
            root.fetch("books", JoinType.LEFT);
            query.select(root).distinct(true);
            return session.createQuery(query).getResultList();
        }
    }

    /**
     * Get author by id
     * @param id author's id
     **/
    private static Author getAuthorById(Long id) {
        try (Session session = sessionFactory.openSession()) {
            CriteriaBuilder cb = session.getCriteriaBuilder();
            CriteriaQuery<Author> query = cb.createQuery(Author.class);
            Root<Author> root = query.from(Author.class);
            root.fetch("books", JoinType.LEFT);
            query.select(root).where(cb.equal(root.get("id"), id));
            return session.createQuery(query).getSingleResult();
        }
    }

    /**
     * Update author name
     * @param id author's id
     * @param newName full name of author
     **/
    private static void updateAuthorName(Long id, String newName) {
        try (Session session = sessionFactory.openSession()) {
            Transaction transaction = session.beginTransaction();
            Author author = session.find(Author.class, id);
            if (author != null) {
                author.setFullName(newName);
            }
            transaction.commit();
        }
    }

    /**
     * Create a book
     * @param title book's title
     * @param author book's author
     * @param year year of creation
     * @return entity of a created book
     **/
    public static Book createBook(String title, Author author, Integer year) {
        try (Session session = sessionFactory.openSession()) {
            Transaction transaction = session.beginTransaction();
            Author managedAuthor = session.find(Author.class, author.getId());
            Book book = new Book(title, managedAuthor, year);
            session.persist(book);
            transaction.commit();
            return book;
        }
    }

    /**
     * Get all books
     **/
    public static List<Book> getAllBooks() {
        try (Session session = sessionFactory.openSession()) {
            CriteriaBuilder cb = session.getCriteriaBuilder();
            CriteriaQuery<Book> query = cb.createQuery(Book.class);
            Root<Book> root = query.from(Book.class);
            root.fetch("author", JoinType.LEFT);
            query.select(root);
            return session.createQuery(query).getResultList();
        }
    }

    /**
     * Update book's year of creation
     * @param id book's id
     * @param newYear new value of a year
     **/
    public static void updateBookYear(Long id, Integer newYear) {
        try (Session session = sessionFactory.openSession()) {
            Transaction transaction = session.beginTransaction();
            Book book = session.find(Book.class, id);
            if (book != null) {
                book.setYear(newYear);
            }
            transaction.commit();
        }
    }

    /**
     * Delete book by id
     * @param id book's id
     **/
    public static void deleteBook(Long id) {
        try (Session session = sessionFactory.openSession()) {
            Transaction transaction = session.beginTransaction();
            Book book = session.find(Book.class, id);
            if (book != null) {
                session.remove(book);
            }
            transaction.commit();
        }
    }
}
