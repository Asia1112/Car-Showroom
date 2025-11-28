package pl.showroom.console;

import pl.showroom.exceptions.DuplicateShowroomException;
import pl.showroom.exceptions.ShowroomCapacityExceededException;
import pl.showroom.exceptions.VehicleNotFoundException;
import pl.showroom.model.CarShowroom;
import pl.showroom.model.CarShowroomContainer;
import pl.showroom.model.ItemCondition;
import pl.showroom.model.Vehicle;

public class Main {
    public static void main(String[] args) {
        CarShowroomContainer container = new CarShowroomContainer();

        //tworzenie salonów
        try{
            container.addCenter("SuperAuta", 6);
            container.addCenter("Błyskawica", 5);
            container.addCenter("Zygzak", 4);
        }catch(DuplicateShowroomException e) {
            System.err.println("Nie można dodać salonu: " + e.getMessage());
        }

        //pobranie salonów i przypisanie do zmiennych
        CarShowroom superAuta = container.getShowrooms().get("SuperAuta");
        CarShowroom błyskawica = container.getShowrooms().get("Błyskawica");
        CarShowroom zygzak = container.getShowrooms().get("Zygzak");

        //utworzenie pojazdów
        Vehicle v1 = new Vehicle("BMW", "X5", ItemCondition.NEW, 100000, 2024, 0,3.0);
        Vehicle v2 = new Vehicle("Toyota", "Corolla", ItemCondition.USED, 55000, 2018, 80000, 1.6);
        Vehicle v3 = new Vehicle("Audi", "A3", ItemCondition.USED, 40000, 2015, 120000, 1.4);
        Vehicle v4 = new Vehicle("Audi", "A4", ItemCondition.DAMAGED, 120000, 2021, 0, 2.0);

        //dodanie pojazdów do salonów
        try {
            superAuta.addProduct(v1);
            superAuta.addProduct(v1);
            superAuta.addProduct(v3);
            superAuta.addProduct(v4);
            błyskawica.addProduct(v2);
        } catch (ShowroomCapacityExceededException e) {
            e.printStackTrace(); // lub JOptionPane jeśli GUI
        }

        //podsumowanie salonów
        System.out.println("Podsumowanie salonów:");
        container.summary();

        //wyszukiwanie po pełnej nazwie
        System.out.println("\nWyszukiwanie po pełnej nazwie 'Audi A3':");
        //Scanner scanner = new Scanner(System.in);
        Vehicle found = superAuta.search("Audi A3");
        if(found != null){
            found.print();
        }else{
            System.out.println("Not found");
        }

        //wyszukiwanie po fragmencie
        System.out.println("\nWyszukiwanie po fragmencie 'Audi':");
        for(Vehicle v:superAuta.searchPartial("Audi")){
            v.print();
        }

        //liczenie po stanie
        System.out.println("\nLiczenie po stanie 'USED' w SuperAuta");
        long usedCount = superAuta.countByCondition(ItemCondition.USED);
        System.out.println("USED vehicles: " + usedCount);

        //sortowanie po nazwie
        System.out.println("\nSortowanie po nazwie");
        for(Vehicle v:superAuta.sortByName()){
            v.print();
        }

        //sortowanie po roku
        System.out.println("\nSortowanie po roku");
        for(Vehicle v:superAuta.sortByYear()){
            v.print();
        }

        //najdroższe auto
        System.out.println("\nNajdroższe auto: ");
        Vehicle maxPrice=superAuta.max();
        if(maxPrice!=null){
            maxPrice.print();
        }

        //zmniejszenie ilości danego pojazdu
        System.out.println("\nUsunięcie jednego pojazdu - 'BMW X5'\nPrzed:");
        superAuta.summary();
        try{
            superAuta.getProduct(v1);
        }catch(VehicleNotFoundException e){
            System.err.println("Błąd przy usuwaniu pojazdu: " + e.getMessage());
        }
        System.out.println("Po:");
        superAuta.summary();

        //usunięcie pojazdu
        System.out.println("\nUsunięcie pojazdu danej marki - 'Audi'");
        superAuta.removeProduct("Audi");
        superAuta.summary();

        //pokazanie pustych salonów
        System.out.println("\nPuste salony:");
        System.out.println(container.findEmpty());

        //usunięcie salonu
        System.out.println("\nUsunięcie salonu - 'Zygzak'");
        container.removeCenter("Zygzak");

        //podsumowanie
        System.out.println("\nPodsumowanie salonów:");
        container.summary();

    }


}