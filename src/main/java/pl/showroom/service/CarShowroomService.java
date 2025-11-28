package pl.showroom.service;

import org.hibernate.Transaction;
import jakarta.transaction.Transactional;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import pl.showroom.exceptions.ShowroomCapacityExceededException;
import pl.showroom.model.CarShowroom;
import pl.showroom.model.Vehicle;

import java.util.ArrayList;
import java.util.List;
public class CarShowroomService {
    private final SessionFactory sessionFactory;

    public CarShowroomService(SessionFactory sessionFactory) {
        this.sessionFactory = sessionFactory;
    }

    public void save(CarShowroom showroom) {
        try (Session session = sessionFactory.openSession()) {
            Transaction tx = session.beginTransaction();
            session.saveOrUpdate(showroom);
            tx.commit();
        }
    }

    public void update(CarShowroom showroom) {
        try (Session session = sessionFactory.openSession()) {
            Transaction tx = session.beginTransaction();
            session.update(showroom);
            tx.commit();
        }
    }

    public List<CarShowroom> getAll() {
        Session session = sessionFactory.openSession();
        Transaction tx = null;
        List<CarShowroom> list = new ArrayList<>();
        try {
            tx = session.beginTransaction();
            list = session.createQuery("from CarShowroom", CarShowroom.class).list();
            tx.commit();
        } catch (Exception e) {
            if (tx != null) tx.rollback();
        } finally {
            session.close();
        }
        return list;
    }

    public CarShowroom findByName(String name) {
        try (Session session = sessionFactory.openSession()) {
            return session.createQuery("from CarShowroom where name = :name", CarShowroom.class)
                    .setParameter("name", name)
                    .uniqueResult();
        }
    }
    public void delete(CarShowroom showroom) {
        try (Session session = sessionFactory.openSession()) {
            Transaction tx = session.beginTransaction();
            session.delete(showroom);
            tx.commit();
        }
    }

}

