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

import controller.ProduitController;
import dto.ProduitDTO;
import exception.ProduitNotFoundException;

public class ProductsPanel extends JPanel {

	private static final long serialVersionUID = 1L;
	private JTable table;
	private DefaultTableModel model;
	private JTextField searchField;
	private List<ProduitDTO> fullList = new ArrayList<>();
	private final ProduitController controller = new ProduitController();
	private static final String[] COLUMNS = { "Id", "Libellé", "Prix", "Qté stock" };

	public ProductsPanel() {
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
		btnAdd.addActionListener(e -> addProduct());
		JButton btnEdit = new JButton("Modifier");
		btnEdit.addActionListener(e -> editProduct());
		JButton btnDelete = new JButton("Supprimer");
		btnDelete.addActionListener(e -> deleteProduct());
		buttons.add(btnRefresh);
		buttons.add(btnAdd);
		buttons.add(btnEdit);
		buttons.add(btnDelete);
		north.add(buttons, BorderLayout.CENTER);
		add(north, BorderLayout.NORTH);

		loadTable();
	}

	private void loadTable() {
		fullList = controller.getAllProduitsForManagement();
		applyFilter();
	}

	private void applyFilter() {
		String q = searchField != null ? searchField.getText().trim().toLowerCase() : "";
		model.setRowCount(0);
		for (ProduitDTO dto : fullList) {
			if (q.isEmpty()
					|| String.valueOf(dto.getId()).contains(q)
					|| (dto.getLibelle() != null && dto.getLibelle().toLowerCase().contains(q))
					|| String.valueOf(dto.getPrix()).contains(q)
					|| String.valueOf(dto.getQtstock()).contains(q)) {
				model.addRow(new Object[] {
						dto.getId(),
						dto.getLibelle(),
						dto.getPrix(),
						dto.getQtstock()
				});
			}
		}
	}

	private void addProduct() {
		java.awt.Window win = javax.swing.SwingUtilities.getWindowAncestor(this);
		ProductDialog dlg = new ProductDialog(win, "Nouveau produit", null);
		dlg.setVisible(true);
		if (dlg.isOk()) {
			controller.createProduit(dlg.getProduitDTO());
			JOptionPane.showMessageDialog(this, "Produit ajouté.", "Succès", JOptionPane.INFORMATION_MESSAGE);
			loadTable();
		}
	}

	private void editProduct() {
		int row = table.getSelectedRow();
		if (row < 0) {
			JOptionPane.showMessageDialog(this, "Sélectionnez un produit.", "Attention", JOptionPane.WARNING_MESSAGE);
			return;
		}
		int id = (Integer) model.getValueAt(row, 0);
		try {
			ProduitDTO dto = controller.getProduitDTO(id);
			java.awt.Window win = javax.swing.SwingUtilities.getWindowAncestor(this);
			ProductDialog dlg = new ProductDialog(win, "Modifier produit", dto);
			dlg.setVisible(true);
			if (dlg.isOk()) {
				controller.updateProduit(dlg.getProduitDTO(), id);
				JOptionPane.showMessageDialog(this, "Produit modifié.", "Succès", JOptionPane.INFORMATION_MESSAGE);
				loadTable();
			}
		} catch (ProduitNotFoundException e) {
			JOptionPane.showMessageDialog(this, e.getMessage(), "Erreur", JOptionPane.ERROR_MESSAGE);
		}
	}

	private void deleteProduct() {
		int row = table.getSelectedRow();
		if (row < 0) {
			JOptionPane.showMessageDialog(this, "Sélectionnez un produit.", "Attention", JOptionPane.WARNING_MESSAGE);
			return;
		}
		int id = (Integer) model.getValueAt(row, 0);
		if (JOptionPane.showConfirmDialog(this, "Supprimer ce produit ?", "Confirmer", JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION)
			return;
		boolean ok = controller.deleteProduit(id);
		if (ok) {
			JOptionPane.showMessageDialog(this, "Produit supprimé.", "Succès", JOptionPane.INFORMATION_MESSAGE);
			loadTable();
		} else {
			JOptionPane.showMessageDialog(this, "Impossible de supprimer (produit utilisé dans des commandes).", "Erreur", JOptionPane.ERROR_MESSAGE);
		}
	}
}
