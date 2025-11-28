package pl.showroom.utils;

import pl.showroom.model.*;
import org.hibernate.SessionFactory;
import org.hibernate.cfg.Configuration;

public class HibernateUtil {
    private static final SessionFactory sessionFactory = buildSessionFactory();

    private static SessionFactory buildSessionFactory() {
        try {
            Configuration configuration = new Configuration();
            configuration.configure(); // domyślnie szuka "hibernate.cfg.xml" w classpath
            System.out.println("Hibernate config załadowany");

            // Dodanie encji
            configuration.addAnnotatedClass(CarShowroom.class);
            configuration.addAnnotatedClass(Vehicle.class);
            configuration.addAnnotatedClass(ShowroomVehicle.class);
            configuration.addAnnotatedClass(Rating.class);

            return configuration.buildSessionFactory();
        } catch (Throwable ex) {
            System.err.println("SessionFactory creation failed: " + ex);
            throw new ExceptionInInitializerError(ex);
        }
    }

    public static SessionFactory getSessionFactory() {
        return sessionFactory;
    }

    public static void shutdown() {
        getSessionFactory().close();
    }
}
