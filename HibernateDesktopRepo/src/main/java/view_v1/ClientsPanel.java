package view_v1;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.util.ArrayList;
import java.util.List;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;

import controller.ClientController;
import dto.ClientDTO;
import exception.ClientNotFoundException;

public class ClientsPanel extends JPanel {

	private static final long serialVersionUID = 1L;
	private JTable table;
	private DefaultTableModel model;
	private JTextField searchField;
	private List<ClientDTO> fullList = new ArrayList<>();
	private final ClientController controller = new ClientController();
	private static final String[] COLUMNS = { "Id", "Nom", "Capital", "Adresse" };

	public ClientsPanel() {
		setLayout(new BorderLayout());
		model = new DefaultTableModel(COLUMNS, 0) {
			@Override
			public boolean isCellEditable(int row, int column) {
				return false;
			}
		};
		table = new JTable(model);
		table.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);
		add(new JScrollPane(table), BorderLayout.CENTER);

		JPanel north = new JPanel(new BorderLayout());
		JPanel searchRow = new JPanel(new FlowLayout(FlowLayout.LEFT));
		searchRow.add(new JLabel("Rechercher :"));
		searchField = new JTextField(20);
		searchField.getDocument().addDocumentListener(new DocumentListener() {
			@Override
			public void insertUpdate(DocumentEvent e) { applyFilter(); }
			@Override
			public void removeUpdate(DocumentEvent e) { applyFilter(); }
			@Override
			public void changedUpdate(DocumentEvent e) { applyFilter(); }
		});
		searchRow.add(searchField);
		north.add(searchRow, BorderLayout.NORTH);

		JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT));
		JButton btnRefresh = new JButton("Actualiser");
		btnRefresh.addActionListener(e -> loadTable());
		JButton btnAdd = new JButton("Ajouter");
		btnAdd.addActionListener(e -> addClient());
		JButton btnEdit = new JButton("Modifier");
		btnEdit.addActionListener(e -> editClient());
		JButton btnDelete = new JButton("Supprimer");
		btnDelete.addActionListener(e -> deleteClient());
		buttons.add(btnRefresh);
		buttons.add(btnAdd);
		buttons.add(btnEdit);
		buttons.add(btnDelete);
		north.add(buttons, BorderLayout.CENTER);
		add(north, BorderLayout.NORTH);

		loadTable();
	}

	private void loadTable() {
		fullList = controller.getListClients();
		applyFilter();
	}

	private void applyFilter() {
		String q = searchField != null ? searchField.getText().trim().toLowerCase() : "";
		model.setRowCount(0);
		for (ClientDTO dto : fullList) {
			if (q.isEmpty()
					|| String.valueOf(dto.getId()).contains(q)
					|| (dto.getNom() != null && dto.getNom().toLowerCase().contains(q))
					|| (dto.getAdresse() != null && dto.getAdresse().toLowerCase().contains(q))
					|| String.valueOf(dto.getCapital()).contains(q)) {
				model.addRow(new Object[] {
						dto.getId(),
						dto.getNom(),
						dto.getCapital(),
						dto.getAdresse()
				});
			}
		}
	}

	private void addClient() {
		java.awt.Window win = javax.swing.SwingUtilities.getWindowAncestor(this);
		ClientDialog dlg = new ClientDialog(win, "Nouveau client", null);
		dlg.setVisible(true);
		if (dlg.isOk()) {
			ClientDTO dto = dlg.getClientDTO();
			controller.ajouterClient(dto);
			JOptionPane.showMessageDialog(this, "Client ajouté.", "Succès", JOptionPane.INFORMATION_MESSAGE);
			loadTable();
		}
	}

	private void editClient() {
		int row = table.getSelectedRow();
		if (row < 0) {
			JOptionPane.showMessageDialog(this, "Sélectionnez un client.", "Attention", JOptionPane.WARNING_MESSAGE);
			return;
		}
		int id = (Integer) model.getValueAt(row, 0);
		try {
			ClientDTO dto = controller.getClientDTO(id);
			java.awt.Window win = javax.swing.SwingUtilities.getWindowAncestor(this);
			ClientDialog dlg = new ClientDialog(win, "Modifier client", dto);
			dlg.setVisible(true);
			if (dlg.isOk()) {
				controller.modifierClient(dlg.getClientDTO(), id);
				JOptionPane.showMessageDialog(this, "Client modifié.", "Succès", JOptionPane.INFORMATION_MESSAGE);
				loadTable();
			}
		} catch (ClientNotFoundException e) {
			JOptionPane.showMessageDialog(this, e.getMessage(), "Erreur", JOptionPane.ERROR_MESSAGE);
		}
	}

	private void deleteClient() {
		int row = table.getSelectedRow();
		if (row < 0) {
			JOptionPane.showMessageDialog(this, "Sélectionnez un client.", "Attention", JOptionPane.WARNING_MESSAGE);
			return;
		}
		int id = (Integer) model.getValueAt(row, 0);
		if (JOptionPane.showConfirmDialog(this, "Supprimer ce client ?", "Confirmer", JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION)
			return;
		boolean ok = controller.supprimerClient(id);
		if (ok) {
			JOptionPane.showMessageDialog(this, "Client supprimé.", "Succès", JOptionPane.INFORMATION_MESSAGE);
			loadTable();
		} else {
			JOptionPane.showMessageDialog(this, "Impossible de supprimer (client a des commandes).", "Erreur", JOptionPane.ERROR_MESSAGE);
		}
	}
}
