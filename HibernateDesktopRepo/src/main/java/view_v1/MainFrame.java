package view_v1;

import java.awt.BorderLayout;
import java.awt.EventQueue;

import javax.swing.JFrame;
import javax.swing.JTabbedPane;


public class MainFrame extends JFrame {

	private static final long serialVersionUID = 1L;

	public static void main(String[] args) {
		EventQueue.invokeLater(() -> {
			try {
				MainFrame frame = new MainFrame();
				frame.setVisible(true);
			} catch (Exception e) {
				e.printStackTrace();
			}
		});
	}

	public MainFrame() {
		setTitle("Gestion Commerciale");
		setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		setBounds(80, 50, 900, 550);
		getContentPane().setLayout(new BorderLayout());

		JTabbedPane tabs = new JTabbedPane();
		tabs.addTab("Clients", new ClientsPanel());
		tabs.addTab("Produits", new ProductsPanel());
		tabs.addTab("Commandes", new OrdersPanel());
		tabs.addTab("Stock", new StockPanel());
		tabs.addTab("Paiements", new PaymentsPanel());
		tabs.addTab("Prêts", new LoansPanel());

		getContentPane().add(tabs, BorderLayout.CENTER);
	}
}
