package pl.showroom.utils;

import pl.showroom.model.*;

import java.io.*;
import java.lang.reflect.Field;
import java.util.*;

public class CsvUtil {

    public static void exportShowroom(CarShowroom showroom, String filename) {
        try (PrintWriter writer = new PrintWriter(new FileWriter(filename))) {
            writer.println("Brand,Model,Price,Year,Condition,Quantity");
            for (ShowroomVehicle sv : showroom.getVehicles()) {
                Vehicle v = sv.getVehicle();
                writer.printf("%s,%s,%.2f,%d,%s,%d%n",
                        v.getBrand(), v.getModel(), v.getPrice(), v.getYear(), v.getCondition(), sv.getQuantity());
            }
            System.out.println("Eksport zakończony: " + filename);
        } catch (IOException e) {
            System.err.println("Błąd eksportu: " + e.getMessage());
        }
    }

    public static List<Vehicle> importVehicles(String filename) {
        List<Vehicle> list = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(new FileReader(filename))) {
            String line = reader.readLine(); // skip header
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(",");
                if (parts.length == 6) {
                    String brand = parts[0];
                    String model = parts[1];
                    double price = Double.parseDouble(parts[2]);
                    int year = Integer.parseInt(parts[3]);
                    ItemCondition condition = ItemCondition.valueOf(parts[4]);
                    double mileage = Double.parseDouble(parts[5]);
                    double engineCapacity = Double.parseDouble(parts[6]);
                    int quantity = Integer.parseInt(parts[7]);
                    Vehicle v = new Vehicle(brand, model, condition, price, year, mileage,engineCapacity);
                    for (int i = 0; i < quantity; i++) {
                        list.add(v);
                    }
                }
            }
            System.out.println("Import zakończony: " + filename);
        } catch (IOException e) {
            System.err.println("Błąd importu: " + e.getMessage());
        }
        return list;
    }

    public static void exportWithAnnotations(Object obj, String filename) {
        try (PrintWriter writer = new PrintWriter(new FileWriter(filename))) {
            Field[] fields = obj.getClass().getDeclaredFields();
            List<Field> exportableFields = new ArrayList<>();

            for (Field field : fields) {
                if (field.isAnnotationPresent(Exportable.class)) {
                    field.setAccessible(true);
                    exportableFields.add(field);
                }
            }

            for (Field field : exportableFields) {
                writer.print(field.getName() + ",");
            }
            writer.println();

            for (Field field : exportableFields) {
                writer.print(field.get(obj) + ",");
            }
            writer.println();

            System.out.println("Eksport refleksyjny zakończony: " + filename);

        } catch (IOException | IllegalAccessException e) {
            System.err.println("Błąd refleksyjnego eksportu: " + e.getMessage());
        }
    }
}