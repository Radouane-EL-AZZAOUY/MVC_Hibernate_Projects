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

import controller.CommandeController;
import dto.CommandeDTO;

public class OrdersPanel extends JPanel {

	private static final long serialVersionUID = 1L;
	private JTable table;
	private DefaultTableModel model;
	private JTextField searchField;
	private List<CommandeDTO> fullList = new ArrayList<>();
	private final CommandeController controller = new CommandeController();
	private static final String[] COLUMNS = { "N° Cde", "Date", "Client", "Total" };
	private static final SimpleDateFormat SDF = new SimpleDateFormat("yyyy-MM-dd");

	public OrdersPanel() {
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
		JButton btnView = new JButton("Voir détail");
		btnView.addActionListener(e -> viewOrderDetail());
		JButton btnNewOrder = new JButton("Nouvelle commande");
		btnNewOrder.addActionListener(e -> openNewOrderForm());
		buttons.add(btnRefresh);
		buttons.add(btnView);
		buttons.add(btnNewOrder);
		north.add(buttons, BorderLayout.CENTER);
		add(north, BorderLayout.NORTH);

		loadTable();
	}

	private void loadTable() {
		fullList = controller.getAllCommandes();
		applyFilter();
	}

	private void applyFilter() {
		String q = searchField != null ? searchField.getText().trim().toLowerCase() : "";
		model.setRowCount(0);
		for (CommandeDTO dto : fullList) {
			String dateStr = dto.getDatecmd() != null ? SDF.format(dto.getDatecmd()) : "";
			String clientName = dto.getClient() != null ? dto.getClient().getNom() : "";
			if (q.isEmpty()
					|| String.valueOf(dto.getIdcmd()).contains(q)
					|| dateStr.toLowerCase().contains(q)
					|| (clientName != null && clientName.toLowerCase().contains(q))
					|| String.format("%.2f", dto.getTotal()).contains(q)) {
				model.addRow(new Object[] {
						dto.getIdcmd(),
						dateStr,
						clientName,
						String.format("%.2f", dto.getTotal())
				});
			}
		}
	}

	private void viewOrderDetail() {
		int row = table.getSelectedRow();
		if (row < 0) {
			JOptionPane.showMessageDialog(this, "Sélectionnez une commande.", "Attention", JOptionPane.WARNING_MESSAGE);
			return;
		}
		int idcmd = (Integer) model.getValueAt(row, 0);
		CommandeDTO cmd = controller.getCommandeDTOById(idcmd);
		if (cmd == null) return;
		OrderDetailDialog dlg = new OrderDetailDialog(getTopLevelAncestor() instanceof java.awt.Window ? (java.awt.Window) getTopLevelAncestor() : null, cmd);
		dlg.setVisible(true);
	}

	private void openNewOrderForm() {
		view.Form_Commande form = new view.Form_Commande();
		form.setVisible(true);
		loadTable();
	}
}
