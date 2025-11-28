package pl.showroom.gui;

import pl.showroom.exceptions.ShowroomCapacityExceededException;
import pl.showroom.exceptions.DuplicateShowroomException;
import pl.showroom.exceptions.VehicleNotFoundException;
import pl.showroom.exceptions.InvalidVehicleDataException;
import pl.showroom.exceptions.NoShowroomSelectedException;
import pl.showroom.model.CarShowroom;
import pl.showroom.model.CarShowroomContainer;
import pl.showroom.model.ItemCondition;
import pl.showroom.model.Vehicle;
import pl.showroom.service.CarShowroomService;
import pl.showroom.utils.CsvUtil;
import javax.swing.*;
import java.awt.*;
import java.io.ObjectOutputStream;
import java.io.ObjectInputStream;
import java.io.FileOutputStream;
import java.io.FileInputStream;
import java.io.IOException;

public class AdminPanel extends JPanel {
    private MainApp app;
    private CarShowroomContainer container;

    private JTable centerTable;
    private JTable vehicleTable;
    private ShowroomTableModel centerTableModel;
    private VehicleTableModel vehicleTableModel;

    private JButton addCenterButton;
    private JButton removeCenterButton;
    private JButton addVehicleButton;
    private JButton removeVehicleButton;
    private JButton sortCentersButton;
    private JButton backButton;
    private JButton saveToFileButton;
    private JButton loadFromFileButton;
    private JButton exportCsvButton;
    private JButton importCsvButton;

    //private int selectedColumn = -1; //kliknięcie kolumny
    private CarShowroomService showroomService;

