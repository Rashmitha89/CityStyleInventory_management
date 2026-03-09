public class Shoe {
    // 1. Private Fields (Encapsulation)
    private int shoeID;
    private String model;
    private String brand;
    private String sizeRange;
    private String color;
    private double price;
    private double promotionalPrice; // NEW
    private int stockCount;

    // 2. Constructor (Updated)
    public Shoe(int shoeID, String model, String brand, String sizeRange, String color, double price,
            double promotionalPrice, int stockCount) {
        this.shoeID = shoeID;
        this.model = model;
        this.brand = brand;
        this.sizeRange = sizeRange;
        this.color = color;
        setPrice(price);
        this.promotionalPrice = promotionalPrice;
        this.stockCount = stockCount;
    }

    // 3. Getters (giving data to UI)

    public int getShoeID() {
        return shoeID;
    }

    public String getModel() {
        return model;
    }

    public String getBrand() {
        return brand;
    }

    public String getSizeRange() {
        return sizeRange;
    }

    public String getColor() {
        return color;
    }

    public double getPrice() {
        return price;
    }

    public double getPromotionalPrice() {
        return promotionalPrice;
    } // NEW

    public int getStockCount() {
        return stockCount;
    }

    // 4. Setters (For Changing the data)
    public void setPrice(double price) {
        if (price >= 0) {
            this.price = price;
        } else {
            System.out.println("Error: Price cannot be negative.");
        }
    }

    public void setPromotionalPrice(double promotionalPrice) {
        this.promotionalPrice = promotionalPrice;
    }

    public void setStockCount(int stockCount) {
        this.stockCount = stockCount;
    }
}