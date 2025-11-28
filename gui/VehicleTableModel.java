package pl.showroom.gui;

import pl.showroom.model.CarShowroom;
import pl.showroom.model.ItemCondition;
import pl.showroom.model.Vehicle;
import pl.showroom.model.ShowroomVehicle;
import javax.swing.*;
import javax.swing.table.AbstractTableModel;
import java.util.ArrayList;
import java.util.List;

public class VehicleTableModel extends AbstractTableModel {
    private final String[] columnNames = {"Marka", "Model", "Stan", "Cena", "Rok", "Przebieg", "Pojemność", "Ilość"};
    private List<ShowroomVehicle> vehicles;
    private CarShowroom showroom;
    private ShowroomTableModel centerTableModel;

    public VehicleTableModel() {
        this.vehicles = new ArrayList<>();
    }

    public void setVehicles(CarShowroom showroom, ShowroomTableModel centerTableModel) {
        this.showroom = showroom;
        this.centerTableModel = centerTableModel;
        this.vehicles = new ArrayList<>(showroom.getVehicles());
        fireTableDataChanged();
    }

    public void clear() {
        this.vehicles.clear();
        fireTableDataChanged();
    }

    public Vehicle getVehicleAt(int row) {
        return vehicles.get(row).getVehicle();
    }

    @Override
    public int getRowCount() {
        return vehicles.size();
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
        ShowroomVehicle sv = vehicles.get(rowIndex);
        Vehicle v = sv.getVehicle();
        int qty = sv.getQuantity();

        return switch (columnIndex) {
            case 0 -> v.getBrand();
            case 1 -> v.getModel();
            case 2 -> v.getCondition();
            case 3 -> v.getPrice();
            case 4 -> v.getYear();
            case 5 -> v.getMileage();
            case 6 -> v.getEngineCapacity();
            case 7 -> qty;
            default -> "";
        };
    }

    @Override
    public boolean isCellEditable(int rowIndex, int columnIndex) {
        return columnIndex != 0 && columnIndex != 1;
    }

    @Override
    public void setValueAt(Object aValue, int rowIndex, int columnIndex) {
        ShowroomVehicle sv = vehicles.get(rowIndex);
        Vehicle vehicle = sv.getVehicle();
        int oldQty = sv.getQuantity();

        try {
            switch (columnIndex) {
                case 2 -> vehicle.setCondition(ItemCondition.valueOf(aValue.toString()));
                case 3 -> vehicle.setPrice(Double.parseDouble(aValue.toString()));
                case 4 -> vehicle.setYear(Integer.parseInt(aValue.toString()));
                case 5 -> vehicle.setMileage(Double.parseDouble(aValue.toString()));
                case 6 -> vehicle.setEngineCapacity(Double.parseDouble(aValue.toString()));
                case 7 -> {
                    int newQty = Integer.parseInt(aValue.toString());
                    if (newQty < 0) throw new IllegalArgumentException("Ilość nie może być ujemna");

                    int totalOther = vehicles.stream()
                            .filter(e -> !e.getVehicle().equals(vehicle))
                            .mapToInt(ShowroomVehicle::getQuantity)
                            .sum();

                    if (totalOther + newQty > showroom.getMaxCapacity()) {
                        JOptionPane.showMessageDialog(null, "Przekroczono pojemność salonu!", "Błąd", JOptionPane.ERROR_MESSAGE);
                        return;
                    }

                    sv.setQuantity(newQty);
                }
            }

            fireTableCellUpdated(rowIndex, columnIndex);
            if (centerTableModel != null) {
                centerTableModel.fireTableDataChanged();
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "Błąd podczas edycji: " + e.getMessage(), "Błąd", JOptionPane.ERROR_MESSAGE);
        }
    }
}
