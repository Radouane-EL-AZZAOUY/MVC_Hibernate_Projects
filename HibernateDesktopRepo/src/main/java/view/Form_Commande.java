package view;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.EventQueue;
import java.awt.Font;
import java.awt.Toolkit;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.ItemEvent;
import java.awt.event.ItemListener;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

import javax.swing.DefaultComboBoxModel;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFormattedTextField;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import javax.swing.text.MaskFormatter;

import controller.ClientController;
import controller.CommandeController;
import controller.Ligne_commandeController;
import controller.ProduitController;
import dto.ClientDTO;
import dto.Ligne_CommandeDTO;
import dto.ProduitDTO;

public class Form_Commande extends JFrame {

	private static final long serialVersionUID = 1L;
	private static final int GAP = 12;
	private static final int LABEL_W = 120;
	private JPanel contentPane;
	private JTextField textField_2;
	private JTextField textField_3;
	private JTextField textField_4;
	private JTextField textField_5;
	private JTextField textField_6;
	private JTextField textField_7;
	private JComboBox<Object> comboBox;
	private JTable table_1;
	private JTextField textField_8;
	private JFormattedTextField formattedTextField;
	private JComboBox<Object> clientCombo;
	private JTextField searchClientField;
	private JTextField searchProductField;
	private List<ClientDTO> allClients = new ArrayList<>();
	private List<ProduitDTO> allProduits = new ArrayList<>();

	private void loadClients() {
		allClients = new ClientController().getListClients();
		filterClientCombo();
	}

	private void filterClientCombo() {
		if (clientCombo == null) return;
		String search = (searchClientField != null ? searchClientField.getText() : "").trim().toLowerCase();
		clientCombo.removeAllItems();
		clientCombo.addItem("Sélectionner un client");
		for (ClientDTO c : allClients) {
			boolean match = search.isEmpty()
					|| String.valueOf(c.getId()).contains(search)
					|| (c.getNom() != null && c.getNom().toLowerCase().contains(search))
					|| (c.getAdresse() != null && c.getAdresse().toLowerCase().contains(search));
			if (match)
				clientCombo.addItem(c);
		}
		// Premier résultat sélectionné par défaut, sinon le placeholder
		if (clientCombo.getItemCount() > 1) {
			clientCombo.setSelectedIndex(1);
		} else {
			clientCombo.setSelectedIndex(0);
			if (textField_2 != null) textField_2.setText("");
			if (textField_3 != null) textField_3.setText("");
			if (textField_4 != null) textField_4.setText("");
		}
	}

	private void loadProduits() {
		allProduits = new ProduitController().getAllProduit();
		filterProductCombo();
	}

	private void filterProductCombo() {
		applyProductFilter();
	}

	private void applyProductFilter() {
		if (comboBox == null) return;
		String search = (searchProductField != null ? searchProductField.getText() : "").trim().toLowerCase();
		comboBox.removeAllItems();
		comboBox.addItem("Sélectionner un produit");
		for (ProduitDTO p : allProduits) {
			boolean match = search.isEmpty()
					|| String.valueOf(p.getId()).contains(search)
					|| (p.getLibelle() != null && p.getLibelle().toLowerCase().contains(search))
					|| String.valueOf(p.getPrix()).contains(search)
					|| String.valueOf(p.getQtstock()).contains(search);
			if (match)
				comboBox.addItem(p);
		}
		// Premier résultat sélectionné par défaut, sinon le placeholder
		if (comboBox.getItemCount() > 1) {
			comboBox.setSelectedIndex(1);
		} else {
			comboBox.setSelectedIndex(0);
			if (textField_6 != null) textField_6.setText("");
			if (textField_7 != null) textField_7.setText("");
		}
	}

	private void remplircombo() {
		loadProduits();
	}
	/**
	 * Launch the application.
	 */
	public static void main(String[] args) {
		EventQueue.invokeLater(() -> {
			try {
				Form_Commande frame = new Form_Commande();
				frame.setVisible(true);
			} catch (Exception e) {
				e.printStackTrace();
			}
		});
	}


	public Form_Commande() {
		setResizable(true);
		setTitle("Gestion de Commandes");
		Dimension screen = Toolkit.getDefaultToolkit().getScreenSize();
		int w = Math.min(800, (int) (screen.width * 0.85));
		int h = Math.min(750, (int) (screen.height * 0.85));
		setBounds((screen.width - w) / 2, (screen.height - h) / 2, w, h);
		setMinimumSize(new Dimension(600, 500));
		contentPane = new JPanel();
		addWindowListener(new WindowAdapter() {
			@Override
			public void windowOpened(WindowEvent e) {
				new CommandeController().createCommande();
				loadClients();
				loadProduits();
			}
		});
		contentPane.setBorder(new EmptyBorder(5, 5, 5, 5));
		contentPane.setLayout(null);
		contentPane.setPreferredSize(new Dimension(720, 720));
		JScrollPane mainScroll = new JScrollPane(contentPane);
		mainScroll.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
		mainScroll.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED);
		setContentPane(mainScroll);

