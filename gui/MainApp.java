package pl.showroom.gui;

import pl.showroom.model.CarShowroom;
import pl.showroom.model.CarShowroomContainer;
import pl.showroom.utils.HibernateUtil;
import pl.showroom.service.*;

import javax.swing.*;
import java.awt.*;
import java.util.List;

public class MainApp {

    private JFrame frame;
    private CardLayout cardLayout;
    private JPanel mainPanel;

    private final CarShowroomContainer showroomContainer;
    private final VehicleService vehicleService = new VehicleService();
    private CarShowroomService showroomService;
    private RatingService ratingService;
    private ClientPanel clientPanel;
    private AdminPanel adminPanel;
    private ShowroomTableModel sharedTableModel;
    public MainApp() {
        showroomContainer = new CarShowroomContainer();
        showroomService = new CarShowroomService(HibernateUtil.getSessionFactory());
        ratingService = new RatingService();
        System.out.println(">>> ZAŁADOWANE ENCJE:");
        HibernateUtil.getSessionFactory().getMetamodel().getEntities()
                .forEach(entity -> System.out.println(" - " + entity.getName()));

        // 👇 (dodatkowo testowa próba zapytania HQL — może rzucić wyjątek jeśli coś nie działa)
        try (var session = HibernateUtil.getSessionFactory().openSession()) {
            var testList = session.createQuery("from CarShowroom", CarShowroom.class).list();
            System.out.println(">>> Z bazy odczytano " + testList.size() + " salonów.");
        } catch (Exception e) {
            e.printStackTrace();
        }

        // Wczytaj salony z bazy danych
        List<CarShowroom> showrooms = showroomService.getAll();
        if (showrooms.isEmpty()) {
            // Jeśli baza jest pusta – wygeneruj dane i zapisz do bazy
            DataGenerator.getInstance().generate(showroomContainer);
            for (CarShowroom s : showroomContainer.getShowrooms().values()) {
                showroomService.save(s);
            }
        } else {
            // Jeśli są salony w bazie – załaduj je do kontenera
            for (CarShowroom s : showrooms) {
                showroomContainer.getShowrooms().put(s.getName(), s);
            }
        }

        sharedTableModel = new ShowroomTableModel(showroomContainer);
        sharedTableModel.loadRatings(ratingService);
        // GUI
        frame = new JFrame("Car Showroom App");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(900, 600);

        cardLayout = new CardLayout();
        mainPanel = new JPanel(cardLayout);

        LoginPanel loginPanel = new LoginPanel(this);
        adminPanel = new AdminPanel(this, showroomContainer, showroomService, sharedTableModel);
        clientPanel = new ClientPanel(this, showroomContainer, showroomService, sharedTableModel);
        RatingPanel ratingPanel = new RatingPanel(this, showroomService, ratingService);

        mainPanel.add(ratingPanel, "rating");
        mainPanel.add(loginPanel, "login");
        mainPanel.add(adminPanel, "admin");
        mainPanel.add(clientPanel, "client");

        frame.setContentPane(mainPanel);
        frame.setVisible(true);
        showPanel("login");
    }

    public void showPanel(String name) {
        cardLayout.show(mainPanel, name);
    }

    public ClientPanel getClientPanel() {
        return clientPanel;
    }

    public AdminPanel getAdminPanel() {
        return adminPanel;
    }
    public void reloadShowroomsFromDatabase() {
        showroomContainer.getShowrooms().clear();
        for (CarShowroom s : showroomService.getAll()) {
            showroomContainer.getShowrooms().put(s.getName(), s);
        }
        sharedTableModel.updateShowroomOrder();
        sharedTableModel.loadRatings(ratingService);
        sharedTableModel.fireTableDataChanged();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(MainApp::new);
    }




}
