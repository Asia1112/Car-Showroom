package pl.showroom.service;

import org.springframework.stereotype.Service;
import pl.showroom.model.CarShowroom;
import pl.showroom.model.ShowroomVehicle;
import pl.showroom.model.Vehicle;

import java.io.FileWriter;
import java.io.IOException;

public class CsvService {
    public void exportToCsv(CarShowroom showroom, String filename) {
        try (FileWriter writer = new FileWriter(filename)) {
            writer.write("Marka,Model,Rok,Cena,Przebieg,Silnik,Ilość\n");
            for (ShowroomVehicle sv : showroom.getVehicles()) {
                Vehicle v = sv.getVehicle();
                writer.write(String.format("%s,%s,%d,%.2f,%.2f,%.1f,%d\n",
                        v.getBrand(), v.getModel(), v.getYear(), v.getPrice(),
                        v.getMileage(), v.getEngineCapacity(), sv.getQuantity()));
            }
        } catch (IOException e) {
            throw new RuntimeException("Błąd zapisu do CSV: " + e.getMessage());
        }
    }
}
