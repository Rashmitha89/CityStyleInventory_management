import javax.swing.*;
import java.awt.*;

public class CashierDashboardUI extends JFrame {

    public CashierDashboardUI() {
        // 1. Basic structure of Window
        setTitle("CityStyle Footwear - Cashier Dashboard");
        setSize(500, 400);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(15, 15));

        // 2. Header
        JLabel lblHeader = new JLabel("Cashier Terminal", SwingConstants.CENTER);
        lblHeader.setFont(new Font("Arial", Font.BOLD, 22));
        lblHeader.setBorder(BorderFactory.createEmptyBorder(20, 0, 10, 0));
        add(lblHeader, BorderLayout.NORTH);

        // 3. Menu Panel (for 3 buttons)
        JPanel menuPanel = new JPanel(new GridLayout(1, 3, 10, 10)); // Changed to 3 columns
        menuPanel.setBorder(BorderFactory.createEmptyBorder(30, 20, 40, 20));

        // --- Button 1: Search & View Stock ---
        JButton btnView = new JButton("<html><center>Check Stock<br><small>Search Inventory</small></center></html>");
        btnView.setBackground(new Color(52, 152, 219)); // blue
        btnView.setForeground(Color.WHITE);
        btnView.addActionListener(e -> new ViewShoesUI(false));

        // --- Button 2: Add New Shoe ---
        JButton btnAdd = new JButton("<html><center>Add New Shoe<br><small>Update Categories</small></center></html>");
        btnAdd.setBackground(new Color(46, 204, 113)); // green
        btnAdd.setForeground(Color.WHITE);
        btnAdd.addActionListener(e -> new AddShoeUI());

        // --- Button 3: New Sale / Checkout ---
        JButton btnSale = new JButton("<html><center>New Sale<br><small>Process Checkout</small></center></html>");
        btnSale.setBackground(new Color(155, 89, 182)); // Purple
        btnSale.setForeground(Color.WHITE);
        btnSale.addActionListener(e -> new CheckoutUI());

        menuPanel.add(btnView);
        menuPanel.add(btnSale);
        menuPanel.add(btnAdd);

        add(menuPanel, BorderLayout.CENTER);

        // 4. Footer - Logout
        JButton btnLogout = new JButton("Logout");
        btnLogout.addActionListener(e -> {
            this.dispose();
            new LoginUI();
        });
        add(btnLogout, BorderLayout.SOUTH);

        setVisible(true);
    }
}