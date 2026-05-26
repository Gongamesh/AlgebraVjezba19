package hr.algebra;

import hr.algebra.model.Author;
import hr.algebra.model.Book;
import hr.algebra.model.Publisher;
import hr.algebra.util.HibernateUtil;
import org.hibernate.HibernateException;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;

public class Main {
    public static void main(String[] args) {
        SessionFactory sessionFactory = HibernateUtil.getSessionFactory();

        try(Session session = sessionFactory.openSession()) {

            Long authorId = createAuthor(session, "Joza");
            Long publisherId = createPublisher(session, "Marko");
            Long bookId = createBook(session, "lovci", authorId, publisherId);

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
}
