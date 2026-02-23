package com.gestionlocation.view;

import com.gestionlocation.controller.ClientController;
import com.gestionlocation.dto.ClientDTO;
import com.gestionlocation.exception.NotFoundException;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;


public class ClientView extends JPanel {

    private static final int PADDING = 14;

    private final ClientController controller = new ClientController();
    private final JTable table;
    private final DefaultTableModel tableModel;
    private final JTextField tfNom, tfPrenom, tfEmail, tfTelephone, tfSearch;
    private final JButton btnAdd, btnUpdate, btnDelete, btnSearch;
    private Integer selectedId;

    public ClientView() {
        setLayout(new BorderLayout(10, 10));

        tfNom = new JTextField(20);
        tfPrenom = new JTextField(20);
        tfEmail = new JTextField(20);
        tfTelephone = new JTextField(20);
        tfSearch = new JTextField(20);
        btnAdd = new JButton("Ajouter");
        btnUpdate = new JButton("Modifier");
        btnDelete = new JButton("Supprimer");
        btnSearch = new JButton("Rechercher");

        String[] columns = { "Id", "Nom", "Prénom", "Email", "Téléphone" };
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        table = new JTable(tableModel);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getTableHeader().setReorderingAllowed(false);
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && table.getSelectedRow() >= 0) {
                int row = table.getSelectedRow();
                selectedId = (Integer) table.getValueAt(row, 0);
                tfNom.setText((String) table.getValueAt(row, 1));
                tfPrenom.setText((String) table.getValueAt(row, 2));
                tfEmail.setText((String) table.getValueAt(row, 3));
                tfTelephone.setText(table.getValueAt(row, 4) != null ? table.getValueAt(row, 4).toString() : "");
            }
        });
        JScrollPane scrollPane = new JScrollPane(table);

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        top.add(new JLabel("Recherche :"));
        top.add(tfSearch);
        top.add(btnSearch);

        JPanel form = new JPanel(new GridBagLayout());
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
        gbcL.gridy = row;
        form.add(new JLabel("Nom :"), gbcL);
        gbcF.gridy = row++;
        form.add(tfNom, gbcF);
        gbcL.gridy = row;
        form.add(new JLabel("Prénom :"), gbcL);
        gbcF.gridy = row++;
        form.add(tfPrenom, gbcF);
        gbcL.gridy = row;
        form.add(new JLabel("Email :"), gbcL);
        gbcF.gridy = row++;
        form.add(tfEmail, gbcF);
        gbcL.gridy = row;
        form.add(new JLabel("Téléphone :"), gbcL);
        gbcF.gridy = row++;
        form.add(tfTelephone, gbcF);
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT));
        buttons.add(btnAdd);
        buttons.add(btnUpdate);
        buttons.add(btnDelete);
        gbcL.gridy = row;
        gbcL.gridwidth = 2;
        form.add(buttons, gbcL);

        JPanel left = new JPanel(new BorderLayout(5, 5));
        left.add(top, BorderLayout.NORTH);
        left.add(scrollPane, BorderLayout.CENTER);
        JPanel right = new JPanel(new BorderLayout(5, 5));
        right.add(new JLabel("Formulaire", SwingConstants.CENTER), BorderLayout.NORTH);
        right.add(form, BorderLayout.CENTER);

        add(left, BorderLayout.CENTER);
        add(right, BorderLayout.EAST);
        setBorder(new EmptyBorder(PADDING, PADDING, PADDING, PADDING));

        btnSearch.addActionListener(e -> doSearch());
        btnAdd.addActionListener(e -> doAdd());
        btnUpdate.addActionListener(e -> doUpdate());
        btnDelete.addActionListener(e -> doDelete());

        refresh();
    }

    public void refresh() {
        loadTable(controller.getAllClients());
        clearForm();
    }

    private void loadTable(List<ClientDTO> list) {
        tableModel.setRowCount(0);
        for (ClientDTO dto : list) {
            tableModel.addRow(new Object[]{
                    dto.getIdClient(),
                    dto.getNom(),
                    dto.getPrenom(),
                    dto.getEmail(),
                    dto.getTelephone() != null ? dto.getTelephone() : ""
            });
        }
    }

    private void clearForm() {
        selectedId = null;
        tfNom.setText("");
        tfPrenom.setText("");
        tfEmail.setText("");
        tfTelephone.setText("");
    }

    private void doSearch() {
        String kw = tfSearch.getText();
        loadTable(controller.searchClients(kw));
    }

    private void doAdd() {
        ClientDTO dto = new ClientDTO();
        dto.setNom(tfNom.getText());
        dto.setPrenom(tfPrenom.getText());
        dto.setEmail(tfEmail.getText());
        dto.setTelephone(tfTelephone.getText());
        try {
            controller.addClient(dto);
            JOptionPane.showMessageDialog(this, "Client ajouté.");
            refresh();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Erreur", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void doUpdate() {
        if (selectedId == null) {
            JOptionPane.showMessageDialog(this, "Sélectionnez un client à modifier.");
            return;
        }
        ClientDTO dto = new ClientDTO();
        dto.setIdClient(selectedId);
        dto.setNom(tfNom.getText());
        dto.setPrenom(tfPrenom.getText());
        dto.setEmail(tfEmail.getText());
        dto.setTelephone(tfTelephone.getText());
        try {
            controller.updateClient(dto);
            JOptionPane.showMessageDialog(this, "Client mis à jour.");
            refresh();
        } catch (NotFoundException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Erreur", JOptionPane.ERROR_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Erreur", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void doDelete() {
        if (selectedId == null) {
            JOptionPane.showMessageDialog(this, "Sélectionnez un client à supprimer.");
            return;
        }
        if (JOptionPane.showConfirmDialog(this, "Supprimer ce client ?", "Confirmation", JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            controller.deleteClient(selectedId);
            JOptionPane.showMessageDialog(this, "Client supprimé.");
            refresh();
        } catch (NotFoundException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Erreur", JOptionPane.ERROR_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Erreur", JOptionPane.ERROR_MESSAGE);
        }
    }
}
