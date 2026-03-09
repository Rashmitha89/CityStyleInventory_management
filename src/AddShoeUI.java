import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class AddShoeUI extends JFrame {
    // 1. UI Components - Size for size ,color and new fields
    private JTextField txtModel, txtBrand, txtPrice, txtStock, txtSize, txtColor, txtPromoPrice;
    private JButton btnAdd, btnView;

    public AddShoeUI() {
        setTitle("CityStyle Footwear - Inventory Management (Manager)");
        setSize(500, 500); // size of the window
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);

        setLayout(new BorderLayout(10, 10));

        // 9 rows grid layout (fields and buttons)
        JPanel panel = new JPanel(new GridLayout(9, 2, 10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // 4.adding new Labels and textfilds to form
        panel.add(new JLabel("Shoe Model:"));
        txtModel = new JTextField();
        panel.add(txtModel);

        panel.add(new JLabel("Brand:"));
        txtBrand = new JTextField();
        panel.add(txtBrand);

        panel.add(new JLabel("Size / Range:"));
        txtSize = new JTextField();
        panel.add(txtSize);

        panel.add(new JLabel("Color:"));
        txtColor = new JTextField();
        panel.add(txtColor);

        panel.add(new JLabel("Price (LKR):"));
        txtPrice = new JTextField();
        panel.add(txtPrice);

        panel.add(new JLabel("Stock Quantity:"));
        txtStock = new JTextField();
        panel.add(txtStock);

        panel.add(new JLabel("Promotional Price (Optional):"));
        txtPromoPrice = new JTextField("0.0");
        panel.add(txtPromoPrice);

        // Buttons Panel code
        JPanel buttonPanel = new JPanel(new FlowLayout());
        btnAdd = new JButton("Add Shoe to System");
        btnAdd.setBackground(new Color(46, 204, 113));
        btnAdd.setForeground(Color.WHITE);

        btnView = new JButton("View & Search Inventory");
        btnView.setBackground(new Color(52, 152, 219));
        btnView.setForeground(Color.WHITE);

        buttonPanel.add(btnAdd);
        buttonPanel.add(btnView);

        // Action Listeners
        btnAdd.addActionListener(e -> saveData());
        btnView.addActionListener(e -> new ViewShoesUI(true));

        add(panel, BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);

        setVisible(true);
    }

    private void saveData() {
        try {
            // ganining the all data from UI
            String model = txtModel.getText();
            String brand = txtBrand.getText();
            String size = txtSize.getText();
            String color = txtColor.getText();

            if (model.isEmpty() || brand.isEmpty() || size.isEmpty() || color.isEmpty()) {
                JOptionPane.showMessageDialog(this, "All fields are required!");
                return;
            }

            double price = Double.parseDouble(txtPrice.getText());
            if (price < 0) {
                JOptionPane.showMessageDialog(this, "Price cannot be negative!");
                return;
            }

            int stock = Integer.parseInt(txtStock.getText());
            if (stock < 1) {
                JOptionPane.showMessageDialog(this, "Minimum stock must be 1 to add a new shoe!");
                return;
            }

            double promoPrice = 0.0;
            String promoText = txtPromoPrice.getText().trim();
            if (!promoText.isEmpty()) {
                promoPrice = Double.parseDouble(promoText);
                if (promoPrice < 0) {
                    JOptionPane.showMessageDialog(this, "Promotional Price cannot be negative!");
                    return;
                }
            }

            // for making new shoeObject item
            Shoe newShoe = new Shoe(0, model, brand, size, color, price, promoPrice, stock);
            ShoeDAO dao = new ShoeDAO();

            if (dao.addShoe(newShoe)) {
                JOptionPane.showMessageDialog(this, "Success: Shoe added successfully!");
                clearFields();
            }

        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Invalid input! Price, Stock, and Promotional Price must be numbers.");
        }
    }

    private void clearFields() {
        txtModel.setText("");
        txtBrand.setText("");
        txtSize.setText("");
        txtColor.setText("");
        txtPrice.setText("");
        txtStock.setText("");
        txtPromoPrice.setText("0.0");
    }

    public static void main(String[] args) {
        // comand for starting the UI
        new AddShoeUI();
    }
}
