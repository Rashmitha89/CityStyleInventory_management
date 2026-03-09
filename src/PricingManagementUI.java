import javax.swing.*;
import java.awt.*;
import java.util.List;

public class PricingManagementUI extends JFrame {
    private JComboBox<String> cmbBrand;
    private JTextField txtPercentage;

    public PricingManagementUI() {
        setTitle("Pricing & Promotion Management");
        setSize(450, 300);
        setLayout(new GridLayout(5, 2, 10, 10)); // Changed to 5 rows
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        add(new JLabel("Target Brand:"));

        // Fetch brands for dropdown
        cmbBrand = new JComboBox<>();
        loadBrands();
        add(cmbBrand);

        // Action Selection (Increase vs Decrease)
        add(new JLabel("Pricing Action:"));
        JPanel radioPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        JRadioButton rbtnIncrease = new JRadioButton("Increase Price", true);
        JRadioButton rbtnDecrease = new JRadioButton("Decrease (Discount)");
        ButtonGroup grp = new ButtonGroup();
        grp.add(rbtnIncrease);
        grp.add(rbtnDecrease);
        radioPanel.add(rbtnIncrease);
        radioPanel.add(rbtnDecrease);
        add(radioPanel);

        add(new JLabel("Percentage Check (%):"));
        txtPercentage = new JTextField();
        add(txtPercentage);

        JButton btnApply = new JButton("Apply Update");
        btnApply.setBackground(new Color(230, 126, 34));
        btnApply.setForeground(Color.WHITE);

        btnApply.addActionListener(e -> {
            String brand = (String) cmbBrand.getSelectedItem();
            if (brand == null || brand.trim().isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please select a brand.");
                return;
            }

            try {
                double perc = Double.parseDouble(txtPercentage.getText());

                // Logic: Force sign based on radio button
                if (rbtnDecrease.isSelected()) {
                    perc = -Math.abs(perc);
                } else {
                    perc = Math.abs(perc);
                }

                if (new ShoeDAO().updateBulkPricing(brand, perc)) {
                    String type = rbtnDecrease.isSelected() ? "Discount Applied" : "Price Increased";
                    JOptionPane.showMessageDialog(this, "Success: " + type + " for " + brand);
                } else {
                    JOptionPane.showMessageDialog(this, "Update failed. Database error.");
                }
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Invalid percentage value.");
            }
        });

        add(new JLabel(""));
        add(btnApply);

        setVisible(true);
    }

    private void loadBrands() {
        List<String> brands = new ShoeDAO().getUniqueBrands();
        cmbBrand.removeAllItems();
        for (String brand : brands) {
            cmbBrand.addItem(brand);
        }
    }
}