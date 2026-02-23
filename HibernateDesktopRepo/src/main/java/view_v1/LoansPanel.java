package view_v1;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.text.SimpleDateFormat;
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
import controller.PretController;
import dto.PretDTO;

public class LoansPanel extends JPanel {

	private static final long serialVersionUID = 1L;
	private JTable table;
	private DefaultTableModel model;
	private JTextField searchField;
	private List<Object[]> fullRows = new ArrayList<>();
	private final PretController controller = new PretController();
	private final ClientController clientController = new ClientController();
	private static final String[] COLUMNS = { "Id", "Client", "Montant", "Date", "Remboursé" };
	private static final SimpleDateFormat SDF = new SimpleDateFormat("yyyy-MM-dd");

	public LoansPanel() {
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
		btnAdd.addActionListener(e -> addLoan());
		JButton btnEdit = new JButton("Marquer remboursé");
		btnEdit.addActionListener(e -> markRepaid());
		JButton btnDelete = new JButton("Supprimer");
		btnDelete.addActionListener(e -> deleteLoan());
		buttons.add(btnRefresh);
		buttons.add(btnAdd);
		buttons.add(btnEdit);
		buttons.add(btnDelete);
		north.add(buttons, BorderLayout.CENTER);
		add(north, BorderLayout.NORTH);

		loadTable();
	}

	private void loadTable() {
		fullRows.clear();
		List<PretDTO> list = controller.getAllPrets();
		for (PretDTO dto : list) {
			String clientName = "";
			try {
				clientName = clientController.getClientDTO(dto.getIdClient()).getNom();
			} catch (Exception ignored) {}
			String dateStr = dto.getDatePret() != null ? SDF.format(dto.getDatePret()) : "";
			String rembourse = dto.isRembourse() ? "Oui" : "Non";
			fullRows.add(new Object[] {
					dto.getIdpret(),
					clientName,
					String.format("%.2f", dto.getMontant()),
					dateStr,
					rembourse
			});
		}
		applyFilter();
	}

	private void applyFilter() {
		String q = searchField != null ? searchField.getText().trim().toLowerCase() : "";
		model.setRowCount(0);
		for (Object[] row : fullRows) {
			boolean match = q.isEmpty();
			if (!match) {
				for (Object cell : row) {
					if (cell != null && String.valueOf(cell).toLowerCase().contains(q)) {
						match = true;
						break;
					}
				}
			}
			if (match) {
				model.addRow(row);
			}
		}
	}

	private void addLoan() {
		java.awt.Window win = javax.swing.SwingUtilities.getWindowAncestor(this);
		LoanDialog dlg = new LoanDialog(win, "Nouveau prêt", null, clientController);
		dlg.setVisible(true);
		if (dlg.isOk()) {
			try {
				controller.addPret(dlg.getPretDTO());
				JOptionPane.showMessageDialog(this, "Prêt enregistré.", "Succès", JOptionPane.INFORMATION_MESSAGE);
				loadTable();
			} catch (Exception ex) {
				JOptionPane.showMessageDialog(this, ex.getMessage(), "Erreur", JOptionPane.ERROR_MESSAGE);
			}
		}
	}

	private void markRepaid() {
		int row = table.getSelectedRow();
		if (row < 0) {
			JOptionPane.showMessageDialog(this, "Sélectionnez un prêt.", "Attention", JOptionPane.WARNING_MESSAGE);
			return;
		}
		int id = (Integer) model.getValueAt(row, 0);
		PretDTO dto = controller.getPretById(id);
		if (dto == null) return;
		dto.setRembourse(true);
		controller.updatePret(dto, id);
		JOptionPane.showMessageDialog(this, "Prêt marqué remboursé.", "Succès", JOptionPane.INFORMATION_MESSAGE);
		loadTable();
	}

	private void deleteLoan() {
		int row = table.getSelectedRow();
		if (row < 0) {
			JOptionPane.showMessageDialog(this, "Sélectionnez un prêt.", "Attention", JOptionPane.WARNING_MESSAGE);
			return;
		}
		int id = (Integer) model.getValueAt(row, 0);
		if (JOptionPane.showConfirmDialog(this, "Supprimer ce prêt ?", "Confirmer", JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION)
			return;
		controller.deletePret(id);
		JOptionPane.showMessageDialog(this, "Prêt supprimé.", "Succès", JOptionPane.INFORMATION_MESSAGE);
		loadTable();
	}
}
