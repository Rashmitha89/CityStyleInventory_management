import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class SupplierManagementUI extends JDialog {
    private JTable table;
    private DefaultTableModel tableModel;
    private JTextField txtName, txtContact, txtEmail;
    private SupplierDAO dao;
    private boolean selectionMode = false;
    private Supplier selectedSupplier = null;

    public SupplierManagementUI(Frame owner, boolean selectionMode) {
        super(owner, "Supplier Management", true); // Modal dialog
        this.selectionMode = selectionMode;
        this.dao = new SupplierDAO();
        setSize(700, 500);
        setLocationRelativeTo(owner);
        setLayout(new BorderLayout(10, 10));

        // Top Panel: Add New Supplier
        JPanel topPanel = new JPanel(new GridLayout(4, 2, 5, 5));
        topPanel.setBorder(BorderFactory.createTitledBorder("Add New Supplier"));

        topPanel.add(new JLabel("Company Name:"));
        txtName = new JTextField();
        topPanel.add(txtName);

        topPanel.add(new JLabel("Contact No:"));
        txtContact = new JTextField();
        topPanel.add(txtContact);

        topPanel.add(new JLabel("Email Address:"));
        txtEmail = new JTextField();
        topPanel.add(txtEmail);

        JButton btnAdd = new JButton("Add Supplier");
        btnAdd.setBackground(new Color(46, 204, 113));
        btnAdd.setForeground(Color.WHITE);
        topPanel.add(new JLabel("")); // Spacer
        topPanel.add(btnAdd);

        add(topPanel, BorderLayout.NORTH);

        // Center: Table
        String[] columns = { "ID", "Name", "Contact", "Email" };
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        table = new JTable(tableModel);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        add(new JScrollPane(table), BorderLayout.CENTER);

        // Bottom: Selection Button (if in selection mode)
        if (selectionMode) {
            JButton btnSelect = new JButton("Select Supplier for Restock");
            btnSelect.setBackground(new Color(52, 152, 219));
            btnSelect.setForeground(Color.WHITE);
            btnSelect.addActionListener(e -> selectAndClose());
            add(btnSelect, BorderLayout.SOUTH);
        }

        // Load Data
        loadData();

        // Listeners
        btnAdd.addActionListener(e -> addSupplier());

        setVisible(true);
    }

    private void loadData() {
        tableModel.setRowCount(0);
        List<Supplier> list = dao.getAllSuppliers();
        for (Supplier s : list) {
            tableModel.addRow(new Object[] { s.getId(), s.getName(), s.getContact(), s.getEmail() });
        }
    }

    private void addSupplier() {
        String name = txtName.getText().trim();
        String contact = txtContact.getText().trim();
        String email = txtEmail.getText().trim();

        if (name.isEmpty() || contact.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Name and Contact are required.");
            return;
        }

        if (dao.addSupplier(new Supplier(0, name, contact, email))) {
            JOptionPane.showMessageDialog(this, "Supplier Added Successfully!");
            txtName.setText("");
            txtContact.setText("");
            txtEmail.setText("");
            loadData();
        } else {
            JOptionPane.showMessageDialog(this, "Failed to add supplier.");
        }
    }

    private void selectAndClose() {
        int row = table.getSelectedRow();
        if (row != -1) {
            int id = (int) tableModel.getValueAt(row, 0);
            String name = (String) tableModel.getValueAt(row, 1);
            String contact = (String) tableModel.getValueAt(row, 2);
            String email = (String) tableModel.getValueAt(row, 3);
            selectedSupplier = new Supplier(id, name, contact, email);
            dispose();
        } else {
            JOptionPane.showMessageDialog(this, "Please select a supplier.");
        }
    }

    public Supplier getSelectedSupplier() {
        return selectedSupplier;
    }
}
