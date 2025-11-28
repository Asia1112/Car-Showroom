package pl.showroom.dto;

import java.util.List;

public class CarShowroomDto {
    private String name;
    private int maxCapacity;
    private double occupancy;
    private List<VehicleDto> vehicles;

    // konstruktor
    public CarShowroomDto(String name, int maxCapacity, double occupancy, List<VehicleDto> vehicles) {
        this.name = name;
        this.maxCapacity = maxCapacity;
        this.occupancy = occupancy;
        this.vehicles = vehicles;
    }

    // gettery
    public String getName() { return name; }
    public int getMaxCapacity() { return maxCapacity; }
    public double getOccupancy() { return occupancy; }
    public List<VehicleDto> getVehicles() { return vehicles; }
}
