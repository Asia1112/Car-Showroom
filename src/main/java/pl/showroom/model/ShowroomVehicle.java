package pl.showroom.model;

import com.fasterxml.jackson.annotation.JsonBackReference;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonManagedReference;
import jakarta.persistence.*;

import java.io.Serializable;

@Entity
@Table(name="showroom_vehicle")
public class ShowroomVehicle implements Serializable {
    private static final long serialVersionUID = 1L;
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    //@JsonIgnore
    @JoinColumn(name = "showroom_id")
    private CarShowroom showroom;

    @ManyToOne(cascade = CascadeType.ALL)
    private Vehicle vehicle;

    private int quantity;

    public ShowroomVehicle() {}

    public ShowroomVehicle(CarShowroom showroom, Vehicle vehicle, int quantity) {
        this.showroom = showroom;
        this.vehicle = vehicle;
        this.quantity = quantity;
    }

    public ShowroomVehicle(Vehicle v, int i) {
    }

    public Long getId() {
        return id;
    }

    public CarShowroom getShowroom() {
        return showroom;
    }

    public void setShowroom(CarShowroom showroom) {
        this.showroom = showroom;
    }

    public Vehicle getVehicle() {
        return vehicle;
    }

    public void setVehicle(Vehicle vehicle) {
        this.vehicle = vehicle;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }
}

