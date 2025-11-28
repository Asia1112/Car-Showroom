package pl.showroom.gui;

import javax.swing.*;
import java.awt.*;

public class LoginPanel extends JPanel {
    public LoginPanel(MainApp app) {
        setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);

        JLabel titleLabel = new JLabel("Wybierz tryb pracy:");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 20));

        JButton adminButton = new JButton("Admin");
        JButton clientButton = new JButton("Klient");

        // Akcje przycisków
        adminButton.addActionListener(e -> app.showPanel("admin"));
        clientButton.addActionListener(e -> app.showPanel("client"));

        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        add(titleLabel, gbc);

        gbc.gridwidth = 1;
        gbc.gridy = 1;
        add(adminButton, gbc);

        gbc.gridx = 1;
        add(clientButton, gbc);
    }
}
