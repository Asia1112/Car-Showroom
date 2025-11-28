package pl.showroom.gui;

import pl.showroom.model.CarShowroom;
import pl.showroom.model.Rating;
import pl.showroom.service.CarShowroomService;
import pl.showroom.service.RatingService;

import javax.swing.*;
import java.awt.*;
import java.util.List;

public class RatingPanel extends JPanel {
    private final JComboBox<CarShowroom> showroomCombo;
    private final JSlider ratingSlider;
    private final JTextArea descriptionArea;
    private final JButton submitButton;
    private final MainApp app;

    private final RatingService ratingService;
    private final CarShowroomService showroomService;

    private CarShowroom currentShowroom;

    public RatingPanel(MainApp app, CarShowroomService showroomService, RatingService ratingService) {
        this.app = app;
        this.ratingService = ratingService;
        this.showroomService = showroomService;

        setLayout(new BorderLayout());

        // Góra - wybór salonu + labelka
        List<CarShowroom> showrooms = showroomService.getAll();
        showroomCombo = new JComboBox<>(showrooms.toArray(new CarShowroom[0]));


        JPanel topPanel = new JPanel(new GridLayout(3, 1));
        topPanel.add(new JLabel("Wybierz salon:"));
        topPanel.add(showroomCombo);

        add(topPanel, BorderLayout.NORTH);

        // Centrum - ocena i opis
        JPanel centerPanel = new JPanel(new GridLayout(4, 1));
        ratingSlider = new JSlider(0, 5, 3);
        ratingSlider.setMajorTickSpacing(1);
        ratingSlider.setPaintTicks(true);
        ratingSlider.setPaintLabels(true);
        centerPanel.add(new JLabel("Ocena (0-5):"));
        centerPanel.add(ratingSlider);

        descriptionArea = new JTextArea(3, 30);
        descriptionArea.setLineWrap(true);
        descriptionArea.setWrapStyleWord(true);
        centerPanel.add(new JLabel("Opis oceny:"));
        centerPanel.add(new JScrollPane(descriptionArea));

        add(centerPanel, BorderLayout.CENTER);

        // Dół - przycisk
        submitButton = new JButton("Dodaj ocenę");
        submitButton.addActionListener(e -> submitRating());
        add(submitButton, BorderLayout.SOUTH);
    }

    public void setShowroom(CarShowroom showroom) {
        this.currentShowroom = showroom;
        //salonLabel.setText("Ocena dla: " + showroom.getName());
        showroomCombo.setSelectedItem(showroom);
    }

    private void submitRating() {
        CarShowroom showroom = (CarShowroom) showroomCombo.getSelectedItem();
        int ratingValue = ratingSlider.getValue();
        String description = descriptionArea.getText().trim();

        if (showroom == null) {
            JOptionPane.showMessageDialog(this, "Wybierz salon.", "Błąd", JOptionPane.ERROR_MESSAGE);
            return;
        }

        Rating rating = new Rating(ratingValue, showroom, description.isEmpty() ? null : description);
        ratingService.save(rating);
        app.getAdminPanel().getShowroomTableModel().loadRatings(ratingService);
        app.getAdminPanel().getShowroomTableModel().fireTableDataChanged();
        app.getClientPanel().refreshData();

        JOptionPane.showMessageDialog(this, "Ocena dodana!", "Sukces", JOptionPane.INFORMATION_MESSAGE);

        descriptionArea.setText("");
        ratingSlider.setValue(3);


        // ⏪ Przejście do panelu klienta
        app.showPanel("client");
    }

}
