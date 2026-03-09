import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class Supplier {
    private int id;
    private String name;
    private String contact;
    private String email;

    public Supplier(int id, String name, String contact, String email) {
        this.id = id;
        this.name = name;
        this.contact = contact;
        this.email = email;
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getContact() {
        return contact;
    }

    public String getEmail() {
        return email;
    }

    @Override
    public String toString() {
        return name; // Useful for dropdowns
    }
}
