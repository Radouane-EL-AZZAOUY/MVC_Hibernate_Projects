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

public class ProductDialog extends JDialog {

	private static final long serialVersionUID = 1L;
	private JTextField tfLibelle, tfPrix, tfQtstock;
	private boolean ok;

	public ProductDialog(Window owner, String title, ProduitDTO dto) {
		super(owner, title, ModalityType.APPLICATION_MODAL);
		setSize(400, 220);
		setLocationRelativeTo(owner);
		JPanel p = new JPanel(new GridLayout(4, 2, 5, 5));
		p.add(new JLabel("Libellé"));
		tfLibelle = new JTextField(20);
		p.add(tfLibelle);
		p.add(new JLabel("Prix"));
		tfPrix = new JTextField(20);
		p.add(tfPrix);
		p.add(new JLabel("Qté stock"));
		tfQtstock = new JTextField(20);
		p.add(tfQtstock);
		if (dto != null) {
			tfLibelle.setText(dto.getLibelle());
			tfPrix.setText(String.valueOf(dto.getPrix()));
			tfQtstock.setText(String.valueOf(dto.getQtstock()));
		} else {
			tfQtstock.setText("0");
		}
		add(p, java.awt.BorderLayout.CENTER);
		JPanel btns = new JPanel();
		JButton btnOk = new JButton("OK");
		btnOk.addActionListener(e -> {
			if (validateInput()) {
				ok = true;
				dispose();
			}
		});
		JButton btnCancel = new JButton("Annuler");
		btnCancel.addActionListener(e -> dispose());
		btns.add(btnOk);
		btns.add(btnCancel);
		add(btns, java.awt.BorderLayout.SOUTH);
	}

	private boolean validateInput() {
		if (tfLibelle.getText().trim().isEmpty()) {
			JOptionPane.showMessageDialog(this, "Libellé obligatoire.", "Erreur", JOptionPane.ERROR_MESSAGE);
			return false;
		}
		try {
			Float.parseFloat(tfPrix.getText().trim());
		} catch (NumberFormatException e) {
			JOptionPane.showMessageDialog(this, "Prix doit être un nombre.", "Erreur", JOptionPane.ERROR_MESSAGE);
			return false;
		}
		try {
			int q = Integer.parseInt(tfQtstock.getText().trim());
			if (q < 0) throw new NumberFormatException("negative");
		} catch (NumberFormatException e) {
			JOptionPane.showMessageDialog(this, "Qté stock doit être un entier >= 0.", "Erreur", JOptionPane.ERROR_MESSAGE);
			return false;
		}
		return true;
	}

	public boolean isOk() {
		return ok;
	}

	public ProduitDTO getProduitDTO() {
		ProduitDTO dto = new ProduitDTO();
		dto.setLibelle(tfLibelle.getText().trim());
		dto.setPrix(Float.parseFloat(tfPrix.getText().trim()));
		dto.setQtstock(Integer.parseInt(tfQtstock.getText().trim()));
		return dto;
	}
}
