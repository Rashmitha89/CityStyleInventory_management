import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class ManagerRequestsUI extends JFrame {
    private JTable table;
    private DefaultTableModel model;
    private RequestDAO dao;

    public ManagerRequestsUI() {
        dao = new RequestDAO();

        setTitle("Manager Requests - Approvals & Overrides");
        setSize(700, 450);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        // Header
        JLabel header = new JLabel("Pending Requests", SwingConstants.CENTER);
        header.setFont(new Font("Arial", Font.BOLD, 20));
        header.setBorder(BorderFactory.createEmptyBorder(10, 0, 10, 0));
        add(header, BorderLayout.NORTH);

        // Table
        String[] cols = { "ID", "Type", "Status", "Note" };
        model = new DefaultTableModel(cols, 0);
        table = new JTable(model);
        add(new JScrollPane(table), BorderLayout.CENTER);

        // Buttons
        JPanel btnPanel = new JPanel();
        JButton btnApprove = new JButton("Approve / Accept");
        JButton btnReject = new JButton("Reject");
        JButton btnRefresh = new JButton("Refresh");

        btnApprove.setBackground(new Color(46, 204, 113));
        btnApprove.setForeground(Color.WHITE);
        btnReject.setBackground(new Color(231, 76, 60));
        btnReject.setForeground(Color.WHITE);

        btnPanel.add(btnRefresh);
        btnPanel.add(btnApprove);
        btnPanel.add(btnReject);
        add(btnPanel, BorderLayout.SOUTH);

        // Events
        btnRefresh.addActionListener(e -> loadRequests());

        btnApprove.addActionListener(e -> processRequest("APPROVED"));
        btnReject.addActionListener(e -> processRequest("REJECTED"));

        loadRequests();
        setVisible(true);
    }

    private void loadRequests() {
        model.setRowCount(0);
        for (RequestDAO.Request r : dao.getPendingRequests()) {
            String note = "";
            if ("RETURN".equals(r.type)) {
                note = "Qty: " + (int) r.value;
            } else if ("DISCOUNT".equals(r.type) && r.value > 0) {
                note = "Discount: " + r.value;
            }
            model.addRow(new Object[] { r.id, r.type, r.status, note });
        }
    }

    private void processRequest(String newStatus) {
        int selectedRow = table.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select a request to process.");
            return;
        }

        int requestId = (int) model.getValueAt(selectedRow, 0);
        RequestDAO.Request req = dao.getRequest(requestId);

        if (req == null) {
            JOptionPane.showMessageDialog(this, "Error: Request not found.");
            loadRequests();
            return;
        }

        double approvedValue = req.value; // Default to existing value (e.g. qty)

        if ("APPROVED".equals(newStatus)) {
            if ("DISCOUNT".equals(req.type)) {
                String input = JOptionPane.showInputDialog(this, "Enter Authorized Discount Amount (LKR):");
                if (input == null || input.trim().isEmpty())
                    return;

                try {
                    approvedValue = Double.parseDouble(input);
                    if (approvedValue < 0) {
                        JOptionPane.showMessageDialog(this, "Discount cannot be negative.");
                        return;
                    }
                } catch (NumberFormatException ex) {
                    JOptionPane.showMessageDialog(this, "Invalid amount entered.");
                    return;
                }
            } else if ("RETURN".equals(req.type)) {
                int confirm = JOptionPane.showConfirmDialog(this,
                        "Are you sure you want to authorize this return?\nQty: " + (int) req.value,
                        "Confirm Return Authorization", JOptionPane.YES_NO_OPTION);
                if (confirm != JOptionPane.YES_OPTION)
                    return;

                // --- AUTO RESTOCK LOGIC ---
                ShoeDAO shoeDao = new ShoeDAO();
                if (shoeDao.increaseStock(req.shoeId, (int) req.value)) {
                    JOptionPane.showMessageDialog(this, "Stock automatically restocked.");
                } else {
                    JOptionPane.showMessageDialog(this, "Error updating stock automatically.");
                }
            }
        }

        if (dao.updateRequest(requestId, newStatus, approvedValue)) {
            JOptionPane.showMessageDialog(this, "Request " + newStatus + " successfully.");
            loadRequests();
        } else {
            JOptionPane.showMessageDialog(this, "Error updating request status.");
        }
    }
}
