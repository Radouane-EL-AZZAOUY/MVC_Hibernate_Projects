package view_v1;

import java.awt.GridLayout;
import java.awt.Window;

import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;

import dto.ClientDTO;

public class ClientDialog extends JDialog {

	private static final long serialVersionUID = 1L;
	private JTextField tfNom, tfCapital, tfAdresse;
	private boolean ok;

	public ClientDialog(Window owner, String title, ClientDTO dto) {
		super(owner, title, ModalityType.APPLICATION_MODAL);
		setSize(400, 220);
		setLocationRelativeTo(owner);
		JPanel p = new JPanel(new GridLayout(4, 2, 5, 5));
		p.add(new JLabel("Nom"));
		tfNom = new JTextField(20);
		p.add(tfNom);
		p.add(new JLabel("Capital"));
		tfCapital = new JTextField(20);
		p.add(tfCapital);
		p.add(new JLabel("Adresse"));
		tfAdresse = new JTextField(20);
		p.add(tfAdresse);
		if (dto != null) {
			tfNom.setText(dto.getNom());
			tfCapital.setText(String.valueOf(dto.getCapital()));
			tfAdresse.setText(dto.getAdresse());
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
		if (tfNom.getText().trim().isEmpty()) {
			JOptionPane.showMessageDialog(this, "Nom obligatoire.", "Erreur", JOptionPane.ERROR_MESSAGE);
			return false;
		}
		try {
			Double.parseDouble(tfCapital.getText().trim());
		} catch (NumberFormatException e) {
			JOptionPane.showMessageDialog(this, "Capital doit être un nombre.", "Erreur", JOptionPane.ERROR_MESSAGE);
			return false;
		}
		return true;
	}

	public boolean isOk() {
		return ok;
	}

	public ClientDTO getClientDTO() {
		ClientDTO dto = new ClientDTO();
		dto.setNom(tfNom.getText().trim());
		dto.setCapital(Double.parseDouble(tfCapital.getText().trim()));
		dto.setAdresse(tfAdresse.getText().trim());
		return dto;
	}
}
