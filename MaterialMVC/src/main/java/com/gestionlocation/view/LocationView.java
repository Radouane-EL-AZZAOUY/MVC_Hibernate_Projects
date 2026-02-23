package com.gestionlocation.view;

import com.gestionlocation.controller.ClientController;
import com.gestionlocation.controller.LocationController;
import com.gestionlocation.controller.MaterielController;
import com.gestionlocation.dto.ClientDTO;
import com.gestionlocation.dto.LocationDTO;
import com.gestionlocation.dto.MaterielDTO;
import com.gestionlocation.exception.BusinessException;
import com.gestionlocation.exception.NotFoundException;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;

public class LocationView extends JPanel {

    private static final int PADDING = 14;

    private final LocationController locationController = new LocationController();
    private final ClientController clientController = new ClientController();
    private final MaterielController materielController = new MaterielController();

    private final JTable tableEnCours;
    private final DefaultTableModel tableModelEnCours;
    private final JTable tableRetards;
    private final DefaultTableModel tableModelRetards;
    private final JTable tableHistorique;
    private final DefaultTableModel tableModelHistorique;
    private final JComboBox<ClientDTO> comboClient;
    private final JComboBox<MaterielDTO> comboMateriel;
    private final JTextField tfDateLocation, tfDateRetourPrevue;
    private final JButton btnCreerLocation, btnEnregistrerRetour;
    private Integer selectedLocationId;

