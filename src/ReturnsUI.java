import javax.swing.*;
import java.awt.*;

public class ReturnsUI extends JFrame {
    // 1.  UI context- with 4 identifers
    private JTextField txtModel, txtBrand, txtSize, txtColor, txtQty;
    private JButton btnApprove;

    public ReturnsUI() {
        // Window
        setTitle("CityStyle - Precise Return Approval System");
        setSize(450, 500);
        setLayout(new GridLayout(7, 2, 10, 10)); // පේළි 7ක් දක්වා layout එක වැඩි කළා
        setLocationRelativeTo(null);

        // 2. UI  - Labels ,TextFields
        add(new JLabel("Shoe Model:"));
        txtModel = new JTextField(); add(txtModel);

        add(new JLabel("Brand:"));
        txtBrand = new JTextField(); add(txtBrand);

        add(new JLabel("Size / Range:"));
        txtSize = new JTextField(); add(txtSize);

        add(new JLabel("Color:"));
        txtColor = new JTextField(); add(txtColor);

        add(new JLabel("Return Quantity:"));
        txtQty = new JTextField(); add(txtQty);

        // 3. Approval Button
        btnApprove = new JButton("Approve & Sync Inventory");
        btnApprove.setBackground(new Color(155, 89, 182)); // Purple Theme
        btnApprove.setForeground(Color.WHITE);
        btnApprove.setFont(new Font("Arial", Font.BOLD, 14));

        btnApprove.addActionListener(e -> {
            try {
                // UI
                String model = txtModel.getText();
                String brand = txtBrand.getText();
                String size = txtSize.getText();
                String color = txtColor.getText();
                String qtyStr = txtQty.getText();

                // (Validation)
                if (model.isEmpty() || brand.isEmpty() || size.isEmpty() || color.isEmpty() || qtyStr.isEmpty()) {
                    JOptionPane.showMessageDialog(this, "Please fill all fields to identify the exact shoe.");
                    return;
                }

                int qty = Integer.parseInt(qtyStr);
                ShoeDAO dao = new ShoeDAO();

                // 4.  processReturn
                if (dao.processReturn(model, brand, size, color, qty)) {
                    JOptionPane.showMessageDialog(this, "Stock Successfully Reconciled for " + model + "!");

                    // Cross-Window Sync
                    for (Window window : Window.getWindows()) {
                        if (window instanceof ViewShoesUI) {
                            ((ViewShoesUI) window).loadTableData(); // auto refresh
                        }
                    }

                    this.dispose(); // close the window after work done
                } else {
                    JOptionPane.showMessageDialog(this, "Error: Exact shoe not found! Please check Model, Brand, Size, and Color.");
                }
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Invalid quantity. Please enter a numeric value.");
            }
        });

        add(new JLabel(""));
        add(btnApprove);

        setVisible(true);
    }
}