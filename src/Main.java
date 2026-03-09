public class Main {
    public static void main(String[] args) {
        // 1. Making new shoe object
        Shoe testShoe = new Shoe(1, "Air Max", "Nike", "10", "Black", 12500.00, 0.0, 15);

        // 2.Entering new data to dataBase
        ShoeDAO dao = new ShoeDAO();
        if (dao.addShoe(testShoe)) {
            System.out.println("Success: Shoe added to CityStyle Database!");
        } else {
            System.out.println("Failure: Could not add shoe.");
        }
    }
}