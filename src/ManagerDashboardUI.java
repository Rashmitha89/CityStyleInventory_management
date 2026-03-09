import javax.swing.*;
import java.awt.*;

public class ManagerDashboardUI extends JFrame {

    public ManagerDashboardUI() {
        // Main composition of Window
        setTitle("CityStyle Footwear - Manager Executive Dashboard");
        setSize(750, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(15, 15));

        //  Header
        JLabel lblHeader = new JLabel("Administrative Control Panel", SwingConstants.CENTER);
        lblHeader.setFont(new Font("Arial", Font.BOLD, 26));
        lblHeader.setBorder(BorderFactory.createEmptyBorder(20, 0, 10, 0));
        add(lblHeader, BorderLayout.NORTH);

        //  Main Menu Panel ( 3x2 Grid )
        JPanel menuPanel = new JPanel(new GridLayout(3, 2, 20, 20));
        menuPanel.setBorder(BorderFactory.createEmptyBorder(20, 40, 40, 40));

        // Button 1: User Management
        JButton btnUsers = new JButton(
                "<html><center>User Management<br><small>Create Cashier Accounts</small></center></html>");
        btnUsers.setBackground(new Color(52, 152, 219));
        btnUsers.setForeground(Color.WHITE);
        btnUsers.addActionListener(e -> {
            String name = JOptionPane.showInputDialog(this, "Enter New Cashier Username:");
            String pass = JOptionPane.showInputDialog(this, "Enter Temporary Password:");
            if (name != null && pass != null && !name.isEmpty()) {
                if (new UserDAO().createCashier(name, pass)) {
                    JOptionPane.showMessageDialog(this, "Cashier account created successfully!");
                }
            }
        });

        // Button 2: Add New Stock
        JButton btnAddInventory = new JButton(
                "<html><center>Add New Stock<br><small>Register New Footwear Items</small></center></html>");
        btnAddInventory.setBackground(new Color(46, 204, 113));
        btnAddInventory.setForeground(Color.WHITE);
        btnAddInventory.addActionListener(e -> new AddShoeUI());

        // Button 3: View & Search Inventory
        JButton btnViewSearch = new JButton(
                "<html><center>View & Search Inventory<br><small>Check Live Stock Levels</small></center></html>");
        btnViewSearch.setBackground(new Color(22, 160, 133));
        btnViewSearch.setForeground(Color.WHITE);
        btnViewSearch.addActionListener(e -> new ViewShoesUI(true)); //

        // Button 4: Pricing & Categories
        JButton btnPricing = new JButton(
                "<html><center>Pricing & Categories<br><small>Bulk Updates & Promotions</small></center></html>");
        btnPricing.setBackground(new Color(230, 126, 34));
        btnPricing.setForeground(Color.WHITE);
        btnPricing.addActionListener(e -> new PricingManagementUI());

        // Button 5: Approvals & Returns
        JButton btnReturns = new JButton(
                "<html><center>Requests & Approvals<br><small>View Cashier Requests</small></center></html>");
        btnReturns.setBackground(new Color(155, 89, 182));
        btnReturns.setForeground(Color.WHITE);
        btnReturns.addActionListener(e -> new ManagerRequestsUI());

        // Button 6: Manual Adjustments & Thresholds
        JButton btnAdjust = new JButton(
                "<html><center>Manual Adjustments<br><small>Set Reorder Thresholds</small></center></html>");
        btnAdjust.setBackground(new Color(52, 73, 94));
        btnAdjust.setForeground(Color.WHITE);
        btnAdjust.addActionListener(e -> new InventoryControlUI()); //

        menuPanel.add(btnUsers);
        menuPanel.add(btnAddInventory);
        menuPanel.add(btnViewSearch);
        menuPanel.add(btnPricing);
        menuPanel.add(btnReturns);
        menuPanel.add(btnAdjust);

        add(menuPanel, BorderLayout.CENTER);

        // 4. Footer - Logout
        JButton btnLogout = new JButton("Logout and Exit");
        btnLogout.addActionListener(e -> {
            this.dispose();
            new LoginUI();
        });
        add(btnLogout, BorderLayout.SOUTH);

        setVisible(true);
    }

    public static void main(String[] args) {
        new ManagerDashboardUI();
    }
}