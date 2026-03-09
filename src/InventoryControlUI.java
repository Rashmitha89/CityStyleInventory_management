import javax.swing.*;
import java.awt.*;

public class InventoryControlUI extends JFrame {
    private JTextField txtModel, txtNewStock;

    public InventoryControlUI() {
        setTitle("Stock Adjustments & Controls");
        setSize(400, 250);
        setLayout(new GridLayout(4, 2, 10, 10));
        setLocationRelativeTo(null);

        add(new JLabel("Shoe Model:"));
        txtModel = new JTextField(); add(txtModel);

        add(new JLabel("Manual Stock Level:"));
        txtNewStock = new JTextField(); add(txtNewStock);

        JButton btnAdjust = new JButton("Update Stock Level");
        btnAdjust.setBackground(new Color(46, 204, 113)); // Green
        btnAdjust.setForeground(Color.WHITE);

        btnAdjust.addActionListener(e -> {
            String model = txtModel.getText();
            int stock = Integer.parseInt(txtNewStock.getText());
            if (new ShoeDAO().adjustStockLevel(model, stock)) {
                JOptionPane.showMessageDialog(this, "Inventory Manual Adjustment Success!");
            }
        });

        add(new JLabel("")); add(btnAdjust);
        setVisible(true);
    }
}