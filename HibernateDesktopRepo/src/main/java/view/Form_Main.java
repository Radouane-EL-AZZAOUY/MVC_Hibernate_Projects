package view;

import java.awt.EventQueue;

import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;
import javax.swing.JLabel;
import javax.swing.JMenu;
import javax.swing.JMenuItem;
import java.awt.event.ActionListener;
import java.awt.event.ActionEvent;
import javax.swing.JMenuBar;

public class Form_Main extends JFrame {

	private static final long serialVersionUID = 1L;
	private JPanel contentPane;

	/**
	 * Application entry point.
	 * Uses the new list-based UI (view_v1.MainFrameV1). The previous menu-based
	 * form is kept in the constructor below for reference or to open via the new UI.
	 */
	public static void main(String[] args) {
		EventQueue.invokeLater(() -> {
			try {
				// New main form: list & CRUD for Clients, Products, Orders, Stock, Payments, Loans
				new view_v1.MainFrame().setVisible(true);
				// Previous main form (menu-based):
				// Form_Main frame = new Form_Main();
				// frame.setVisible(true);
			} catch (Exception e) {
				e.printStackTrace();
			}
		});
	}

	/**
	 * Create the frame.
	 */
	public Form_Main() {
		setResizable(false);
		setTitle("Gestion Commerciale");
		setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		setBounds(100, 100, 564, 300);
		contentPane = new JPanel();
		contentPane.setBorder(new EmptyBorder(5, 5, 5, 5));

		setContentPane(contentPane);
		contentPane.setLayout(null);
		
		JPanel panel = new JPanel();
		panel.setBounds(29, 50, 511, 105);
		contentPane.add(panel);
		panel.setLayout(null);
		
		JLabel lblNewLabel = new JLabel("Ce projet est réalisé dans le cadre de la formation assurée au cycle d'ingénieur ILISI. ");
		lblNewLabel.setBounds(23, 20, 478, 13);
		panel.add(lblNewLabel);
		
		JLabel lblNewLabel_1 = new JLabel("Module JEE/ Framework Hibernate.");
		lblNewLabel_1.setBounds(23, 44, 309, 13);
		panel.add(lblNewLabel_1);
		
		JLabel lblNewLabel_2 = new JLabel("réalisé et enseigné par Pr. Omar EL BEGGAR.");
		lblNewLabel_2.setBounds(23, 67, 374, 13);
		panel.add(lblNewLabel_2);
		
		JMenuBar menuBar = new JMenuBar();
		JMenu mnNewMenu = new JMenu("Gestion Commerciale >");
		menuBar.add(mnNewMenu);

		JMenuItem mntmClient = new JMenuItem("Gestion Client");
		mntmClient.addActionListener(e -> new Form_Client().setVisible(true));
		mnNewMenu.add(mntmClient);

		JMenuItem mntmCommande = new JMenuItem("Gestion Commande");
		mntmCommande.addActionListener(e -> new Form_Commande().setVisible(true));
		mnNewMenu.add(mntmCommande);

		JMenuItem mntmProduit = new JMenuItem("Gestion Produit");
		mntmProduit.addActionListener(e -> new Form_Produit().setVisible(true));
		mnNewMenu.add(mntmProduit);

		JMenuItem mntmNewUI = new JMenuItem("Nouvelle interface (liste & CRUD)");
		mntmNewUI.addActionListener(e -> new view_v1.MainFrame().setVisible(true));
		mnNewMenu.add(mntmNewUI);

		JMenuItem mntmFermer = new JMenuItem("Fermer");
		mntmFermer.addActionListener(e -> System.exit(0));
		mnNewMenu.add(mntmFermer);

		setJMenuBar(menuBar);
	}
}
