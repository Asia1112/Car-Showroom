package pl.showroom.service;

import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Root;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import pl.showroom.model.CarShowroom;
import pl.showroom.model.Rating;
import pl.showroom.utils.HibernateUtil;

import java.util.List;

public class RatingService {
    public void save(Rating rating) {
        Session session = HibernateUtil.getSessionFactory().openSession();
        Transaction tx = session.beginTransaction();
        session.saveOrUpdate(rating);
        tx.commit();
        session.close();
    }

    public void delete(Rating rating) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Transaction tx = session.beginTransaction();
            session.delete(rating);
            tx.commit();
        }
    }

    public List<Rating> getAll() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createQuery("from Rating", Rating.class).list();
        }
    }

    public List<Object[]> getAverageRatingPerShowroom() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            CriteriaBuilder cb = session.getCriteriaBuilder();
            CriteriaQuery<Object[]> query = cb.createQuery(Object[].class);
            Root<Rating> root = query.from(Rating.class);

            query.multiselect(
                    root.get("showroom").get("name"),
                    cb.avg(root.get("value")),
                    cb.count(root.get("id"))
            ).groupBy(root.get("showroom").get("name"));

            return session.createQuery(query).getResultList();
        }
    }

    public double getAverageRating(CarShowroom showroom) {
        if (showroom.getRatings() == null || showroom.getRatings().isEmpty()) {
            return 0.0;
        }

        return showroom.getRatings().stream()
                .mapToInt(Rating::getValue)
                .average()
                .orElse(0.0);
    }

    public double getAverageRatingFromDb(CarShowroom showroom) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Double result = session.createQuery(
                            "select avg(r.value) from Rating r where r.showroom = :s", Double.class)
                    .setParameter("s", showroom)
                    .uniqueResult();
            return result != null ? result : 0.0;
        }
    }
}
