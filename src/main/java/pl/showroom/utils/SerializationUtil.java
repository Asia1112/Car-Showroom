package pl.showroom.utils;

import java.io.*;
import pl.showroom.model.CarShowroomContainer;
public class SerializationUtil {

    public static void saveToFile(CarShowroomContainer container, String filename) {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(filename))) {
            oos.writeObject(container);
            System.out.println("Zapisano do pliku: " + filename);
        } catch (IOException e) {
            System.err.println("Błąd zapisu: " + e.getMessage());
        }
    }

    public static CarShowroomContainer loadFromFile(String filename) {
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(filename))) {
            CarShowroomContainer container = (CarShowroomContainer) ois.readObject();
            System.out.println("Wczytano z pliku: " + filename);
            return container;
        } catch (IOException | ClassNotFoundException e) {
            System.err.println("Błąd odczytu: " + e.getMessage());
            return null;
        }
    }
}
