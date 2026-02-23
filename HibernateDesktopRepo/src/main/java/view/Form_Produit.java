package view;

import java.awt.EventQueue;

import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import java.awt.Color;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JTextField;
import javax.swing.JButton;
import java.awt.event.ActionListener;
import java.awt.event.ActionEvent;

import controller.ProduitController;
import dto.ProduitDTO;
import exception.ProduitNotFoundException;

public class Form_Produit extends JFrame {

	private static final long serialVersionUID = 1L;
	private JPanel contentPane;
	private JTextField textId;
	private JTextField textLibelle;
	private JTextField textPrix;
	private JTextField textQtstock;
	private JButton btnAjouter;
	private JButton btnModifier;
	private JButton btnSupprimer;
	private JButton btnChercher;
	private JButton btnNouveau;
	private JPanel panelSearch;
	private JPanel panelData;

	public void effacerText() {
		textId.setText("");
		textLibelle.setText("");
		textPrix.setText("");
		textQtstock.setText("");
	}

	public void activerText() {
		textLibelle.setEnabled(true);
		textPrix.setEnabled(true);
		textQtstock.setEnabled(true);
	}

	public void desactiverText() {
		textLibelle.setEnabled(false);
		textPrix.setEnabled(false);
		textQtstock.setEnabled(false);
	}

	public boolean isInteger(String s) {
		try {
			Integer.parseInt(s);
			return true;
		} catch (NumberFormatException e) {
			return false;
		}
	}

	public boolean isFloat(String s) {
		try {
			Float.parseFloat(s);
			return true;
		} catch (NumberFormatException e) {
			return false;
		}
	}

	public static void main(String[] args) {
		EventQueue.invokeLater(() -> {
			try {
				Form_Produit frame = new Form_Produit();
				frame.setVisible(true);
			} catch (Exception e) {
				e.printStackTrace();
			}
		});
	}

