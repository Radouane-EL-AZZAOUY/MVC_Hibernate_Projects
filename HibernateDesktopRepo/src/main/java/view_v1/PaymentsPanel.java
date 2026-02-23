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

import controller.PaiementController;
import dto.PaiementDTO;

public class PaymentsPanel extends JPanel {

	private static final long serialVersionUID = 1L;
	private JTable table;
	private DefaultTableModel model;
	private JTextField searchField;
	private List<PaiementDTO> fullList = new ArrayList<>();
	private final PaiementController controller = new PaiementController();
	private static final String[] COLUMNS = { "Id", "N° Commande", "Montant", "Date" };
	private static final SimpleDateFormat SDF = new SimpleDateFormat("yyyy-MM-dd");

	public PaymentsPanel() {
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
		btnAdd.addActionListener(e -> addPayment());
		JButton btnDelete = new JButton("Supprimer");
		btnDelete.addActionListener(e -> deletePayment());
		buttons.add(btnRefresh);
		buttons.add(btnAdd);
		buttons.add(btnDelete);
		north.add(buttons, BorderLayout.CENTER);
		add(north, BorderLayout.NORTH);

		loadTable();
	}

	private void loadTable() {
		fullList = controller.getAllPaiements();
		applyFilter();
	}

	private void applyFilter() {
		String q = searchField != null ? searchField.getText().trim().toLowerCase() : "";
		model.setRowCount(0);
		for (PaiementDTO dto : fullList) {
			String dateStr = dto.getDatePaiement() != null ? SDF.format(dto.getDatePaiement()) : "";
			if (q.isEmpty()
					|| String.valueOf(dto.getIdp()).contains(q)
					|| String.valueOf(dto.getIdcmd()).contains(q)
					|| String.format("%.2f", dto.getMontant()).contains(q)
					|| dateStr.toLowerCase().contains(q)) {
				model.addRow(new Object[] {
						dto.getIdp(),
						dto.getIdcmd(),
						String.format("%.2f", dto.getMontant()),
						dateStr
				});
			}
		}
	}

	private void addPayment() {
		java.awt.Window win = javax.swing.SwingUtilities.getWindowAncestor(this);
		PaymentDialog dlg = new PaymentDialog(win, controller);
		dlg.setVisible(true);
		if (dlg.isOk()) {
			loadTable();
		}
	}

	private void deletePayment() {
		int row = table.getSelectedRow();
		if (row < 0) {
			JOptionPane.showMessageDialog(this, "Sélectionnez un paiement.", "Attention", JOptionPane.WARNING_MESSAGE);
			return;
		}
		int id = (Integer) model.getValueAt(row, 0);
		if (JOptionPane.showConfirmDialog(this, "Supprimer ce paiement ?", "Confirmer", JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION)
			return;
		controller.deletePaiement(id);
		JOptionPane.showMessageDialog(this, "Paiement supprimé.", "Succès", JOptionPane.INFORMATION_MESSAGE);
		loadTable();
	}
}
