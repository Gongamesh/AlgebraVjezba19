package hr.algebra;

import hr.algebra.model.Author;
import hr.algebra.model.Book;
import hr.algebra.model.Publisher;
import hr.algebra.util.HibernateUtil;
import jakarta.persistence.Query;
import org.hibernate.HibernateException;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;

import java.util.List;

public class Main {
    public static void main(String[] args) {
        SessionFactory sessionFactory = HibernateUtil.getSessionFactory();

        try(Session session = sessionFactory.openSession()) {

            Long authorId = createAuthor(session, "Joza");
            Long publisherId = createPublisher(session, "Marko");
            Long bookId = createBook(session, "lovci", authorId, publisherId);
            Long bId2 = createBook(session, "Price", authorId, publisherId);
            selectAuthorsWithBooks(session);
            updateBookTitle(session, bookId, "Pecarosi");
            selectAuthorsWithBooks(session);
            deleteBook(session, bId2);
            selectAuthorsWithBooks(session);

        } catch (HibernateException e) {
            e.printStackTrace();
        }

        HibernateUtil.shutdown();
    }

    public static Long createAuthor(Session session, String name) {
        Transaction transaction = null;

        try {
            transaction = session.beginTransaction();

            Author author = new Author(name);
            session.persist(author);

            transaction.commit();
            System.out.println("Author added successfully");

            return author.getId();
        } catch (Exception e) {
            if(transaction != null) {
                transaction.rollback();
            }
            e.printStackTrace();
        }

        return null;
    }

    public static Long createPublisher(Session session, String name) {
        Transaction transaction = null;

        try {
            transaction = session.beginTransaction();

            Publisher publisher = new Publisher(name);
            session.persist(publisher);

            transaction.commit();
            System.out.println("Publisher added successfully!");

            return publisher.getId();
        } catch (Exception e) {
            if (transaction != null) {
                transaction.rollback();
            }
            e.printStackTrace();
        }

        return null;
    }

    public static Long createBook(Session session, String title, Long authorId, Long publisherId) {
        Transaction transaction = null;

        try {
            transaction = session.beginTransaction();

            Author author = session.get(Author.class, authorId);
            Publisher publisher = session.get(Publisher.class, publisherId);

            if(author == null || publisher == null) {
                throw new IllegalArgumentException("Publisher or Author doesn't exist!");
            }

            Book book = new Book();
            book.setTitle(title);
            book.setAuthor(author);
            book.setPublisher(publisher);
            session.persist(book);

            author.getBookSet().add(book);
            publisher.getBooks().add(book);

            author.getPublisherSet().add(publisher);
            publisher.getAuthors().add(author);

            transaction.commit();
            System.out.println("Book added successfully!");

            return book.getId();
        } catch (Exception e) {
            if (transaction != null) {
                transaction.rollback();
            }
            e.printStackTrace();
        }

        return null;
    }

    public static void selectAuthorsWithBooks(Session session) {

        Query query = session.createQuery("SELECT DISTINCT a FROM Author a");

        List<Author> authors = query.getResultList();

        for (Author author : authors) {
            System.out.println(author.getName());
            for (Book book : author.getBookSet()) {
                System.out.println(book.getTitle());
            }
        }
    }

    public static void updateBookTitle(Session session, Long bookId, String newTitle) {
        Transaction transaction = null;

        try {
            transaction = session.beginTransaction();

            Book book = session.get(Book.class, bookId);

            if(book == null) {
                throw new IllegalArgumentException("Book doesn't exist!");
            }

            book.setTitle(newTitle);
            session.merge(book);

            transaction.commit();
            System.out.println("Book title updated successfully!");
        } catch (IllegalArgumentException e) {
            if (transaction != null) {
                transaction.rollback();
            }
            e.printStackTrace();
        }
    }

    public static void deleteBook(Session session, Long bookId) {
        Transaction transaction = null;

        try {
            transaction = session.beginTransaction();

            Book book = session.get(Book.class, bookId);

            if(book == null) {
                throw new IllegalArgumentException("Book doesn't exist!");
            }

            Author author = book.getAuthor();
            Publisher publisher = book.getPublisher();

            if(author != null) {
                author.getBookSet().remove(book);
            }

            if(publisher != null) {
                publisher.getBooks().remove(book);
            }

            session.remove(book);

            transaction.commit();
        } catch (IllegalArgumentException e) {
            if(transaction != null) {
                transaction.rollback();
            }
            e.printStackTrace();
        }
    }
}
