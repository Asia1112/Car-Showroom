package pl.showroom.model;

import com.fasterxml.jackson.annotation.JsonManagedReference;
import pl.showroom.exceptions.ShowroomCapacityExceededException;
import pl.showroom.exceptions.VehicleNotFoundException;
import jakarta.persistence.*;

import java.io.Serializable;
import java.util.*;
import java.util.stream.Collectors;

@Entity
@Table(name="car_showroom")
public class CarShowroom implements Serializable {
    private static final long serialVersionUID = 1L;
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;

    private int maxCapacity;

    @OneToMany(mappedBy = "showroom", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    private List<ShowroomVehicle> vehicles = new ArrayList<>();

    @OneToMany(mappedBy = "showroom", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    private List<Rating> ratings = new ArrayList<>();

    public CarShowroom() {}

    public CarShowroom(String name, int maxCapacity) {
        this.name = name;
        this.maxCapacity = maxCapacity;
    }

    public Long getId() { return id; }
    public String getName() { return name; }
    public int getMaxCapacity() { return maxCapacity; }
    public List<ShowroomVehicle> getVehicles() { return vehicles; }

    public void addProduct(Vehicle vehicle) throws ShowroomCapacityExceededException {
        int currentSize = vehicles.stream().mapToInt(ShowroomVehicle::getQuantity).sum();
        if (currentSize >= maxCapacity) {
            throw new ShowroomCapacityExceededException("Car showroom capacity exceeded");
        }

        for (ShowroomVehicle sv : vehicles) {
            if (sv.getVehicle().equals(vehicle)) {
                sv.setQuantity(sv.getQuantity() + 1);
                return;
            }
        }
        vehicles.add(new ShowroomVehicle(this, vehicle, 1));
    }

    public void getProduct(Vehicle vehicle) throws VehicleNotFoundException {
        for (Iterator<ShowroomVehicle> it = vehicles.iterator(); it.hasNext(); ) {
            ShowroomVehicle sv = it.next();
            if (sv.getVehicle().equals(vehicle)) {
                if (sv.getQuantity() > 1) {
                    sv.setQuantity(sv.getQuantity() - 1);
                } else {
                    it.remove();
                }
                return;
            }
        }
        throw new VehicleNotFoundException("Pojazd nie istnieje w salonie.");
    }

    public void removeProduct(String name) {
        vehicles.removeIf(sv -> sv.getVehicle().getBrand().equals(name) || sv.getVehicle().getModel().equals(name));
    }

    public Vehicle search(String name) {
        return vehicles.stream()
                .map(ShowroomVehicle::getVehicle)
                .filter(v -> (v.getBrand() + " " + v.getModel()).equals(name))
                .findFirst()
                .orElse(null);
    }

    public List<Vehicle> searchPartial(String fragment) {
        return vehicles.stream()
                .map(ShowroomVehicle::getVehicle)
                .filter(v -> v.getBrand().toLowerCase().contains(fragment.toLowerCase()))
                .collect(Collectors.toList());
    }

    public long countByCondition(ItemCondition condition) {
        return vehicles.stream()
                .map(ShowroomVehicle::getVehicle)
                .filter(v -> v.getCondition().equals(condition))
                .count();
    }

    public void summary() {
        if (vehicles.isEmpty()) {
            System.out.println("Showroom is empty");
            return;
        }

        for (ShowroomVehicle sv : vehicles) {
            sv.getVehicle().print();
            System.out.println("Quantity: " + sv.getQuantity());
            System.out.println("---------------");
        }
    }

    public List<Vehicle> sortByName() {
        return vehicles.stream()
                .map(ShowroomVehicle::getVehicle)
                .sorted()
                .collect(Collectors.toList());
    }

    public List<Vehicle> sortByYear() {
        return vehicles.stream()
                .map(ShowroomVehicle::getVehicle)
                .sorted((v1, v2) -> Integer.compare(v2.getYear(), v1.getYear()))
                .collect(Collectors.toList());
    }

    public Vehicle max() {
        return vehicles.stream()
                .map(ShowroomVehicle::getVehicle)
                .max(Comparator.comparing(Vehicle::getPrice))
                .orElse(null);
    }

    public double getOccupancy() {
        int total = vehicles.stream().mapToInt(ShowroomVehicle::getQuantity).sum();
        return maxCapacity == 0 ? 0 : (double) total / maxCapacity * 100;
    }
    @Override
    public String toString() {
        return name;
    }

    public List<Rating> getRatings() {
        return ratings;
    }

}
