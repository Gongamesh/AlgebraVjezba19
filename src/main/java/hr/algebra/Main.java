package hr.algebra;

import hr.algebra.util.HibernateUtil;
import org.hibernate.HibernateException;
import org.hibernate.Session;
import org.hibernate.SessionFactory;

public class Main {
    public static void main(String[] args) {
        SessionFactory sessionFactory = HibernateUtil.getSessionFactory();

        try(Session session = sessionFactory.openSession()) {

        } catch (HibernateException e) {
            e.printStackTrace();
        }

        HibernateUtil.shutdown();
    }
}
