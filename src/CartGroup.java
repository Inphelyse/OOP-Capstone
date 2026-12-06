import java.util.ArrayList;
// Used for the whole cart (it holds the sellers) and for each seller (it holds that seller's items)
public class CartGroup implements CartComponent {
    private final String name;
    private final ArrayList<CartComponent> children = new ArrayList<>();

    public CartGroup(String name) {
        this.name = name;
    }

    public void add(CartComponent component) {
        children.add(component);
    }

    public void remove(CartComponent component) {
        children.remove(component);
    }

    public ArrayList<CartComponent> getChildren() {
        return children;
    }

    @Override
    public String getName() {
        return name;
    }

    // The total of a group is the total of everything inside it
    @Override
    public double getTotalPrice() {
        double total = 0;
        for (CartComponent child : children) {
            total += child.getTotalPrice();
        }
        return total;
    }

    @Override
    public int getItemCount() {
        int count = 0;
        for (CartComponent child : children) {
            count += child.getItemCount();
        }
        return count;
    }

    @Override
    public String describe(String indent) {
        StringBuilder sb = new StringBuilder();
        sb.append(indent).append(name).append("  (").append(getItemCount()).append(" items)  $")
          .append(String.format("%.2f", getTotalPrice())).append("\n");

        for (CartComponent child : children) {
            sb.append(child.describe(indent + "    "));
        }
        return sb.toString();
    }
}
