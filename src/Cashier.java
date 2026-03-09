public class Cashier extends User {
    public Cashier(int userID, String username, String password) {
        super(userID, username, password, "Cashier");
    }

    // the features that only can do to casher
    public void generateBill() {
        System.out.println("Cashier can generate bills.");
    }
}