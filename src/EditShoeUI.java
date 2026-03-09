import javax.swing.*;
import java.awt.*;

public class EditShoeUI extends JFrame {
    private JTextField txtModel, txtBrand, txtSize, txtColor, txtPrice, txtStock, txtPromoPrice;
    private int shoeID;

    public EditShoeUI(Shoe shoe) {
        this.shoeID = shoe.getShoeID();
        setTitle("Edit Shoe Details - ID: " + shoeID);
        setSize(400, 500);
        setLayout(new GridLayout(8, 2, 10, 10));
        setLocationRelativeTo(null);

        // displaying exist data
        add(new JLabel("Model:"));
        txtModel = new JTextField(shoe.getModel());
        add(txtModel);
        add(new JLabel("Brand:"));
        txtBrand = new JTextField(shoe.getBrand());
        add(txtBrand);
        add(new JLabel("Size:"));
        txtSize = new JTextField(shoe.getSizeRange());
        add(txtSize);
        add(new JLabel("Color:"));
        txtColor = new JTextField(shoe.getColor());
        add(txtColor);
        add(new JLabel("Price:"));
        txtPrice = new JTextField(String.valueOf(shoe.getPrice()));
        add(txtPrice);
        add(new JLabel("Promo Price:"));
        txtPromoPrice = new JTextField(String.valueOf(shoe.getPromotionalPrice()));
        add(txtPromoPrice);
        add(new JLabel("Stock:"));
        txtStock = new JTextField(String.valueOf(shoe.getStockCount()));
        add(txtStock);

        JButton btnUpdate = new JButton("Save Changes");
        btnUpdate.setBackground(new Color(41, 128, 185));
        btnUpdate.setForeground(Color.WHITE);

        btnUpdate.addActionListener(e -> {
            try {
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

                double promoPrice = Double.parseDouble(txtPromoPrice.getText());
                if (promoPrice < 0) {
                    JOptionPane.showMessageDialog(this, "Promotional Price cannot be negative!");
                    return;
                }

                int stock = Integer.parseInt(txtStock.getText());
                if (stock < 0) {
                    JOptionPane.showMessageDialog(this, "Stock cannot be negative!");
                    return;
                }

                Shoe updatedShoe = new Shoe(shoeID, model, brand, size, color, price, promoPrice, stock);

                if (new ShoeDAO().updateShoe(updatedShoe)) {
                    JOptionPane.showMessageDialog(this, "Product Updated!");
                    // reloading the table
                    for (Window w : Window.getWindows()) {
                        if (w instanceof ViewShoesUI)
                            ((ViewShoesUI) w).loadTableData();
                    }
                    this.dispose();
                }
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this,
                        "Invalid input! Price, Stock, and Promotional Price must be numbers.");
            }
        });

        add(new JLabel(""));
        add(btnUpdate);
        setVisible(true);
    }
}