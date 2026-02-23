package view_v1;

import java.awt.GridLayout;
import java.awt.Window;
import java.util.Date;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;

import controller.ClientController;
import dto.ClientDTO;
import dto.PretDTO;

public class LoanDialog extends JDialog {

	private static final long serialVersionUID = 1L;
	private JTextField tfMontant, tfDate;
	private JComboBox<String> comboClient;
	private boolean ok;
	private final ClientController clientController;

	public LoanDialog(Window owner, String title, PretDTO dto, ClientController clientController) {
		super(owner, title, ModalityType.APPLICATION_MODAL);
		this.clientController = clientController;
		setSize(400, 220);
		setLocationRelativeTo(owner);
		JPanel p = new JPanel(new GridLayout(4, 2, 5, 5));
		p.add(new JLabel("Client"));
		comboClient = new JComboBox<>();
		for (ClientDTO c : clientController.getListClients()) {
			comboClient.addItem(c.getId() + " - " + c.getNom());
		}
		p.add(comboClient);
		p.add(new JLabel("Montant"));
		tfMontant = new JTextField(20);
		p.add(tfMontant);
		p.add(new JLabel("Date (yyyy-MM-dd)"));
		tfDate = new JTextField(20);
		tfDate.setText(new java.text.SimpleDateFormat("yyyy-MM-dd").format(new Date()));
		p.add(tfDate);
		if (dto != null) {
			tfMontant.setText(String.valueOf(dto.getMontant()));
			if (dto.getDatePret() != null)
				tfDate.setText(new java.text.SimpleDateFormat("yyyy-MM-dd").format(dto.getDatePret()));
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
		btnCancel.addActionListener(ev -> dispose());
		btns.add(btnOk);
		btns.add(btnCancel);
		add(btns, java.awt.BorderLayout.SOUTH);
	}

	private boolean validateInput() {
		if (comboClient.getSelectedIndex() < 0) {
			JOptionPane.showMessageDialog(this, "Sélectionnez un client.", "Erreur", JOptionPane.ERROR_MESSAGE);
			return false;
		}
		try {
			float m = Float.parseFloat(tfMontant.getText().trim());
			if (m <= 0) throw new NumberFormatException("negative");
		} catch (NumberFormatException e) {
			JOptionPane.showMessageDialog(this, "Montant doit être un nombre > 0.", "Erreur", JOptionPane.ERROR_MESSAGE);
			return false;
		}
		try {
			new java.text.SimpleDateFormat("yyyy-MM-dd").parse(tfDate.getText().trim());
		} catch (Exception e) {
			JOptionPane.showMessageDialog(this, "Date invalide (yyyy-MM-dd).", "Erreur", JOptionPane.ERROR_MESSAGE);
			return false;
		}
		return true;
	}

	public boolean isOk() {
		return ok;
	}

	public PretDTO getPretDTO() {
		PretDTO dto = new PretDTO();
		String sel = (String) comboClient.getSelectedItem();
		int idClient = Integer.parseInt(sel.split(" - ")[0].trim());
		dto.setIdClient(idClient);
		dto.setMontant(Float.parseFloat(tfMontant.getText().trim()));
		try {
			dto.setDatePret(new java.text.SimpleDateFormat("yyyy-MM-dd").parse(tfDate.getText().trim()));
		} catch (Exception e) {
			dto.setDatePret(new Date());
		}
		dto.setRembourse(false);
		return dto;
	}
}