		JLabel lblNewLabel = new JLabel("Date Commande");
		lblNewLabel.setBounds(39, 50, 145, 16);
		contentPane.add(lblNewLabel);

		JPanel panel = new JPanel();
		panel.setBorder(new LineBorder(new Color(0, 0, 0)));
		panel.setBounds(37, 85, 676, 155);
		contentPane.add(panel);
		panel.setLayout(null);

		JLabel lblClient = new JLabel("Recherche client");
		lblClient.setBounds(22, 14, LABEL_W, 18);
		panel.add(lblClient);
		searchClientField = new JTextField();
		searchClientField.setBounds(22 + LABEL_W + GAP, 12, 200, 22);
		searchClientField.setColumns(20);
		searchClientField.setToolTipText("Tapez pour filtrer par nom ou id");
		panel.add(searchClientField);
		searchClientField.getDocument().addDocumentListener(new DocumentListener() {
			@Override
			public void insertUpdate(DocumentEvent e) { filterClientCombo(); }
			@Override
			public void removeUpdate(DocumentEvent e) { filterClientCombo(); }
			@Override
			public void changedUpdate(DocumentEvent e) { filterClientCombo(); }
		});

		JLabel lblSelect = new JLabel("Sélectionner client");
		lblSelect.setBounds(22, 44, LABEL_W, 18);
		panel.add(lblSelect);
		clientCombo = new JComboBox<>();
		clientCombo.setBounds(22 + LABEL_W + GAP, 42, 380, 22);
		clientCombo.setRenderer(new javax.swing.DefaultListCellRenderer() {
			@Override
			public java.awt.Component getListCellRendererComponent(javax.swing.JList<?> list, Object value, int index, boolean isSelected, boolean cellHasFocus) {
				super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
				if (value instanceof ClientDTO) {
					ClientDTO c = (ClientDTO) value;
					String adr = c.getAdresse() != null ? c.getAdresse() : "";
					setText(c.getId() + " - " + c.getNom() + (adr.isEmpty() ? "" : " (" + adr + ")"));
				} else if (value != null) {
					setText(value.toString());
				}
				return this;
			}
		});
		clientCombo.addItemListener(new ItemListener() {
			@Override
			public void itemStateChanged(ItemEvent e) {
				if (e.getStateChange() != ItemEvent.SELECTED) return;
				Object sel = clientCombo.getSelectedItem();
				if (sel instanceof ClientDTO) {
					ClientDTO dto = (ClientDTO) sel;
					textField_2.setText(dto.getNom());
					textField_3.setText(String.valueOf(dto.getCapital()));
					textField_4.setText(dto.getAdresse() != null ? dto.getAdresse() : "");
					new CommandeController().associerClient(dto);
				} else {
					textField_2.setText("");
					textField_3.setText("");
					textField_4.setText("");
				}
			}
		});
		panel.add(clientCombo);

		JLabel lblNewLabel_2 = new JLabel("Nom Client");
		lblNewLabel_2.setBounds(22, 78, LABEL_W, 18);
		panel.add(lblNewLabel_2);
		textField_2 = new JTextField();
		textField_2.setFont(new Font("Dialog", Font.BOLD, 14));
		textField_2.setEnabled(false);
		textField_2.setBounds(22 + LABEL_W + GAP, 76, 201, 22);
		panel.add(textField_2);
		textField_2.setColumns(10);

		JLabel lblNewLabel_3 = new JLabel("Capital");
		lblNewLabel_3.setBounds(340, 78, 60, 18);
		panel.add(lblNewLabel_3);
		textField_3 = new JTextField();
		textField_3.setFont(new Font("Dialog", Font.BOLD, 14));
		textField_3.setEnabled(false);
		textField_3.setBounds(340 + 60 + GAP, 76, 120, 22);
		panel.add(textField_3);
		textField_3.setColumns(10);

		JLabel lblNewLabel_4 = new JLabel("Adresse");
		lblNewLabel_4.setBounds(22, 112, LABEL_W, 18);
		panel.add(lblNewLabel_4);
		textField_4 = new JTextField();
		textField_4.setFont(new Font("Dialog", Font.BOLD, 14));
		textField_4.setEnabled(false);
		textField_4.setBounds(22 + LABEL_W + GAP, 110, 474, 22);
		panel.add(textField_4);
		textField_4.setColumns(10);

		JLabel lblNewLabel_5 = new JLabel("Nouvelle Commande");
		lblNewLabel_5.setFont(new Font("Tahoma", Font.BOLD, 14));
		lblNewLabel_5.setBounds(241, 18, 339, 18);
		contentPane.add(lblNewLabel_5);

