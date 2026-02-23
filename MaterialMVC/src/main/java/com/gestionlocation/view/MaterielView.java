package com.gestionlocation.view;

import com.gestionlocation.controller.MaterielController;
import com.gestionlocation.dto.MaterielDTO;
import com.gestionlocation.exception.NotFoundException;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class MaterielView extends JPanel {

    private static final int PADDING = 14;

    private final MaterielController controller = new MaterielController();
    private final JTable table;
    private final DefaultTableModel tableModel;
    private final JTextField tfNom, tfCategorie, tfQuantite, tfSearch;
    private final JComboBox<String> comboEtat;
    private final JButton btnAdd, btnUpdate, btnDelete, btnSearch;
    private Integer selectedId;

    public MaterielView() {
        setLayout(new BorderLayout(10, 10));

        // Créer les champs du formulaire avant le listener de la table
        tfNom = new JTextField(20);
        tfCategorie = new JTextField(20);
        tfQuantite = new JTextField(10);
        comboEtat = new JComboBox<>(new String[] { "Disponible", "Loué", "Maintenance" });
        tfSearch = new JTextField(20);
        btnAdd = new JButton("Ajouter");
        btnUpdate = new JButton("Modifier");
        btnDelete = new JButton("Supprimer");
        btnSearch = new JButton("Rechercher");

        String[] columns = { "Id", "Nom", "Catégorie", "Qté dispo", "État" };
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        table = new JTable(tableModel);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && table.getSelectedRow() >= 0) {
                int row = table.getSelectedRow();
                selectedId = (Integer) table.getValueAt(row, 0);
                tfNom.setText((String) table.getValueAt(row, 1));
                tfCategorie.setText((String) table.getValueAt(row, 2));
                tfQuantite.setText(String.valueOf(table.getValueAt(row, 3)));
                comboEtat.setSelectedItem(table.getValueAt(row, 4));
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
        form.add(new JLabel("Catégorie :"), gbcL);
        gbcF.gridy = row++;
        form.add(tfCategorie, gbcF);
        gbcL.gridy = row;
        form.add(new JLabel("Quantité disponible :"), gbcL);
        gbcF.gridy = row++;
        form.add(tfQuantite, gbcF);
        gbcL.gridy = row;
        form.add(new JLabel("État :"), gbcL);
        gbcF.gridy = row++;
        form.add(comboEtat, gbcF);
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
        loadTable(controller.getAllMateriel());
        clearForm();
    }

    private void loadTable(List<MaterielDTO> list) {
        tableModel.setRowCount(0);
        for (MaterielDTO dto : list) {
            tableModel.addRow(new Object[]{
                    dto.getIdMateriel(),
                    dto.getNom(),
                    dto.getCategorie(),
                    dto.getQuantiteDisponible(),
                    dto.getEtat()
            });
        }
    }

    private void clearForm() {
        selectedId = null;
        tfNom.setText("");
        tfCategorie.setText("");
        tfQuantite.setText("0");
        comboEtat.setSelectedItem("Disponible");
    }

    private void doSearch() {
        loadTable(controller.searchMateriel(tfSearch.getText()));
    }

    private void doAdd() {
        MaterielDTO dto = new MaterielDTO();
        dto.setNom(tfNom.getText());
        dto.setCategorie(tfCategorie.getText());
        try {
            dto.setQuantiteDisponible(Integer.parseInt(tfQuantite.getText().trim()));
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Quantité invalide.");
            return;
        }
        dto.setEtat((String) comboEtat.getSelectedItem());
        try {
            controller.addMateriel(dto);
            JOptionPane.showMessageDialog(this, "Matériel ajouté.");
            refresh();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Erreur", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void doUpdate() {
        if (selectedId == null) {
            JOptionPane.showMessageDialog(this, "Sélectionnez un matériel à modifier.");
            return;
        }
        MaterielDTO dto = new MaterielDTO();
        dto.setIdMateriel(selectedId);
        dto.setNom(tfNom.getText());
        dto.setCategorie(tfCategorie.getText());
        try {
            dto.setQuantiteDisponible(Integer.parseInt(tfQuantite.getText().trim()));
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Quantité invalide.");
            return;
        }
        dto.setEtat((String) comboEtat.getSelectedItem());
        try {
            controller.updateMateriel(dto);
            JOptionPane.showMessageDialog(this, "Matériel mis à jour.");
            refresh();
        } catch (NotFoundException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Erreur", JOptionPane.ERROR_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Erreur", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void doDelete() {
        if (selectedId == null) {
            JOptionPane.showMessageDialog(this, "Sélectionnez un matériel à supprimer.");
            return;
        }
        if (JOptionPane.showConfirmDialog(this, "Supprimer ce matériel ?", "Confirmation", JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            controller.deleteMateriel(selectedId);
            JOptionPane.showMessageDialog(this, "Matériel supprimé.");
            refresh();
        } catch (NotFoundException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Erreur", JOptionPane.ERROR_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Erreur", JOptionPane.ERROR_MESSAGE);
        }
    }
}
