package pl.showroom.gui;

import pl.showroom.model.CarShowroom;
import pl.showroom.model.CarShowroomContainer;
import pl.showroom.model.ShowroomVehicle;
import pl.showroom.service.RatingService;

import javax.swing.table.AbstractTableModel;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ShowroomTableModel extends AbstractTableModel {
    private CarShowroomContainer container;
    private List<String> showroomNames;
    private Map<String, Long> ocenyCount = new HashMap<>();
    private Map<String, Double> ocenyAvg = new HashMap<>();

    private final String[] columnNames = {"Nazwa salonu", "Liczba pojazdów", "Pojemność", "Zapełnienie %","Liczba ocen", "Średnia ocen"};

    public ShowroomTableModel(CarShowroomContainer container) {
        this.container = container;
        this.showroomNames = new ArrayList<>(container.getShowrooms().keySet());
    }

    public void updateShowroomOrder() {
        this.showroomNames = new ArrayList<>(container.getShowrooms().keySet());
        fireTableDataChanged();
    }
    public void loadRatings(RatingService ratingService) {
        ocenyCount.clear();
        ocenyAvg.clear();
        List<Object[]> ratingStats = ratingService.getAverageRatingPerShowroom();

        for (Object[] row : ratingStats) {
            String name = (String) row[0];
            Double avg = (Double) row[1];
            Long count = (Long) row[2];
            ocenyAvg.put(name, avg);
            ocenyCount.put(name, count);
        }
    }

    @Override
    public int getRowCount() {
        return showroomNames.size();
    }

    @Override
    public int getColumnCount() {
        return columnNames.length;
    }

    @Override
    public String getColumnName(int column) {
        return columnNames[column];
    }

    @Override
    public Object getValueAt(int rowIndex, int columnIndex) {
        String name = showroomNames.get(rowIndex);
        CarShowroom showroom = container.getShowrooms().get(name);
        if (showroom == null) return "";

        return switch (columnIndex) {
            case 0 -> name;
            case 1 -> showroom.getVehicles().stream().mapToInt(ShowroomVehicle::getQuantity).sum();
            case 2 -> showroom.getMaxCapacity();
            case 3 -> String.format("%.2f%%", showroom.getOccupancy());
            case 4 -> ocenyCount.getOrDefault(name, 0L);
            case 5 -> String.format("%.2f", ocenyAvg.getOrDefault(name, 0.0));
            default -> "";
        };
    }
    public Double getAvgRating(String showroomName) {
        return ocenyAvg.getOrDefault(showroomName, 0.0);
    }

    public Long getRatingCount(String showroomName) {
        return ocenyCount.getOrDefault(showroomName, 0L);
    }

    public void setContainer(CarShowroomContainer container) {
        this.container = container;
    }

}
