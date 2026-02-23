package com.gestionlocation.view;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class MainFrame extends JFrame {

    private static final int PADDING = 16;

    private final ClientView clientView;
    private final MaterielView materielView;
    private final LocationView locationView;
    private final JTabbedPane tabbedPane;

    public MainFrame() {
        setTitle("Gestion Location Matériel Informatique");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(900, 600);
        setLocationRelativeTo(null);

        clientView = new ClientView();
        materielView = new MaterielView();
        locationView = new LocationView();

        tabbedPane = new JTabbedPane();
        tabbedPane.setBorder(new EmptyBorder(PADDING, PADDING, PADDING, PADDING));
        tabbedPane.addTab("Clients", clientView);
        tabbedPane.addTab("Matériel", materielView);
        tabbedPane.addTab("Locations", locationView);
        tabbedPane.addChangeListener(e -> {
            int i = tabbedPane.getSelectedIndex();
            if (i == 0) clientView.refresh();
            else if (i == 1) materielView.refresh();
            else if (i == 2) locationView.refresh();
        });

        add(tabbedPane, BorderLayout.CENTER);
    }
}
