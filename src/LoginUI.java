import javax.swing.*;
import java.awt.*;

public class LoginUI extends JFrame {
    private JTextField txtUser;
    private JPasswordField txtPass;
    private JButton btnLogin;

    public LoginUI() {
        // 1. main composition of Window
        setTitle("CityStyle Footwear - Secure Login");
        setSize(400, 280);
        setLayout(new GridLayout(4, 1, 10, 10));
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        // 2. Making of UI parts
        JPanel panel1 = new JPanel(new FlowLayout());
        panel1.add(new JLabel("Username: "));
        txtUser = new JTextField(15);
        panel1.add(txtUser);

        JPanel panel2 = new JPanel(new FlowLayout());
        panel2.add(new JLabel("Password: "));
        txtPass = new JPasswordField(15);
        panel2.add(txtPass);

        btnLogin = new JButton("Login Now");
        btnLogin.setBackground(new Color(46, 204, 113));
        btnLogin.setForeground(Color.WHITE);
        btnLogin.setFont(new Font("Arial", Font.BOLD, 14));

        add(new JLabel("Enter Credentials to Access POS System", SwingConstants.CENTER));
        add(panel1);
        add(panel2);
        add(btnLogin);

        //  ActionListener  (Navigation Logic)
        btnLogin.addActionListener(e -> {
            String user = txtUser.getText();
            String pass = new String(txtPass.getPassword());

            UserDAO dao = new UserDAO();
            User loggedUser = dao.login(user, pass);

            if (loggedUser != null) {
                JOptionPane.showMessageDialog(this, "Login Successful! Role: " + loggedUser.getRole());

                this.dispose();

                // By using this logic , system identify the if logging is manager or casher
                if (loggedUser.getRole().equalsIgnoreCase("Manager")) {
                    // If loggin is Manager it goes Administrative Dashboard
                    new ManagerDashboardUI();
                } else if (loggedUser.getRole().equalsIgnoreCase("Cashier")) {
                    // when logging is casher it goes to casherDashboard
                    new CashierDashboardUI();
                }
            } else {
                JOptionPane.showMessageDialog(this, "Invalid Username or Password!", "Login Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        setVisible(true);
    }

    public static void main(String[] args) {
        new LoginUI();
    }
}