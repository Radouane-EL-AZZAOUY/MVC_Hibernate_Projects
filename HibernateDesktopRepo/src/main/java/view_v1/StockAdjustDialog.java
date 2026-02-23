package view_v1;

import java.awt.GridLayout;
import java.awt.Window;

import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;

import dto.ProduitDTO;

public class StockAdjustDialog extends JDialog {

	private static final long serialVersionUID = 1L;
	private JTextField tfQty;
	private boolean ok;

	public StockAdjustDialog(Window owner, ProduitDTO dto) {
		super(owner, "Ajuster stock - " + dto.getLibelle(), ModalityType.APPLICATION_MODAL);
		setSize(320, 150);
		setLocationRelativeTo(owner);
		JPanel p = new JPanel(new GridLayout(2, 2, 5, 5));
		p.add(new JLabel("Qté actuelle"));
		p.add(new JLabel(String.valueOf(dto.getQtstock())));
		p.add(new JLabel("Nouvelle qté"));
		tfQty = new JTextField(10);
		tfQty.setText(String.valueOf(dto.getQtstock()));
		p.add(tfQty);
		add(p, java.awt.BorderLayout.CENTER);
		JPanel btns = new JPanel();
		JButton btnOk = new JButton("OK");
		btnOk.addActionListener(e -> {
			try {
				int q = Integer.parseInt(tfQty.getText().trim());
				if (q < 0) throw new NumberFormatException("negative");
				ok = true;
				dispose();
			} catch (NumberFormatException ex) {
				JOptionPane.showMessageDialog(this, "Entrez un entier >= 0.", "Erreur", JOptionPane.ERROR_MESSAGE);
			}
		});
		JButton btnCancel = new JButton("Annuler");
		btnCancel.addActionListener(e -> dispose());
		btns.add(btnOk);
		btns.add(btnCancel);
		add(btns, java.awt.BorderLayout.SOUTH);
	}

	public boolean isOk() {
		return ok;
	}

	public int getNewQuantity() {
		return Integer.parseInt(tfQty.getText().trim());
	}
}
