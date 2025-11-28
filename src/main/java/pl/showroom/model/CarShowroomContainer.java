package pl.showroom.model;

import java.util.*;
import pl.showroom.exceptions.DuplicateShowroomException;

import java.io.Serializable;

public class CarShowroomContainer implements Serializable {
    private static final long serialVersionUID = 1L;
    private Map<String, CarShowroom> showrooms;


    public CarShowroomContainer(){
        this.showrooms=new LinkedHashMap<>();
    }

    public Map<String, CarShowroom> getShowrooms() {
        return showrooms;
    }

    public void addCenter(String name, int capacity) throws DuplicateShowroomException{
        if(showrooms.containsKey(name)){
            throw new DuplicateShowroomException(name);
        }
        showrooms.put(name,new CarShowroom(name, capacity));
    }
    public void removeCenter(String name){
        if(showrooms.containsKey(name)){
            showrooms.remove(name);
            System.out.println("Car showroom removed");
        }else{
            System.out.println("Car showroom does not exist");
        }
    }
    public List<String> findEmpty(){
        List<String> empty=new ArrayList<>();
        for(Map.Entry<String, CarShowroom> entry:showrooms.entrySet()){
            if(entry.getValue().getVehicles().isEmpty()){
                empty.add(entry.getKey());
            }
        }
        return empty;
    }

    public void summary(){
        for(Map.Entry<String, CarShowroom> entry:showrooms.entrySet()){
            System.out.println("Car showroom: " + entry.getKey()+" - full: " + entry.getValue().getOccupancy()+"%");
        }
    }
    public void sortByOccupancy() {
        List<Map.Entry<String, CarShowroom>> sorted = new ArrayList<>(showrooms.entrySet());
        sorted.sort((e1, e2) -> Double.compare(e2.getValue().getOccupancy(), e1.getValue().getOccupancy()));

        Map<String, CarShowroom> sortedMap = new LinkedHashMap<>();
        for (Map.Entry<String, CarShowroom> entry : sorted) {
            sortedMap.put(entry.getKey(), entry.getValue());
        }

        showrooms.clear();
        showrooms.putAll(sortedMap);
    }

}
