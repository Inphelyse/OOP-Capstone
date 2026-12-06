import java.util.ArrayList;

public class CustomerClass extends Person {

    // Stores unique items in the customer's cart (each Item holds its own quantity)
    public ArrayList<Item> cart;

    public CustomerClass(String name, String password, String phoneNum, String address) {
        super(name, password, phoneNum, address);
        this.cart = new ArrayList<>();
    }

    // Finds an item in the cart by matching both product name and seller
    public Item findCartItem(String itemName, String seller) {
        for (int i = 0; i < cart.size(); i++) {
            Item current = cart.get(i);
            if (current.getName().equalsIgnoreCase(itemName)
                    && current.getSeller().equalsIgnoreCase(seller)) {
                return current;
            }
        }
        return null;
    }

    // Adds an item to the cart: if it already exists, just increase its quantity
    public void addToCart(Item newItem) {
        Item existing = findCartItem(newItem.getName(), newItem.getSeller());
        if (existing != null) {
            existing.incrementQuantity();
        } else {
            // Create a fresh copy for the cart so shop cards and cart items stay separate
            Item cartCopy = new Item(
                    newItem.getImagePath(),
                    newItem.getName(),
                    newItem.getSeller(),
                    newItem.getPrice(),
                    newItem.getQuantity()
            );
            cart.add(cartCopy);
        }
    }

    // Increases the quantity of a specific item in the cart by 1
    public void increaseItemQuantity(String itemName, String seller) {
        Item existing = findCartItem(itemName, seller);
        if (existing != null) {
            existing.incrementQuantity();
        }
    }

    // Decreases the quantity by 1, or removes the item if quantity reaches 0
    public void decreaseItemQuantity(String itemName, String seller) {
        for (int i = 0; i < cart.size(); i++) {
            Item current = cart.get(i);
            if (current.getName().equalsIgnoreCase(itemName)
                    && current.getSeller().equalsIgnoreCase(seller)) {
                if (current.getQuantity() > 1) {
                    current.decrementQuantity();
                } else {
                    cart.remove(i);
                }
                return;
            }
        }
    }

    // Completely removes a product from the cart
    public void removeFromCart(String itemName, String seller) {
        for (int i = cart.size() - 1; i >= 0; i--) {
            Item current = cart.get(i);
            if (current.getName().equalsIgnoreCase(itemName)
                    && current.getSeller().equalsIgnoreCase(seller)) {
                cart.remove(i);
            }
        }
    }

    // Counts total quantity of all items in the cart (used for cart badge and summary)
    public int getTotalCartItems() {
        int total = 0;
        for (int i = 0; i < cart.size(); i++) {
            total += cart.get(i).getQuantity();
        }
        return total;
    }

    // Computes total price of all items in the cart
    public double getCartSubtotal() {
        double subtotal = 0.0;
        for (int i = 0; i < cart.size(); i++) {
            subtotal += cart.get(i).getTotalPrice();
        }
        return subtotal;
    }

    @Override
    public String readType() {
        return "Customer";
    }
}