	public Form_Produit() {
		setResizable(false);
		setTitle("Gestion des produits");
		setBounds(100, 100, 550, 380);
		contentPane = new JPanel();
		contentPane.setBorder(new EmptyBorder(5, 5, 5, 5));
		setContentPane(contentPane);
		contentPane.setLayout(null);

		panelSearch = new JPanel();
		panelSearch.setBorder(new LineBorder(Color.BLACK));
		panelSearch.setBounds(47, 10, 510, 73);
		contentPane.add(panelSearch);
		panelSearch.setLayout(null);

		JLabel lblId = new JLabel("Id");
		lblId.setBounds(20, 30, 25, 13);
		panelSearch.add(lblId);

		textId = new JTextField();
		textId.setBounds(55, 27, 96, 19);
		panelSearch.add(textId);
		textId.setColumns(10);

		btnChercher = new JButton("Chercher");
		btnChercher.setBounds(181, 26, 116, 21);
		panelSearch.add(btnChercher);

		btnNouveau = new JButton("Nouveau");
		btnNouveau.setBounds(335, 26, 85, 21);
		panelSearch.add(btnNouveau);

		panelData = new JPanel();
		panelData.setBorder(new LineBorder(Color.BLACK));
		panelData.setBounds(46, 103, 510, 200);
		contentPane.add(panelData);
		panelData.setLayout(null);

		JLabel lblLibelle = new JLabel("Libellé");
		lblLibelle.setBounds(10, 10, 45, 13);
		panelData.add(lblLibelle);

		textLibelle = new JTextField();
		textLibelle.setBounds(86, 7, 328, 19);
		panelData.add(textLibelle);
		textLibelle.setEnabled(false);
		textLibelle.setColumns(10);

		JLabel lblPrix = new JLabel("Prix");
		lblPrix.setBounds(10, 45, 45, 13);
		panelData.add(lblPrix);

		textPrix = new JTextField();
		textPrix.setBounds(86, 42, 328, 19);
		panelData.add(textPrix);
		textPrix.setEnabled(false);
		textPrix.setColumns(10);

		JLabel lblQtstock = new JLabel("Qté stock");
		lblQtstock.setBounds(10, 80, 73, 13);
		panelData.add(lblQtstock);

		textQtstock = new JTextField();
		textQtstock.setBounds(86, 77, 328, 19);
		panelData.add(textQtstock);
		textQtstock.setEnabled(false);
		textQtstock.setColumns(10);

		btnAjouter = new JButton("Ajouter");
		btnAjouter.setBounds(10, 130, 85, 21);
		btnAjouter.setEnabled(false);
		panelData.add(btnAjouter);

		btnModifier = new JButton("Modifier");
		btnModifier.setBounds(154, 130, 105, 21);
		btnModifier.setEnabled(false);
		panelData.add(btnModifier);

		btnSupprimer = new JButton("Supprimer");
		btnSupprimer.setBounds(336, 130, 94, 21);
		btnSupprimer.setEnabled(false);
		panelData.add(btnSupprimer);

		btnNouveau.addActionListener(e -> {
			activerText();
			btnAjouter.setEnabled(true);
			textId.setText("");
			textId.setEnabled(false);
			btnChercher.setEnabled(false);
		});

		btnChercher.addActionListener(e -> {
			if (!isInteger(textId.getText().trim())) {
				JOptionPane.showMessageDialog(null, "Insérer un ID de produit valide!", "Echec", JOptionPane.ERROR_MESSAGE);
				return;
			}
			activerText();
			btnAjouter.setEnabled(false);
			try {
				ProduitDTO dto = new ProduitController().getProduitDTO(Integer.parseInt(textId.getText().trim()));
				textLibelle.setText(dto.getLibelle());
				textPrix.setText(String.valueOf(dto.getPrix()));
				textQtstock.setText(String.valueOf(dto.getQtstock()));
				btnModifier.setEnabled(true);
				btnSupprimer.setEnabled(true);
			} catch (ProduitNotFoundException ex) {
				effacerText();
				desactiverText();
				btnModifier.setEnabled(false);
				btnSupprimer.setEnabled(false);
				JOptionPane.showMessageDialog(null, ex.getMessage(), "Echec", JOptionPane.ERROR_MESSAGE);
			}
		});

		btnAjouter.addActionListener(e -> {
			if (!isFloat(textPrix.getText().trim()) || !isInteger(textQtstock.getText().trim())) {
				JOptionPane.showMessageDialog(null, "Prix doit être un nombre décimal et Qté stock un entier.", "Echec", JOptionPane.ERROR_MESSAGE);
				return;
			}
			if (textLibelle.getText().trim().isEmpty()) {
				JOptionPane.showMessageDialog(null, "Le libellé est obligatoire.", "Echec", JOptionPane.ERROR_MESSAGE);
				return;
			}
			ProduitDTO dto = new ProduitDTO();
			dto.setLibelle(textLibelle.getText().trim());
			dto.setPrix(Float.parseFloat(textPrix.getText().trim()));
			dto.setQtstock(Integer.parseInt(textQtstock.getText().trim()));
			new ProduitController().createProduit(dto);
			JOptionPane.showMessageDialog(null, "Produit ajouté...", "Succès", JOptionPane.INFORMATION_MESSAGE);
			effacerText();
			textId.setEnabled(true);
			btnChercher.setEnabled(true);
			desactiverText();
			btnAjouter.setEnabled(false);
		});

		btnModifier.addActionListener(e -> {
			if (!isFloat(textPrix.getText().trim()) || !isInteger(textQtstock.getText().trim())) {
				JOptionPane.showMessageDialog(null, "Prix doit être un nombre décimal et Qté stock un entier.", "Echec", JOptionPane.ERROR_MESSAGE);
				return;
			}
			if (textLibelle.getText().trim().isEmpty()) {
				JOptionPane.showMessageDialog(null, "Le libellé est obligatoire.", "Echec", JOptionPane.ERROR_MESSAGE);
				return;
			}
			ProduitDTO dto = new ProduitDTO();
			dto.setLibelle(textLibelle.getText().trim());
			dto.setPrix(Float.parseFloat(textPrix.getText().trim()));
			dto.setQtstock(Integer.parseInt(textQtstock.getText().trim()));
			new ProduitController().updateProduit(dto, Integer.parseInt(textId.getText().trim()));
			JOptionPane.showMessageDialog(null, "Produit modifié...", "Succès", JOptionPane.INFORMATION_MESSAGE);
			effacerText();
			btnModifier.setEnabled(false);
			btnSupprimer.setEnabled(false);
			desactiverText();
		});

		btnSupprimer.addActionListener(e -> {
			int i = JOptionPane.showConfirmDialog(null, "Êtes-vous sûr de supprimer ce produit?", "Attention", JOptionPane.YES_NO_OPTION);
			if (i == JOptionPane.YES_OPTION) {
				boolean res = new ProduitController().deleteProduit(Integer.parseInt(textId.getText().trim()));
				if (res) {
					effacerText();
					btnModifier.setEnabled(false);
					btnSupprimer.setEnabled(false);
					desactiverText();
					JOptionPane.showMessageDialog(null, "Produit supprimé.", "Succès", JOptionPane.INFORMATION_MESSAGE);
				} else {
					JOptionPane.showMessageDialog(null, "Impossible de supprimer ce produit (peut-être utilisé dans des commandes).", "Echec", JOptionPane.ERROR_MESSAGE);
				}
			}
		});
	}
}
