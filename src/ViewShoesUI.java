import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class ViewShoesUI extends JFrame {
    private JTable table;
    private DefaultTableModel tableModel;
    private JTextField txtSearch;
    private boolean isManager;

    public ViewShoesUI(boolean isManager) {
        this.isManager = isManager;
        setTitle("CityStyle Footwear - View & Search Inventory");
        setSize(950, 550); // Edit button එක නිසා ප්‍රමාණය මදක් වැඩි කළා
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);

        setLayout(new BorderLayout(10, 10));

        // upper panel (Search, Refresh and Edit buttons )
        JPanel topPanel = new JPanel();
        topPanel.add(new JLabel("Search Model:"));
        txtSearch = new JTextField(15);
        topPanel.add(txtSearch);

        JButton btnSearch = new JButton("Search");
        topPanel.add(btnSearch);

        // Refresh Button
        JButton btnRefresh = new JButton("Refresh");
        btnRefresh.setBackground(new Color(52, 73, 94));
        btnRefresh.setForeground(Color.WHITE);
        topPanel.add(btnRefresh);

        // Edit Button:selected shoe(Manager Only)
        JButton btnEdit = new JButton("Edit Selected Item");
        btnEdit.setBackground(new Color(241, 196, 15)); // Yellow/Orange color
        btnEdit.setForeground(Color.BLACK);

        if (isManager) {
            topPanel.add(btnEdit);
        }

        // Making tables
        String[] columnNames;
        if (isManager) {
            columnNames = new String[] { "ID", "Model", "Brand", "Color", "Size", "Price", "Promo Price", "Stock",
                    "Action" };
        } else {
            columnNames = new String[] { "ID", "Model", "Brand", "Color", "Size", "Price", "Promo Price", "Stock" };
        }

        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return isManager && column == 8;
            }
        };
        table = new JTable(tableModel);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION); // selection one for each time

        // Setup Button Column
        if (isManager) {
            table.getColumn("Action").setCellRenderer(new ButtonRenderer());
            table.getColumn("Action").setCellEditor(new ButtonEditor(new JCheckBox()));
        }

        JScrollPane scrollPane = new JScrollPane(table);

        add(topPanel, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);

        // data loding
        loadTableData();

        // ActionListener

        // Search Logic
        btnSearch.addActionListener(e -> {
            String keyword = txtSearch.getText();
            List<Shoe> results = new ShoeDAO().searchShoes(keyword);
            updateTable(results);
        });

        // Refresh Logic
        btnRefresh.addActionListener(e -> loadTableData());

        // Edit Logic: editting tables data
        btnEdit.addActionListener(e -> {
            int selectedRow = table.getSelectedRow();
            if (selectedRow != -1) {
                // making shoe object by taking data from table
                int id = (int) tableModel.getValueAt(selectedRow, 0);
                String model = (String) tableModel.getValueAt(selectedRow, 1);
                String brand = (String) tableModel.getValueAt(selectedRow, 2);
                String color = (String) tableModel.getValueAt(selectedRow, 3);
                String size = (String) tableModel.getValueAt(selectedRow, 4);
                double price = Double.parseDouble(tableModel.getValueAt(selectedRow, 5).toString());

                String promoStr = tableModel.getValueAt(selectedRow, 6).toString();
                double promoPrice = promoStr.equals("-") ? 0.0 : Double.parseDouble(promoStr);

                String stockStr = tableModel.getValueAt(selectedRow, 7).toString();
                int stock = 0;
                try {
                    stock = Integer.parseInt(stockStr.split(" ")[0]);
                } catch (Exception ex) {
                    stock = 0;
                }

                Shoe selectedShoe = new Shoe(id, model, brand, size, color, price, promoPrice, stock);

                // Edit Window
                new EditShoeUI(selectedShoe);
            } else {
                JOptionPane.showMessageDialog(this, "Please select a shoe from the table to edit.");
            }
        });

        setVisible(true);
    }

    //loading data (now this public)
    public void loadTableData() {
        List<Shoe> shoes = new ShoeDAO().getAllShoes();
        updateTable(shoes);
    }

    // updating tables
    private void updateTable(List<Shoe> shoes) {
        tableModel.setRowCount(0);
        for (Shoe s : shoes) {
            String stockDisplay = String.valueOf(s.getStockCount());
            String action = "";

            if (s.getStockCount() <= 3) {
                if (isManager) {
                    action = "Restock";
                } else {
                    stockDisplay += " (Restock!)";
                }
            }

            Object[] row;
            if (isManager) {
                row = new Object[] {
                        s.getShoeID(),
                        s.getModel(),
                        s.getBrand(),
                        s.getColor(),
                        s.getSizeRange(),
                        String.format("%.2f", s.getPrice()),
                        s.getPromotionalPrice() > 0 ? String.format("%.2f", s.getPromotionalPrice()) : "-",
                        stockDisplay,
                        action
                };
            } else {
                row = new Object[] {
                        s.getShoeID(),
                        s.getModel(),
                        s.getBrand(),
                        s.getColor(),
                        s.getSizeRange(),
                        String.format("%.2f", s.getPrice()),
                        s.getPromotionalPrice() > 0 ? String.format("%.2f", s.getPromotionalPrice()) : "-",
                        stockDisplay
                };
            }
            tableModel.addRow(row);
        }
    }

    // --- Inner Classes for Button Column ---
    class ButtonRenderer extends JButton implements javax.swing.table.TableCellRenderer {
        public ButtonRenderer() {
            setOpaque(true);
        }

        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus,
                int row, int column) {
            if ("Restock".equals(value)) {
                setText("Restock");
                setBackground(new Color(231, 76, 60));
                setForeground(Color.WHITE);
                return this;
            }
            JLabel lbl = new JLabel("");
            lbl.setOpaque(true);
            lbl.setBackground(table.getBackground());
            return lbl;
        }
    }

    class ButtonEditor extends DefaultCellEditor {
        private String label;
        private JButton button;

        public ButtonEditor(JCheckBox checkBox) {
            super(checkBox);
            button = new JButton();
            button.setOpaque(true);
            button.setBackground(new Color(231, 76, 60));
            button.setForeground(Color.WHITE);
            button.addActionListener(e -> fireEditingStopped());
        }

        public Component getTableCellEditorComponent(JTable table, Object value, boolean isSelected, int row,
                int column) {
            label = (value == null) ? "" : value.toString();
            button.setText(label);
            // Only clickable if it says "Restock"
            button.setEnabled("Restock".equals(label));
            return button;
        }

        public Object getCellEditorValue() {
            if ("Restock".equals(label)) {
                SwingUtilities.invokeLater(() -> {
                    // Pass 'ViewShoesUI.this' as owner
                    SupplierManagementUI ui = new SupplierManagementUI(ViewShoesUI.this, true);
                    Supplier selected = ui.getSelectedSupplier();
                    if (selected != null) {
                        JOptionPane.showMessageDialog(null,
                                "Restock Initiated!\n\nSelected Supplier: " + selected.getName() +
                                        "\nContact: " + selected.getContact() +
                                        "\nEmail: " + selected.getEmail() +
                                        "\n\n(Order sent to processing queue)",
                                "Order Confirmation",
                                JOptionPane.INFORMATION_MESSAGE);
                    }
                });
            }
            return label;
        }
    }

    public static void main(String[] args) {
        new ViewShoesUI(true);
    }
}