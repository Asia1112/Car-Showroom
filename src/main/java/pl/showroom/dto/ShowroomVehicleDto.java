package pl.showroom.dto;

public class ShowroomVehicleDto {
    //private Long id;
    private String brand;
    private String model;
    private double price;
    private int year;
    private String condition;
    private int quantity;

    public ShowroomVehicleDto(String brand, String model, double price, int year, String condition, int quantity) {
        this.brand = brand;
        this.model = model;
        this.price = price;
        this.year = year;
        this.condition = condition;
        this.quantity = quantity;
    }
    public String getBrand() { return brand; }
    public String getModel() { return model; }
    public double getPrice() { return price; }
    public int getYear() { return year; }
    public String getCondition() { return condition; }
    public int getQuantity() { return quantity; }
}
