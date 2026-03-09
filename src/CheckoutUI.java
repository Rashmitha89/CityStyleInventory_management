import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class CheckoutUI extends JFrame {
    private JTable productTable;
    private DefaultTableModel productModel;
    private JTable cartTable;
    private DefaultTableModel cartModel;
    private JTextField txtSearch;
    private JLabel lblTotal;
    private double grandTotal = 0.0;
    private double discountAmount = 0.0; // Store approved discount
    private int currentRequestId = -1;
    private Timer pollerTimer;

    // Cart data structure to hold items before checkout
    private List<CartItem> cartItems = new ArrayList<>();

    public CheckoutUI() {
        setTitle("CityStyle Footwear - Checkout Terminal");
        setSize(1000, 600);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        // --- Left Panel: Product Selection ---
        JPanel leftPanel = new JPanel(new BorderLayout(5, 5));
        leftPanel.setBorder(BorderFactory.createTitledBorder("Product Selection"));

        // Search Bar & Refresh
        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        searchPanel.add(new JLabel("Search:"));
        txtSearch = new JTextField(15);
        JButton btnSearch = new JButton("Search");

        JButton btnRefresh = new JButton("Refresh Stock");
        btnRefresh.setBackground(new Color(52, 73, 94)); // Dark Blue/Grey
        btnRefresh.setForeground(Color.WHITE);
        btnRefresh.addActionListener(e -> loadProductData(txtSearch.getText()));

        searchPanel.add(txtSearch);
        searchPanel.add(btnSearch);
        searchPanel.add(btnRefresh);
        leftPanel.add(searchPanel, BorderLayout.NORTH);

        // Product Table
        String[] productCols = { "ID", "Model", "Brand", "Color", "Size", "Price", "Stock" };
        productModel = new DefaultTableModel(productCols, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        productTable = new JTable(productModel);
        productTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        leftPanel.add(new JScrollPane(productTable), BorderLayout.CENTER);

        // Add to Cart Section
        JPanel addToCartPanel = new JPanel();
        JButton btnAddToCart = new JButton("Add to Cart");
        btnAddToCart.setBackground(new Color(46, 204, 113));
        btnAddToCart.setForeground(Color.WHITE);
        addToCartPanel.add(btnAddToCart);
        leftPanel.add(addToCartPanel, BorderLayout.SOUTH);

        // --- Right Panel: Cart & Checkout ---
        JPanel rightPanel = new JPanel(new BorderLayout(5, 5));
        rightPanel.setBorder(BorderFactory.createTitledBorder("Cart / Bill"));
        rightPanel.setPreferredSize(new Dimension(400, 0));

        // Cart Table
        String[] cartCols = { "Model", "Brand", "Price", "Qty", "Total" };
        cartModel = new DefaultTableModel(cartCols, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        cartTable = new JTable(cartModel);
        rightPanel.add(new JScrollPane(cartTable), BorderLayout.CENTER);

        // Checkout & Total Section
        JPanel checkoutPanel = new JPanel(new GridLayout(4, 1, 5, 5));
        checkoutPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        lblTotal = new JLabel("Grand Total: LKR 0.00", SwingConstants.RIGHT);
        lblTotal.setFont(new Font("Arial", Font.BOLD, 16));

        JButton btnRemove = new JButton("Remove Selected Item");
        JButton btnCheckout = new JButton("Checkout & Print Bill");
        btnCheckout.setBackground(new Color(52, 152, 219));
        btnCheckout.setForeground(Color.WHITE);
        btnCheckout.setFont(new Font("Arial", Font.BOLD, 14));

        checkoutPanel.add(btnRemove);
        checkoutPanel.add(new JSeparator());
        checkoutPanel.add(lblTotal);
        checkoutPanel.add(btnCheckout);
        rightPanel.add(checkoutPanel, BorderLayout.SOUTH);

        // --- Split Pane for Layout ---
        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, leftPanel, rightPanel);
        splitPane.setResizeWeight(0.6);
        add(splitPane, BorderLayout.CENTER);

        // --- Bottom Panel: Manager Actions ---
        JPanel managerPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton btnAuthReturn = new JButton("Authorize Returns/Exchanges");
        JButton btnOverrideDiscount = new JButton("Override Discounts");

        btnAuthReturn.setBackground(new Color(231, 76, 60)); // Reddish
        btnAuthReturn.setForeground(Color.WHITE);
        btnOverrideDiscount.setBackground(new Color(230, 126, 34)); // Orange
        btnOverrideDiscount.setForeground(Color.WHITE);

        managerPanel.add(new JLabel("Manager Actions: "));
        managerPanel.add(btnAuthReturn);
        managerPanel.add(btnOverrideDiscount);
        add(managerPanel, BorderLayout.SOUTH);

        // --- Action Listeners ---

        // Load Initial Data
        loadProductData("");

        // Search Action
        btnSearch.addActionListener(e -> loadProductData(txtSearch.getText()));

        // Add to Cart Action
        btnAddToCart.addActionListener(e -> addToCart());

        // Remove from Cart Action
        btnRemove.addActionListener(e -> removeFromCart());

        // Checkout Action
        btnCheckout.addActionListener(e -> processCheckout());

        // Manager Button Actions
        btnAuthReturn.addActionListener(e -> {
            int selectedRow = productTable.getSelectedRow();
            if (selectedRow == -1) {
                JOptionPane.showMessageDialog(this,
                        "Please select the shoe being returned from the Product list first.");
                return;
            }
            int shoeId = (int) productModel.getValueAt(selectedRow, 0);

            String q = JOptionPane.showInputDialog(this, "Enter Return Quantity:");
            if (q == null || q.trim().isEmpty())
                return;
            try {
                double qty = Double.parseDouble(q);
                requestApproval("RETURN", qty, shoeId);
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Invalid Quantity");
            }
        });
        btnOverrideDiscount.addActionListener(e -> requestApproval("DISCOUNT", 0.0, 0));

        setVisible(true);
    }

    private void loadProductData(String keyword) {
        productModel.setRowCount(0);
        ShoeDAO dao = new ShoeDAO();
        List<Shoe> shoes = keyword.isEmpty() ? dao.getAllShoes() : dao.searchShoes(keyword);

        for (Shoe s : shoes) {
            productModel.addRow(new Object[] {
                    s.getShoeID(),
                    s.getModel(),
                    s.getBrand(),
                    s.getColor(),
                    s.getSizeRange(),
                    s.getPrice(),
                    s.getStockCount()
            });
        }
    }

    private void addToCart() {
        int selectedRow = productTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select a shoe to add.");
            return;
        }

        // Get Product Details
        int id = (int) productModel.getValueAt(selectedRow, 0);
        String model = (String) productModel.getValueAt(selectedRow, 1);
        String brand = (String) productModel.getValueAt(selectedRow, 2);
        double price = (double) productModel.getValueAt(selectedRow, 5);
        int currentStock = (int) productModel.getValueAt(selectedRow, 6);

        // Ask for Quantity
        String qtyStr = JOptionPane.showInputDialog(this, "Enter Quantity:");
        if (qtyStr == null || qtyStr.trim().isEmpty())
            return;

        try {
            int qty = Integer.parseInt(qtyStr);
            if (qty <= 0) {
                JOptionPane.showMessageDialog(this, "Quantity must be positive.");
                return;
            }
            if (qty > currentStock) {
                JOptionPane.showMessageDialog(this, "Insufficient Stock! Available: " + currentStock);
                return;
            }

            // Check if already in cart
            boolean alreadyInCart = false;
            for (CartItem item : cartItems) {
                if (item.shoeId == id) {
                    if (item.quantity + qty > currentStock) {
                        JOptionPane.showMessageDialog(this, "Cannot add more. Total quantity exceeds stock.");
                        return;
                    }
                    item.quantity += qty;
                    item.total = item.quantity * item.price;
                    alreadyInCart = true;
                    break;
                }
            }

            if (!alreadyInCart) {
                CartItem item = new CartItem(id, model, brand, price, qty);
                cartItems.add(item);
            }

            refreshCartTable();

        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Invalid quantity.");
        }
    }

    private void removeFromCart() {
        int selectedRow = cartTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Select an item to remove.");
            return;
        }
        cartItems.remove(selectedRow);
        refreshCartTable();
    }

    private void refreshCartTable() {
        cartModel.setRowCount(0);
        grandTotal = 0.0;
        for (CartItem item : cartItems) {
            cartModel.addRow(new Object[] {
                    item.model,
                    item.brand,
                    item.price,
                    item.quantity,
                    item.total
            });
            grandTotal += item.total;
        }

        double finalTotal = Math.max(0, grandTotal - discountAmount);
        lblTotal.setText("<html>Grand Total: LKR " + String.format("%.2f", grandTotal) +
                "<br><font color='red'>Discount: -LKR " + String.format("%.2f", discountAmount) + "</font>" +
                "<br><font color='blue'>Net Total: LKR " + String.format("%.2f", finalTotal) + "</font></html>");
    }

    private void processCheckout() {
        if (cartItems.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Cart is empty!");
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this,
                "Confirm Checkout for LKR " + String.format("%.2f", grandTotal) + "?",
                "Confirm Sale", JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {
            ShoeDAO dao = new ShoeDAO();
            boolean errorOccurred = false;

            for (CartItem item : cartItems) {
                if (!dao.reduceStock(item.shoeId, item.quantity)) {
                    errorOccurred = true;
                    JOptionPane.showMessageDialog(this, "Error updating stock for: " + item.model);
                }
            }

            if (!errorOccurred) {
                JOptionPane.showMessageDialog(this, "Checkout Successful! Inventory Updated.");
                cartItems.clear();
                refreshCartTable();
                loadProductData(""); // Refresh stock levels in product table
            }
        }
    }

    private void requestApproval(String type, double initialValue, int shoeId) {
        RequestDAO dao = new RequestDAO();
        currentRequestId = dao.createRequest(type, initialValue, shoeId);

        if (currentRequestId != -1) {
            // Show immediate confirmation to user, non-blocking flow
            JOptionPane.showMessageDialog(this,
                    "Request Successfully Sent to Manager!\nStay calm, Manager will approve this shortly.");

            // Start background polling
            if (pollerTimer != null && pollerTimer.isRunning()) {
                pollerTimer.stop();
            }

            pollerTimer = new Timer(2000, e -> {
                RequestDAO.Request req = dao.getRequest(currentRequestId);
                if (req != null) {
                    if ("APPROVED".equals(req.status)) {
                        pollerTimer.stop();
                        if ("DISCOUNT".equals(type)) {
                            discountAmount = req.value;
                            refreshCartTable();
                            JOptionPane.showMessageDialog(this, "Manager Approved Discount: LKR " + discountAmount);
                        } else {
                            JOptionPane.showMessageDialog(this, "Return Authorized by Manager! Stock updated.");
                            loadProductData(txtSearch.getText()); // Auto-refresh stock
                        }
                    } else if ("REJECTED".equals(req.status)) {
                        pollerTimer.stop();
                        JOptionPane.showMessageDialog(this, "Request Rejected by Manager.");
                    }
                }
            });
            pollerTimer.start();

        } else {
            JOptionPane.showMessageDialog(this, "Failed to create request.");
        }
    }

    // --- Inner Class for Cart Item ---
    private static class CartItem {
        int shoeId;
        String model;
        String brand;
        double price;
        int quantity;
        double total;

        public CartItem(int shoeId, String model, String brand, double price, int quantity) {
            this.shoeId = shoeId;
            this.model = model;
            this.brand = brand;
            this.price = price;
            this.quantity = quantity;
            this.total = price * quantity;
        }
    }

    public static void main(String[] args) {
        new CheckoutUI();
    }
}
