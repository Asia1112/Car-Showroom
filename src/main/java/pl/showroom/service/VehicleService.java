package pl.showroom.service;

import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import pl.showroom.model.Vehicle;
import pl.showroom.utils.HibernateUtil;

import java.util.List;

public class VehicleService {
    public void save(Vehicle vehicle) {
        Session session = HibernateUtil.getSessionFactory().openSession();
        Transaction tx = session.beginTransaction();
        session.saveOrUpdate(vehicle);
        tx.commit();
        session.close();
    }

    public Vehicle getById(Long id) {
        Session session = HibernateUtil.getSessionFactory().openSession();
        Vehicle vehicle = session.get(Vehicle.class, id);
        session.close();
        return vehicle;
    }
}