		JPanel panel_1 = new JPanel();
		panel_1.setBounds(39, 258, 674, 160);
		contentPane.add(panel_1);
		panel_1.setLayout(null);

		JLabel lblRechercheProduit = new JLabel("Recherche produit");
		lblRechercheProduit.setBounds(12, 14, LABEL_W, 18);
		panel_1.add(lblRechercheProduit);
		searchProductField = new JTextField();
		searchProductField.setBounds(12 + LABEL_W + GAP, 12, 200, 22);
		searchProductField.setColumns(20);
		searchProductField.setToolTipText("Tapez pour filtrer par libellé, id ou prix");
		panel_1.add(searchProductField);
		searchProductField.getDocument().addDocumentListener(new DocumentListener() {
			@Override
			public void insertUpdate(DocumentEvent e) { applyProductFilter(); }
			@Override
			public void removeUpdate(DocumentEvent e) { applyProductFilter(); }
			@Override
			public void changedUpdate(DocumentEvent e) { applyProductFilter(); }
		});

		JLabel lblNewLabel_7 = new JLabel("Produits en stock");
		lblNewLabel_7.setBounds(12, 44, LABEL_W, 18);
		panel_1.add(lblNewLabel_7);
		comboBox = new JComboBox<>();
		comboBox.setModel(new DefaultComboBoxModel<>(new Object[] {"Sélectionner un produit"}));
		comboBox.addItemListener(new ItemListener() {
			@Override
			public void itemStateChanged(ItemEvent e) {
				if (comboBox.getSelectedItem() != null && comboBox.getSelectedItem() != comboBox.getItemAt(0)) {
					ProduitDTO dto = (ProduitDTO) comboBox.getSelectedItem();
					textField_6.setText(dto.getLibelle());
					textField_7.setText(String.valueOf(dto.getPrix()));
				} else {
					textField_6.setText("");
					textField_7.setText("");
				}
			}
		});
		comboBox.setBounds(12 + LABEL_W + GAP, 42, 380, 22);
		panel_1.add(comboBox);

		JLabel lblNewLabel_8 = new JLabel("Désignation");
		lblNewLabel_8.setBounds(12, 78, LABEL_W, 18);
		panel_1.add(lblNewLabel_8);
		textField_6 = new JTextField();
		textField_6.setFont(new Font("Dialog", Font.BOLD, 14));
		textField_6.setEnabled(false);
		textField_6.setBounds(12 + LABEL_W + GAP, 76, 210, 22);
		panel_1.add(textField_6);
		textField_6.setColumns(10);

		JLabel lblNewLabel_9 = new JLabel("Prix");
		lblNewLabel_9.setBounds(320, 78, 40, 18);
		panel_1.add(lblNewLabel_9);
		textField_7 = new JTextField();
		textField_7.setFont(new Font("Dialog", Font.BOLD, 14));
		textField_7.setEnabled(false);
		textField_7.setBounds(320 + 40 + GAP, 76, 96, 22);
		panel_1.add(textField_7);
		textField_7.setColumns(10);

		JLabel lblNewLabel_6 = new JLabel("Quantité");
		lblNewLabel_6.setBounds(12, 112, LABEL_W, 18);
		panel_1.add(lblNewLabel_6);
		textField_5 = new JTextField();
		textField_5.setHorizontalAlignment(SwingConstants.CENTER);
		textField_5.setText("1");
		textField_5.setBounds(12 + LABEL_W + GAP, 110, 64, 22);
		panel_1.add(textField_5);
		textField_5.setColumns(10);

