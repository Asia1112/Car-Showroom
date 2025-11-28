package pl.showroom.gui;

import pl.showroom.exceptions.ShowroomCapacityExceededException;
import pl.showroom.model.CarShowroom;
import pl.showroom.model.CarShowroomContainer;
import pl.showroom.model.ItemCondition;
import pl.showroom.model.Vehicle;

public class DataGenerator {
    private static final DataGenerator instance = new DataGenerator();

    private DataGenerator() {
    }

    public static DataGenerator getInstance() {
        return instance;
    }

    public void generate(CarShowroomContainer container) {
        try {
            CarShowroom showroom1 = new CarShowroom("AutoMax", 4);
            CarShowroom showroom2 = new CarShowroom("MotoStar", 5);

            Vehicle v1 = new Vehicle("BMW", "X5", ItemCondition.NEW, 100000, 2023, 0, 3.0);
            Vehicle v2 = new Vehicle("Audi", "A4", ItemCondition.USED, 60000, 2020, 20000, 2.0);
            Vehicle v3 = new Vehicle("Opel", "Corsa", ItemCondition.DAMAGED, 25000, 2015, 100000, 1.2);
            try {
                showroom1.addProduct(v1);
                showroom1.addProduct(v1);
                showroom1.addProduct(v2);
                showroom2.addProduct(v3);
            } catch (ShowroomCapacityExceededException e) {
                e.printStackTrace(); // albo loguj lepiej
            }


            container.getShowrooms().put("AutoMax", showroom1);
            container.getShowrooms().put("MotoStar", showroom2);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}