    public AdminPanel(MainApp app, CarShowroomContainer container, CarShowroomService showroomService, ShowroomTableModel sharedTableModel) {
        this.app = app;
        this.container = container;
        this.showroomService = showroomService;
        this.centerTableModel = sharedTableModel;
        setLayout(new BorderLayout());

        // MODELE
        centerTable = new JTable(centerTableModel);


        vehicleTableModel = new VehicleTableModel();
        vehicleTable = new JTable(vehicleTableModel);

        centerTable.getSelectionModel().addListSelectionListener(e -> updateVehicleTable());

        JPanel tablePanel = new JPanel(new GridLayout(1, 2));
        tablePanel.add(new JScrollPane(centerTable));
        tablePanel.add(new JScrollPane(vehicleTable));
        add(tablePanel, BorderLayout.CENTER);

        // PRZYCISKI
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));

        addCenterButton = new JButton("Dodaj salon");
        removeCenterButton = new JButton("Usuń salon");
        addVehicleButton = new JButton("Dodaj pojazd");
        removeVehicleButton = new JButton("Usuń pojazd");
        sortCentersButton = new JButton("Sortuj salony po obciążeniu");
        backButton = new JButton("Powrót");
        saveToFileButton = new JButton("Zapisz do pliku");
        loadFromFileButton = new JButton("Wczytaj z pliku");
        exportCsvButton = new JButton("Eksportuj salon do CSV");
        exportCsvButton.addActionListener(e -> exportShowroomToCsv());
        importCsvButton = new JButton("Importuj pojazdy z CSV");
        importCsvButton.addActionListener(e -> importVehiclesFromCsv());
        buttonPanel.add(importCsvButton);

        saveToFileButton.addActionListener(e -> saveToFile());
        loadFromFileButton.addActionListener(e -> loadFromFile());

        buttonPanel.add(saveToFileButton);
        buttonPanel.add(loadFromFileButton);
        buttonPanel.add(exportCsvButton);

        addCenterButton.addActionListener(e -> addShowroom());
        removeCenterButton.addActionListener(e -> removeShowroom());
        addVehicleButton.addActionListener(e -> addVehicle());
        removeVehicleButton.addActionListener(e -> removeVehicle());
        sortCentersButton.addActionListener(e -> sortCentersByLoad());
        buttonPanel.add(addCenterButton);
        buttonPanel.add(removeCenterButton);
        buttonPanel.add(addVehicleButton);
        buttonPanel.add(removeVehicleButton);
        buttonPanel.add(sortCentersButton);
        buttonPanel.add(backButton);

        add(buttonPanel, BorderLayout.SOUTH);

        backButton.addActionListener(e -> {
            app.reloadShowroomsFromDatabase();
            app.getClientPanel().refreshData();
            app.showPanel("login");
        });
    }

    private void updateVehicleTable() {
        int selectedRow = centerTable.getSelectedRow();
        if (selectedRow >= 0) {
            String name = (String) centerTableModel.getValueAt(selectedRow, 0);
            CarShowroom showroom = container.getShowrooms().get(name);
            vehicleTableModel.setVehicles(showroom, centerTableModel);
        }
    }

    private void addShowroom() {
        String name = JOptionPane.showInputDialog(this, "Nazwa salonu:");
        String capacityStr = JOptionPane.showInputDialog(this, "Pojemność magazynu:");
        try {
            int capacity = Integer.parseInt(capacityStr);
            try {
                container.addCenter(name, capacity);
                showroomService.save(container.getShowrooms().get(name));
                centerTableModel.updateShowroomOrder();
                centerTableModel.fireTableDataChanged();
            } catch (DuplicateShowroomException e) {
                JOptionPane.showMessageDialog(this, e.getMessage(), "Błąd", JOptionPane.ERROR_MESSAGE);
            }
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Nieprawidłowa liczba.");
        }
    }

    private void removeShowroom() {
        try {
            int selectedRow = centerTable.getSelectedRow();
            if (selectedRow < 0) {
                throw new NoShowroomSelectedException();
            }

            String name = (String) centerTableModel.getValueAt(selectedRow, 0);
            CarShowroom showroom = container.getShowrooms().get(name);
            showroomService.delete(showroom);
            container.removeCenter(name);
            centerTableModel.updateShowroomOrder();
            centerTableModel.fireTableDataChanged();
            vehicleTableModel.clear();

        } catch (NoShowroomSelectedException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Błąd", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void addVehicle() {
        try{
            int selectedRow = centerTable.getSelectedRow();
            if (selectedRow < 0) {
                throw new NoShowroomSelectedException();
            }
                String centerName = (String) centerTableModel.getValueAt(selectedRow, 0);
                CarShowroom showroom = container.getShowrooms().get(centerName);

                String brand = JOptionPane.showInputDialog(this, "Marka:");
                String model = JOptionPane.showInputDialog(this, "Model:");
                String priceStr = JOptionPane.showInputDialog(this, "Cena:");
                String yearStr = JOptionPane.showInputDialog(this, "Rok:");
                String mileageStr = JOptionPane.showInputDialog(this, "Przebieg:");
                String engineStr = JOptionPane.showInputDialog(this, "Pojemność silnika:");
                ItemCondition condition = (ItemCondition) JOptionPane.showInputDialog(this, "Stan:",
                        "Wybierz stan", JOptionPane.QUESTION_MESSAGE, null,
                        ItemCondition.values(), ItemCondition.NEW);

                try {
                    double price = Double.parseDouble(priceStr);
                    int year = Integer.parseInt(yearStr);
                    double mileage = Double.parseDouble(mileageStr);
                    double engine = Double.parseDouble(engineStr);

                    if (brand.isEmpty() || model.isEmpty()) {
                        throw new InvalidVehicleDataException("Marka i model nie mogą być puste.");
                    }
                    if (price <= 0 || year < 1700 || year > 2025 || mileage < 0 || engine <= 0) {
                        throw new InvalidVehicleDataException("Wprowadź poprawne wartości liczbowe.");
                    }

                    Vehicle vehicle = new Vehicle(brand, model, condition, price, year, mileage, engine);

                    try {
                        showroom.addProduct(vehicle);// może rzucić ShowroomCapacityExceededException
                        showroomService.update(showroom);
                        vehicleTableModel.setVehicles(showroom, centerTableModel);
                        centerTableModel.fireTableDataChanged();
                    } catch (ShowroomCapacityExceededException ex) {
                        JOptionPane.showMessageDialog(this, ex.getMessage(), "Błąd", JOptionPane.ERROR_MESSAGE);
                    }

                } catch (NumberFormatException | InvalidVehicleDataException e) {
                    JOptionPane.showMessageDialog(this, e.getMessage(), "Błędne dane pojazdu", JOptionPane.ERROR_MESSAGE);
                }

        }catch (NoShowroomSelectedException e){
            JOptionPane.showMessageDialog(this, e.getMessage(), "Błąd", JOptionPane.ERROR_MESSAGE);
        }

    }

    private void removeVehicle() {
        try {
            int selectedShowroomRow = centerTable.getSelectedRow();
            int selectedVehicleRow = vehicleTable.getSelectedRow();

            if (selectedShowroomRow < 0) {
                throw new NoShowroomSelectedException();
            }
            if (selectedVehicleRow < 0) {
                throw new IllegalStateException("Nie wybrano żadnego pojazdu.");
            }

            String showroomName = (String) centerTableModel.getValueAt(selectedShowroomRow, 0);
            CarShowroom showroom = container.getShowrooms().get(showroomName);
            Vehicle vehicle = vehicleTableModel.getVehicleAt(selectedVehicleRow);

            try {
                showroom.getProduct(vehicle); // usuwa pojazd
                showroomService.update(showroom);
                vehicleTableModel.setVehicles(showroom, centerTableModel);
                centerTableModel.fireTableDataChanged();
            } catch (VehicleNotFoundException e) {
                JOptionPane.showMessageDialog(this, e.getMessage(), "Pojazd nie znaleziony", JOptionPane.ERROR_MESSAGE);
            }

        } catch (NoShowroomSelectedException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Brak salonu", JOptionPane.ERROR_MESSAGE);
        } catch (IllegalStateException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Brak pojazdu", JOptionPane.ERROR_MESSAGE);
        }
    }


    private void sortCentersByLoad() {
        container.sortByOccupancy();
        centerTableModel.updateShowroomOrder();
    }
    private void saveToFile() {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream("salony.bin"))) {
            oos.writeObject(container);
            JOptionPane.showMessageDialog(this, "Zapisano do pliku salony.bin");
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "Błąd zapisu: " + e.getMessage());
        }
    }

    private void loadFromFile() {
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream("salony.bin"))) {
            CarShowroomContainer restored = (CarShowroomContainer) ois.readObject();
            container.getShowrooms().clear();
            container.getShowrooms().putAll(restored.getShowrooms());
            centerTableModel.updateShowroomOrder();
            centerTableModel.fireTableDataChanged();
            vehicleTableModel.clear();
            JOptionPane.showMessageDialog(this, "Wczytano dane z pliku salony.bin");
        } catch (IOException | ClassNotFoundException e) {
            JOptionPane.showMessageDialog(this, "Błąd odczytu: " + e.getMessage());
        }
    }

    private void exportShowroomToCsv() {
        int selectedRow = centerTable.getSelectedRow();
        if (selectedRow < 0) {
            JOptionPane.showMessageDialog(this, "Najpierw wybierz salon z listy.", "Brak wyboru", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String name = (String) centerTableModel.getValueAt(selectedRow, 0);
        CarShowroom showroom = container.getShowrooms().get(name);

        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setSelectedFile(new java.io.File(name + ".csv"));
        int result = fileChooser.showSaveDialog(this);

        if (result == JFileChooser.APPROVE_OPTION) {
            String path = fileChooser.getSelectedFile().getAbsolutePath();
            CsvUtil.exportShowroom(showroom, path);
            JOptionPane.showMessageDialog(this, "Eksportowano salon do pliku:\n" + path);
        }
    }

    private void importVehiclesFromCsv() {
        int selectedRow = centerTable.getSelectedRow();
        if (selectedRow < 0) {
            JOptionPane.showMessageDialog(this, "Najpierw wybierz salon do którego chcesz zaimportować pojazdy.", "Brak wyboru", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String name = (String) centerTableModel.getValueAt(selectedRow, 0);
        CarShowroom showroom = container.getShowrooms().get(name);

        JFileChooser fileChooser = new JFileChooser();
        int result = fileChooser.showOpenDialog(this);

        if (result == JFileChooser.APPROVE_OPTION) {
            String path = fileChooser.getSelectedFile().getAbsolutePath();
            try {
                java.util.List<Vehicle> imported = CsvUtil.importVehicles(path);
                for (Vehicle v : imported) {
                    try {
                        showroom.addProduct(v);
                    } catch (ShowroomCapacityExceededException e) {
                        JOptionPane.showMessageDialog(this, "Przekroczono pojemność salonu podczas importu: " + v.getBrand() + " " + v.getModel());
                        break;
                    }
                }
                showroomService.update(showroom);
                vehicleTableModel.setVehicles(showroom, centerTableModel);
                centerTableModel.fireTableDataChanged();
                JOptionPane.showMessageDialog(this, "Import zakończony z pliku:\n" + path);
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this, "Błąd podczas importu: " + e.getMessage(), "Błąd", JOptionPane.ERROR_MESSAGE);
            }
        }

    }
    public ShowroomTableModel getShowroomTableModel() {
        return centerTableModel;
    }

}