    public LocationView() {
        setLayout(new BorderLayout(10, 10));

        String[] colEnCours = { "Id", "Client", "Matériel", "Date location", "Retour prévu", "Statut" };
        tableModelEnCours = new DefaultTableModel(colEnCours, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        tableEnCours = new JTable(tableModelEnCours);
        tableEnCours.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tableEnCours.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && tableEnCours.getSelectedRow() >= 0) {
                selectedLocationId = (Integer) tableEnCours.getValueAt(tableEnCours.getSelectedRow(), 0);
            }
        });

        String[] colRetards = { "Id", "Client", "Matériel", "Date location", "Retour prévu", "Statut" };
        tableModelRetards = new DefaultTableModel(colRetards, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        tableRetards = new JTable(tableModelRetards);

        String[] colHistorique = { "Id", "Client", "Matériel", "Date location", "Retour prévu", "Retour réel", "Statut" };
        tableModelHistorique = new DefaultTableModel(colHistorique, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        tableHistorique = new JTable(tableModelHistorique);

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Locations en cours", new JScrollPane(tableEnCours));
        tabs.addTab("Retards", new JScrollPane(tableRetards));
        tabs.addTab("Historique", new JScrollPane(tableHistorique));

        JPanel formLocation = new JPanel(new GridBagLayout());
        GridBagConstraints gbcL = new GridBagConstraints();
        gbcL.anchor = GridBagConstraints.WEST;
        gbcL.insets = new Insets(3, 0, 3, 8);
        gbcL.weighty = 0;
        GridBagConstraints gbcF = new GridBagConstraints();
        gbcF.gridx = 1;
        gbcF.fill = GridBagConstraints.HORIZONTAL;
        gbcF.weightx = 1;
        gbcF.insets = new Insets(3, 0, 3, 0);
        gbcF.weighty = 0;
        int row = 0;
        comboClient = new JComboBox<>();
        comboClient.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean isSelected, boolean cellHasFocus) {
                Component c = super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                setText(value instanceof ClientDTO ? value.toString() : (value != null ? value.toString() : ""));
                return c;
            }
        });
        gbcL.gridy = row;
        formLocation.add(new JLabel("Client :"), gbcL);
        gbcF.gridy = row++;
        formLocation.add(comboClient, gbcF);
        gbcL.gridy = row;
        formLocation.add(new JLabel("Matériel :"), gbcL);
        comboMateriel = new JComboBox<>();
        comboMateriel.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean isSelected, boolean cellHasFocus) {
                Component c = super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                setText(value instanceof MaterielDTO ? value.toString() : (value != null ? value.toString() : ""));
                return c;
            }
        });
        gbcF.gridy = row++;
        formLocation.add(comboMateriel, gbcF);
        gbcL.gridy = row;
        formLocation.add(new JLabel("Date location (yyyy-MM-dd) :"), gbcL);
        tfDateLocation = new JTextField(10);
        gbcF.gridy = row++;
        formLocation.add(tfDateLocation, gbcF);
        gbcL.gridy = row;
        formLocation.add(new JLabel("Date retour prévue (yyyy-MM-dd) :"), gbcL);
        tfDateRetourPrevue = new JTextField(10);
        gbcF.gridy = row++;
        formLocation.add(tfDateRetourPrevue, gbcF);
        btnCreerLocation = new JButton("Effectuer la location");
        gbcL.gridy = row;
        gbcL.gridwidth = 2;
        formLocation.add(btnCreerLocation, gbcL);

        JPanel north = new JPanel(new BorderLayout(5, 5));
        north.add(new JLabel("Nouvelle location", SwingConstants.CENTER), BorderLayout.NORTH);
        north.add(formLocation, BorderLayout.CENTER);

        JPanel south = new JPanel(new FlowLayout(FlowLayout.LEFT));
        btnEnregistrerRetour = new JButton("Enregistrer le retour (location sélectionnée)");
        south.add(btnEnregistrerRetour);

        add(north, BorderLayout.NORTH);
        add(tabs, BorderLayout.CENTER);
        add(south, BorderLayout.SOUTH);
        setBorder(new EmptyBorder(PADDING, PADDING, PADDING, PADDING));

        btnCreerLocation.addActionListener(e -> doCreerLocation());
        btnEnregistrerRetour.addActionListener(e -> doEnregistrerRetour());

        refresh();
    }

    public void refresh() {
        loadCombos();
        loadTables();
        selectedLocationId = null;
    }

    private void loadCombos() {
        List<ClientDTO> clients = clientController.getAllClients();
        comboClient.removeAllItems();
        for (ClientDTO c : clients) {
            comboClient.addItem(c);
        }
        List<MaterielDTO> materiels = materielController.getAllMateriel();
        comboMateriel.removeAllItems();
        for (MaterielDTO m : materiels) {
            comboMateriel.addItem(m);
        }
        tfDateLocation.setText(LocalDate.now().toString());
        tfDateRetourPrevue.setText(LocalDate.now().plusDays(7).toString());
    }

    private void loadTables() {
        tableModelEnCours.setRowCount(0);
        List<LocationDTO> enCours = locationController.getLocationsEnCours();
        for (LocationDTO dto : enCours) {
            tableModelEnCours.addRow(new Object[]{
                    dto.getIdLocation(),
                    dto.getNomClient() != null ? dto.getNomClient() : "-",
                    dto.getNomMateriel() != null ? dto.getNomMateriel() : "-",
                    dto.getDateLocation(),
                    dto.getDateRetourPrevue(),
                    dto.getStatut()
            });
        }
        tableModelRetards.setRowCount(0);
        List<LocationDTO> retards = locationController.getLocationsEnRetard();
        for (LocationDTO dto : retards) {
            tableModelRetards.addRow(new Object[]{
                    dto.getIdLocation(),
                    dto.getNomClient() != null ? dto.getNomClient() : "-",
                    dto.getNomMateriel() != null ? dto.getNomMateriel() : "-",
                    dto.getDateLocation(),
                    dto.getDateRetourPrevue(),
                    dto.getStatut()
            });
        }
        
        tableModelHistorique.setRowCount(0);
        List<LocationDTO> toutes = locationController.getAllLocations();
        for (LocationDTO dto : toutes) {
            tableModelHistorique.addRow(new Object[]{
                    dto.getIdLocation(),
                    dto.getNomClient() != null ? dto.getNomClient() : "-",
                    dto.getNomMateriel() != null ? dto.getNomMateriel() : "-",
                    dto.getDateLocation(),
                    dto.getDateRetourPrevue(),
                    dto.getDateRetourReelle() != null ? dto.getDateRetourReelle() : "-",
                    dto.getStatut()
            });
        }
    }

    private void doCreerLocation() {
        ClientDTO client = (ClientDTO) comboClient.getSelectedItem();
        MaterielDTO materiel = (MaterielDTO) comboMateriel.getSelectedItem();
        if (client == null || materiel == null) {
            JOptionPane.showMessageDialog(this, "Sélectionnez un client et un matériel.");
            return;
        }
        LocalDate dateLoc;
        LocalDate dateRetour;
        try {
            dateLoc = LocalDate.parse(tfDateLocation.getText().trim());
            dateRetour = LocalDate.parse(tfDateRetourPrevue.getText().trim());
        } catch (DateTimeParseException e) {
            JOptionPane.showMessageDialog(this, "Format de date invalide (utilisez yyyy-MM-dd).", "Erreur", JOptionPane.ERROR_MESSAGE);
            return;
        }
        try {
            locationController.creerLocation(client.getIdClient(), materiel.getIdMateriel(), dateLoc, dateRetour);
            JOptionPane.showMessageDialog(this, "Location enregistrée.");
            refresh();
        } catch (NotFoundException | BusinessException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Erreur", JOptionPane.ERROR_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Erreur", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void doEnregistrerRetour() {
        if (selectedLocationId == null) {
            JOptionPane.showMessageDialog(this, "Sélectionnez une location en cours dans le tableau.");
            return;
        }
        try {
            locationController.enregistrerRetour(selectedLocationId, LocalDate.now());
            JOptionPane.showMessageDialog(this, "Retour enregistré.");
            refresh();
        } catch (NotFoundException | BusinessException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Erreur", JOptionPane.ERROR_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Erreur", JOptionPane.ERROR_MESSAGE);
        }
    }
}
