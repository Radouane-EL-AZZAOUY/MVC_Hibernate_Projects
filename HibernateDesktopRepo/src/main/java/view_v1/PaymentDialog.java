package view_v1;

import java.awt.GridLayout;
import java.awt.Window;
import java.util.Date;

import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;

import controller.CommandeController;
import controller.PaiementController;
import dto.PaiementDTO;

public class PaymentDialog extends JDialog {

	private static final long serialVersionUID = 1L;
	private JTextField tfIdCmd, tfMontant, tfDate;
	private boolean ok;

	public PaymentDialog(Window owner, PaiementController paiementController) {
		super(owner, "Nouveau paiement", ModalityType.APPLICATION_MODAL);
		setSize(380, 200);
		setLocationRelativeTo(owner);
		JPanel p = new JPanel(new GridLayout(4, 2, 5, 5));
		p.add(new JLabel("N° Commande"));
		tfIdCmd = new JTextField(10);
		p.add(tfIdCmd);
		p.add(new JLabel("Montant"));
		tfMontant = new JTextField(10);
		p.add(tfMontant);
		p.add(new JLabel("Date (yyyy-MM-dd)"));
		tfDate = new JTextField(10);
		tfDate.setText(new java.text.SimpleDateFormat("yyyy-MM-dd").format(new Date()));
		p.add(tfDate);
		add(p, java.awt.BorderLayout.CENTER);
		JPanel btns = new JPanel();
		JButton btnOk = new JButton("OK");
		btnOk.addActionListener(e -> {
			if (validateAndSave(paiementController)) {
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

	private boolean validateAndSave(PaiementController controller) {
		int idcmd;
		float montant;
		try {
			idcmd = Integer.parseInt(tfIdCmd.getText().trim());
		} catch (NumberFormatException ex) {
			JOptionPane.showMessageDialog(this, "N° commande invalide.", "Erreur", JOptionPane.ERROR_MESSAGE);
			return false;
		}
		try {
			montant = Float.parseFloat(tfMontant.getText().trim());
			if (montant <= 0) throw new NumberFormatException("negative");
		} catch (NumberFormatException ex) {
			JOptionPane.showMessageDialog(this, "Montant doit être un nombre > 0.", "Erreur", JOptionPane.ERROR_MESSAGE);
			return false;
		}
		Date date;
		try {
			date = new java.text.SimpleDateFormat("yyyy-MM-dd").parse(tfDate.getText().trim());
		} catch (Exception ex) {
			JOptionPane.showMessageDialog(this, "Date invalide (yyyy-MM-dd).", "Erreur", JOptionPane.ERROR_MESSAGE);
			return false;
		}
		if (new CommandeController().getCommandeDTOById(idcmd) == null) {
			JOptionPane.showMessageDialog(this, "Commande introuvable.", "Erreur", JOptionPane.ERROR_MESSAGE);
			return false;
		}
		PaiementDTO dto = new PaiementDTO();
		dto.setIdcmd(idcmd);
		dto.setMontant(montant);
		dto.setDatePaiement(date);
		try {
			controller.addPaiement(dto);
			JOptionPane.showMessageDialog(this, "Paiement enregistré.", "Succès", JOptionPane.INFORMATION_MESSAGE);
			return true;
		} catch (Exception ex) {
			JOptionPane.showMessageDialog(this, ex.getMessage(), "Erreur", JOptionPane.ERROR_MESSAGE);
			return false;
		}
	}

	public boolean isOk() {
		return ok;
	}
}
