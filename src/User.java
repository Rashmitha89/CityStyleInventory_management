public class User {
    private int userID;
    private String username;
    private String password;
    private String role; // 'Manager' හෝ 'Cashier'

    public User(int userID, String username, String password, String role) {
        this.userID = userID;
        this.username = username;
        this.password = password;
        this.role = role;
    }

    // Getters
    public String getUsername() { return username; }
    public String getRole() { return role; }
    public String getPassword() { return password; }
}