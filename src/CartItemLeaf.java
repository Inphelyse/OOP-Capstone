// one product in the cart. It wraps the existing Item class so Item does not need to be changed
public class CartItemLeaf implements CartComponent {
    private final Item item;

    public CartItemLeaf(Item item) {
        this.item = item;
    }

    @Override
    public String getName() {
        return item.getName();
    }

    @Override
    public double getTotalPrice() {
        return item.getTotalPrice();
    }

    @Override
    public int getItemCount() {
        return item.getQuantity();
    }

    @Override
    public String describe(String indent) {
        return indent + item.getName() + " x" + item.getQuantity() + "  $" + String.format("%.2f", item.getTotalPrice()) + "\n";
    }
}
