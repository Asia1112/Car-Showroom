package pl.showroom.model;

import jakarta.persistence.*;
import java.io.Serializable;
import java.time.LocalDate;
//import java.util.Date;

@Entity
public class Rating implements Serializable {
    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private int value; // 0–5

    @ManyToOne
    @JoinColumn(name = "showroom_id", nullable = false)
    private CarShowroom showroom;

    @Column(nullable = true) // <-- to pozwala na null
    private String description;

    private String date; // automatyczna data wystawienia oceny

    public Rating() {}

    public Rating(int value, CarShowroom showroom, String description) {
        this.value = value;
        this.showroom = showroom;
        this.description = description;
        this.date = LocalDate.now().toString();
    }
    public Rating(int value) {
        this.value = value;
    }

    public Rating(String jan, double v) {
    }


    // Gettery i settery
    public Long getId() {
        return id;
    }

    public int getValue() {
        return value;
    }

    public void setValue(int value) {
        this.value = value;
    }

    public CarShowroom getShowroom() {
        return showroom;
    }

    public void setShowroom(CarShowroom showroom) {
        this.showroom = showroom;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getDate() {
        return date;
    }

    public void setDate(String date) {
        this.date = date;
    }
}
