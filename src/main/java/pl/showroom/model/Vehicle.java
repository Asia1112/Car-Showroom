package pl.showroom.model;

import com.fasterxml.jackson.annotation.JsonBackReference;
import com.fasterxml.jackson.annotation.JsonIgnore;
import pl.showroom.utils.Exportable;
import jakarta.persistence.*;
import java.util.Objects;
import java.io.Serializable;

@Entity
@Table(name = "vehicle")
public class Vehicle implements Comparable<Vehicle>, Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Exportable
    private String brand;

    @Exportable
    private String model;

    @Exportable
    @Enumerated(EnumType.STRING)
    private ItemCondition condition;

    @Exportable
    private double price;

    @Exportable
    private int year;

    @Exportable
    private double mileage;

    @Exportable
    @Column(name = "engine_capacity")
    private double engine_capacity;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "showroom_id")
    private CarShowroom showroom;

    public Vehicle() {}

    public Vehicle(String brand, String model, ItemCondition condition, double price, int year, double mileage, double engine_capacity) {
        this.brand = brand;
        this.model = model;
        this.condition = condition;
        this.price = price;
        this.year = year;
        this.mileage = mileage;
        this.engine_capacity = engine_capacity;
    }

    public Vehicle(String bmw, String x5, int i, int i1, ItemCondition itemCondition) {
    }

    // Gettery i Settery

    public Long getId() {
        return id;
    }

    public String getBrand() {
        return brand;
    }

    public String getModel() {
        return model;
    }

    public ItemCondition getCondition() {
        return condition;
    }

    public double getPrice() {
        return price;
    }

    public int getYear() {
        return year;
    }

    public double getMileage() {
        return mileage;
    }

    public double getEngineCapacity() {
        return engine_capacity;
    }

    public CarShowroom getShowroom() {
        return showroom;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public void setBrand(String brand) {
        this.brand = brand;
    }

    public void setModel(String model) {
        this.model = model;
    }

    public void setCondition(ItemCondition condition) {
        this.condition = condition;
    }

    public void setPrice(double price) {
        this.price = price;
    }

    public void setYear(int year) {
        this.year = year;
    }

    public void setMileage(double mileage) {
        this.mileage = mileage;
    }

    public void setEngineCapacity(double engine_capacity) {
        this.engine_capacity = engine_capacity;
    }

    public void setShowroom(CarShowroom showroom) {
        this.showroom = showroom;
    }

    public void print() {
        System.out.println("Brand: " + brand);
        System.out.println("Model: " + model);
        System.out.println("Price: " + price);
        System.out.println("Year: " + year);
        System.out.println("Mileage: " + mileage);
        System.out.println("Engine Capacity: " + engine_capacity);
    }

    @Override
    public int compareTo(Vehicle other) {
        return this.brand.compareTo(other.brand);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Vehicle)) return false;
        Vehicle vehicle = (Vehicle) o;
        return Double.compare(vehicle.price, price) == 0 &&
                year == vehicle.year &&
                Double.compare(vehicle.mileage, mileage) == 0 &&
                Double.compare(vehicle.engine_capacity, engine_capacity) == 0 &&
                Objects.equals(brand, vehicle.brand) &&
                Objects.equals(model, vehicle.model) &&
                condition == vehicle.condition;
    }

    @Override
    public int hashCode() {
        return Objects.hash(brand, model, condition, price, year, mileage, engine_capacity);
    }
}