		JButton btnNewButton_1 = new JButton("Ajouter");
		btnNewButton_1.setBounds(520, 108, 85, 24);
		panel_1.add(btnNewButton_1);
		btnNewButton_1.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				DefaultTableModel model = (DefaultTableModel) table_1.getModel();
				if (comboBox.getSelectedIndex() != 0) 
				{
					
					ProduitDTO pdto=(ProduitDTO)comboBox.getSelectedItem();
					if(new Ligne_commandeController().exists(pdto))
						JOptionPane.showMessageDialog(null, "Produit déjà ajouté à votre commande!","Message",1);
					else 
					{
						int qt=Integer.valueOf(textField_5.getText());
						
						Ligne_CommandeDTO ligne = new Ligne_commandeController().newLigne(qt, pdto);
						if (ligne != null) {
							model.addRow(new Object[] {
									ligne.getProduit().getId(),
									ligne.getProduit().getLibelle(),
									ligne.getQuantite(),
									ligne.getProduit().getPrix(),
									ligne.getSous_total()
							});
						
						new CommandeController().ajouterLigne(ligne);
						textField_8.setText(String.valueOf(new CommandeController().getCommande().getTotal()));
						}
						else
							JOptionPane.showMessageDialog(null,"Quantité insuffisante en stock!","Attention" ,0);
					}
				}
				else
					JOptionPane.showMessageDialog(null, "Vous devez sélectionner un produit!", "Message", 1);
			}
		});

		JScrollPane scrollPane = new JScrollPane();
		scrollPane.setBounds(40, 443, 670, 200);
		contentPane.add(scrollPane);
		
		table_1 = new JTable();
		String[] columnNames = {"Référence", "Désignation", "QTE", "Prix", "Sous Total"};
		DefaultTableModel tableModel = new DefaultTableModel(new Object[][] {}, columnNames) {
			@Override
			public boolean isCellEditable(int row, int column) {
				return false;
			}
		};
		table_1.setModel(tableModel);
		table_1.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);
		scrollPane.setViewportView(table_1);
		
		JButton btnRemoveLine = new JButton("Supprimer ligne");
		btnRemoveLine.setBounds(40, 657, 120, 24);
		btnRemoveLine.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				int row = table_1.getSelectedRow();
				if (row < 0) {
					JOptionPane.showMessageDialog(null, "Sélectionnez une ligne à supprimer.", "Message", 1);
					return;
				}
				Object ref = table_1.getModel().getValueAt(row, 0);
				if (ref instanceof Number) {
					int produitId = ((Number) ref).intValue();
					new CommandeController().removeLigneByProduitId(produitId);
					((DefaultTableModel) table_1.getModel()).removeRow(row);
					textField_8.setText(String.valueOf(new CommandeController().getCommande().getTotal()));
				}
			}
		});
		contentPane.add(btnRemoveLine);
		
		JLabel lblNewLabel_10 = new JLabel("Total Commande");
		lblNewLabel_10.setBounds(500, 659, 100, 18);
		contentPane.add(lblNewLabel_10);

		textField_8 = new JTextField();
		textField_8.setForeground(new Color(0, 0, 255));
		textField_8.setFont(new Font("Tahoma", Font.BOLD, 14));
		textField_8.setEditable(false);
		textField_8.setBounds(500 + 100 + GAP, 657, 96, 22);
		contentPane.add(textField_8);
		textField_8.setColumns(10);

		JButton btnNewButton_2 = new JButton("Enregistrer");
		btnNewButton_2.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent e) {
				CommandeController ctr=new CommandeController();
				if(formattedTextField.getText().equals("____-__-__") || textField_2.getText().equals("")||table_1.getModel().getRowCount()==0)
				JOptionPane.showMessageDialog(null, "Merci de compléter les données de la commande !","Message",1);
				else
					{
						SimpleDateFormat formatter = new SimpleDateFormat("yyyy-MM-dd", Locale.ENGLISH);
						Date date = null;
						try {
							date = formatter.parse(formattedTextField.getText());
							new CommandeController().getCommande().setDatecmd(date);
							} 
							catch (ParseException e1) 
							{
								e1.printStackTrace();
							}
						ctr.saveCommande(ctr.getCommande());
						JOptionPane.showMessageDialog(null, "Commande est enregistré...","Succés",1);
						new ProduitController().decrease_stock();
						remplircombo();
						new CommandeController().initialiserCommande();
						formattedTextField.setValue(null);
						searchClientField.setText("");
						searchProductField.setText("");
						clientCombo.setSelectedIndex(0);
						textField_2.setText("");
						textField_3.setText("");
						textField_4.setText("");
						textField_5.setText("1");
						textField_6.setText("");
						textField_7.setText("");
						textField_8.setText("");
						comboBox.setSelectedIndex(0);
						DefaultTableModel model=(DefaultTableModel)table_1.getModel();
						model.setRowCount(0);
					}

			}
		});
		btnNewButton_2.setBounds(605, 693, 105, 24);
		contentPane.add(btnNewButton_2);

		MaskFormatter mask = null;
		try {
			mask = new MaskFormatter("####-##-##");
			mask.setPlaceholderCharacter('_');
		} catch (ParseException e) {
			e.printStackTrace();
		}
		formattedTextField = new JFormattedTextField(mask);
		formattedTextField.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				SimpleDateFormat formatter = new SimpleDateFormat("yyyy-MM-dd", Locale.ENGLISH);
				try {
					Date date = formatter.parse(formattedTextField.getText());
					new CommandeController().getCommande().setDatecmd(date);
				} catch (ParseException e1) {
					e1.printStackTrace();
				}
			}
		});
		formattedTextField.setFont(new Font("Tahoma", Font.BOLD, 10));
		formattedTextField.setBounds(39 + LABEL_W + GAP, 48, 180, 26);
		contentPane.add(formattedTextField);
		
		
	}
}
