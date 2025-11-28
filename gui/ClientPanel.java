package pl.showroom.gui;

import pl.showroom.exceptions.NoShowroomSelectedException;
import pl.showroom.exceptions.VehicleNotFoundException;
import pl.showroom.model.*;
import pl.showroom.service.CarShowroomService;

import javax.swing.*;
import java.util.List;
import java.util.ArrayList;
import java.awt.*;
public class ClientPanel extends JPanel {
    private MainApp app;
    private CarShowroomContainer container;
    private CarShowroomService showroomService;

    private JTable centerTable;
    private JTable vehicleTable;
    private ShowroomTableModel centerTableModel;
    private VehicleTableModel vehicleTableModel;

    private JTextField filterField;
    private JComboBox<ItemCondition> conditionBox;
    private JButton reserveButton;
    private JButton contactButton;
    private JButton backButton;
    private JLabel ratingInfoLabel;

    public ClientPanel(MainApp app, CarShowroomContainer container, CarShowroomService showroomService, ShowroomTableModel centerTableModel) {
        this.app = app;
        this.container = container;
        this.showroomService = showroomService;
        this.centerTableModel = centerTableModel;
        setLayout(new BorderLayout());

        centerTable = new JTable(centerTableModel);
        vehicleTableModel = new VehicleTableModel();
        vehicleTable = new JTable(vehicleTableModel);

        centerTable.getSelectionModel().addListSelectionListener(e -> updateVehicleTable());

        JPanel tablePanel = new JPanel(new GridLayout(1, 2));
        tablePanel.add(new JScrollPane(centerTable));
        tablePanel.add(new JScrollPane(vehicleTable));

        add(tablePanel, BorderLayout.CENTER);

        // Panel filtrów i akcji
        JPanel bottomPanel = new JPanel();
        filterField = new JTextField(15);
        conditionBox = new JComboBox<>();
        conditionBox.addItem(null);  // Reprezentuje „Wszystkie”
        for (ItemCondition condition : ItemCondition.values()) {
            conditionBox.addItem(condition);
        }
        reserveButton = new JButton("Zarezerwuj pojazd");
        contactButton = new JButton("Poproś o kontakt");
        backButton = new JButton("Powrót");
        JButton ratingButton = new JButton("Oceń salon");
        bottomPanel.add(ratingButton);

        bottomPanel.add(new JLabel("Filtr nazwy:"));
        bottomPanel.add(filterField);
        bottomPanel.add(new JLabel("Stan:"));
        bottomPanel.add(conditionBox);
        bottomPanel.add(reserveButton);
        bottomPanel.add(contactButton);
        bottomPanel.add(backButton);

        ratingInfoLabel = new JLabel("Brak danych o ocenach.");
        add(ratingInfoLabel, BorderLayout.NORTH);

        add(bottomPanel, BorderLayout.SOUTH);

        // Obsługa zdarzeń
        backButton.addActionListener(e -> app.showPanel("login"));
        ratingButton.addActionListener(e -> app.showPanel("rating"));
        filterField.addActionListener(e -> applyFilter());
        conditionBox.addActionListener(e -> applyFilter());

        reserveButton.addActionListener(e -> reserveVehicle());
        contactButton.addActionListener(e -> JOptionPane.showMessageDialog(this,
                "Dziękujemy! Skontaktujemy się z Tobą wkrótce."));
    }

    private void updateVehicleTable() {
        int selectedRow = centerTable.getSelectedRow();
        if (selectedRow >= 0) {
            String name = (String) centerTableModel.getValueAt(selectedRow, 0);
            CarShowroom showroom = container.getShowrooms().get(name);
            vehicleTableModel.setVehicles(showroom, centerTableModel);

            // 🔽 aktualizacja labelki z ocenami
            Double avg = centerTableModel.getAvgRating(name);
            Long count = centerTableModel.getRatingCount(name);
            if (count != null && count > 0) {
                ratingInfoLabel.setText("Średnia ocen: " + String.format("%.2f", avg) + ", liczba ocen: " + count);
            } else {
                ratingInfoLabel.setText("Ten salon nie ma jeszcze ocen.");
            }
        }
    }


    private void applyFilter() {
        int selectedRow = centerTable.getSelectedRow();
        if (selectedRow >= 0) {
            String name = (String) centerTableModel.getValueAt(selectedRow, 0);
            CarShowroom showroom = container.getShowrooms().get(name);

            String fragment = filterField.getText().toLowerCase().trim();
            ItemCondition selectedCondition = (ItemCondition) conditionBox.getSelectedItem();

            // Lista model.ShowroomVehicle do wyświetlenia
            List<ShowroomVehicle> filteredVehicles = new ArrayList<>();

            for (ShowroomVehicle sv : showroom.getVehicles()) {
                Vehicle v = sv.getVehicle();
                int qty = sv.getQuantity();

                boolean brandMatches = fragment.isEmpty() || v.getBrand().toLowerCase().contains(fragment);
                boolean conditionMatches = selectedCondition == null || v.getCondition() == selectedCondition;

                if (brandMatches && conditionMatches) {
                    filteredVehicles.add(new ShowroomVehicle(null, v, qty)); // null jako showroom, bo tylko do widoku
                }
            }

            // Tworzymy tymczasowy showroom tylko do przekazania do tabeli
            CarShowroom temp = new CarShowroom("filtered", 1000);
            temp.getVehicles().addAll(filteredVehicles);

            vehicleTableModel.setVehicles(temp, centerTableModel);
        }
    }

    private void reserveVehicle() {
        try {
            int selectedCenter = centerTable.getSelectedRow();
            int selectedVehicle = vehicleTable.getSelectedRow();

            if (selectedCenter < 0 ) {
                throw new NoShowroomSelectedException();
            }
            if (selectedVehicle < 0) {
                throw new VehicleNotFoundException("Nie wybrano żadnego pojazdu"); // brak pojazdu
            }

            String name = (String) centerTableModel.getValueAt(selectedCenter, 0);
            CarShowroom showroom = container.getShowrooms().get(name);
            Vehicle vehicle = vehicleTableModel.getVehicleAt(selectedVehicle);

            showroom.getProduct(vehicle);
            showroomService.update(showroom); // zapis do bazy
            updateVehicleTable();
            centerTableModel.fireTableDataChanged();
            JOptionPane.showMessageDialog(this, "Zarezerwowano pojazd.");

        } catch (NoShowroomSelectedException e) {
            JOptionPane.showMessageDialog(this, "Nie wybrano żadnego salonu.", "Błąd", JOptionPane.ERROR_MESSAGE);
        } catch (VehicleNotFoundException e) {
            JOptionPane.showMessageDialog(this, "Nie wybrano żadnego pojazdu.", "Błąd", JOptionPane.ERROR_MESSAGE);
        }
    }
    public void refreshData() {
        List<CarShowroom> showrooms = showroomService.getAll();
        container.getShowrooms().clear();
        for (CarShowroom s : showrooms) {
            container.getShowrooms().put(s.getName(), s);
        }
        centerTableModel.updateShowroomOrder();
        centerTableModel.fireTableDataChanged();
        vehicleTableModel.clear();
    }
    public void reloadTableOnly() {
        centerTableModel.updateShowroomOrder();
        centerTableModel.fireTableDataChanged();
        vehicleTableModel.clear();
    }

    public ShowroomTableModel getShowroomTableModel() {
        return centerTableModel;
    }

}
