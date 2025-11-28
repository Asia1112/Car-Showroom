package pl.showroom.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import pl.showroom.model.Vehicle;

public interface VehicleRepository extends JpaRepository<Vehicle, Long> {
}
