public class Item {
    private String imagePath;
    private String name;
    private String seller;
    private double price;
    private int quantity;

    // Default constructor: sets quantity to 1 when adding a new item to the cart
    public Item(String imagePath, String name, String seller, double price) {
        this.imagePath = imagePath;
        this.name = name;
        this.seller = seller;
        this.price = price;
        this.quantity = 1;
    }

    // Overloaded constructor: used when loading an item with a saved quantity from file
    public Item(String imagePath, String name, String seller, double price, int quantity) {
        this.imagePath = imagePath;
        this.name = name;
        this.seller = seller;
        this.price = price;
        this.quantity = Math.max(1, quantity);
    }

    // Getters
    public String getImagePath() { return imagePath; }
    public String getName() { return name; }
    public String getSeller() { return seller; }
    public double getPrice() { return price; }
    public int getQuantity() { return quantity; }

    // Setters / Helpers for Cart
    public void setQuantity(int quantity) {
        if (quantity > 0) {
            this.quantity = quantity;
        }
    }

    public void incrementQuantity() {
        this.quantity++;
    }

    public void decrementQuantity() {
        if (this.quantity > 0) {
            this.quantity--;
        }
    }

    // Computes total price for this item (unit price * quantity)
    public double getTotalPrice() {
        return price * quantity;
    }
}