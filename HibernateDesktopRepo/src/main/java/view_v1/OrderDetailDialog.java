package view_v1;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Window;
import java.text.SimpleDateFormat;
import java.util.List;

import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;

import dto.CommandeDTO;
import dto.Ligne_CommandeDTO;

public class OrderDetailDialog extends JDialog {

	private static final long serialVersionUID = 1L;
	private static final SimpleDateFormat SDF = new SimpleDateFormat("yyyy-MM-dd");
	private static final String[] COLUMNS = { "Réf.", "Désignation", "Qte", "Prix", "Sous-total" };

	public OrderDetailDialog(Window owner, CommandeDTO cmd) {
		super(owner, "Détail commande #" + cmd.getIdcmd(), ModalityType.APPLICATION_MODAL);
		setSize(500, 400);
		setLocationRelativeTo(owner);
		JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
		top.add(new JLabel("Date: " + (cmd.getDatecmd() != null ? SDF.format(cmd.getDatecmd()) : "")));
		top.add(new JLabel("  Client: " + (cmd.getClient() != null ? cmd.getClient().getNom() : "")));
		top.add(new JLabel("  Total: " + String.format("%.2f", cmd.getTotal())));
		add(top, BorderLayout.NORTH);
		DefaultTableModel model = new DefaultTableModel(COLUMNS, 0);
		List<Ligne_CommandeDTO> lignes = cmd.getLignes();
		if (lignes != null) {
			for (Ligne_CommandeDTO l : lignes) {
				model.addRow(new Object[] {
						l.getProduit() != null ? l.getProduit().getId() : "",
						l.getProduit() != null ? l.getProduit().getLibelle() : "",
						l.getQuantite(),
						l.getProduit() != null ? l.getProduit().getPrix() : "",
						String.format("%.2f", l.getSous_total())
				});
			}
		}
		add(new JScrollPane(new JTable(model)), BorderLayout.CENTER);
		JPanel close = new JPanel();
		javax.swing.JButton btn = new javax.swing.JButton("Fermer");
		btn.addActionListener(e -> dispose());
		close.add(btn);
		add(close, BorderLayout.SOUTH);
	}
}
