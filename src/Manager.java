//  Data inherit from the user class (Inheritance)
public class Manager extends User {
    public Manager(int userID, String username, String password) {
        super(userID, username, password, "Manager");
    }

    // only manager fetures are in this
    public void updatePrice() {
        System.out.println("Manager can update prices.");
    }
}