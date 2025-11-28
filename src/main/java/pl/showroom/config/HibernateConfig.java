package pl.showroom.config;

import org.hibernate.SessionFactory;
import org.hibernate.boot.registry.StandardServiceRegistryBuilder;
import org.hibernate.service.ServiceRegistry;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;

import pl.showroom.model.CarShowroom;
import pl.showroom.model.Rating;
import pl.showroom.model.ShowroomVehicle;
import pl.showroom.model.Vehicle;

@Configuration
@ComponentScan(basePackages = "pl.showroom")
public class HibernateConfig {

    @Bean
    public SessionFactory sessionFactory() {
        org.hibernate.cfg.Configuration configuration = new org.hibernate.cfg.Configuration();

        // Dodaj klasy encji
        configuration.addAnnotatedClass(CarShowroom.class);
        configuration.addAnnotatedClass(Vehicle.class);
        configuration.addAnnotatedClass(ShowroomVehicle.class);
        configuration.addAnnotatedClass(Rating.class);

        // Wczytaj konfigurację z pliku hibernate.cfg.xml (src/main/resources)
        configuration.configure();

        ServiceRegistry serviceRegistry = new StandardServiceRegistryBuilder()
                .applySettings(configuration.getProperties())
                .build();

        return configuration.buildSessionFactory(serviceRegistry);
    }
}
