import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.Map;

public class CartTreeBuilder {

    public static CartGroup build(String customerName, ArrayList<Item> cart) {
        CartGroup root = new CartGroup(customerName + "'s Cart");
        Map<String, CartGroup> sellers = new LinkedHashMap<>();

        for (Item item : cart) {
            CartGroup group = sellers.get(item.getSeller());

            if (group == null) {
                group = new CartGroup("Seller: " + item.getSeller());
                sellers.put(item.getSeller(), group);
                root.add(group);
            }
            group.add(new CartItemLeaf(item));
        }
        return root;
    }
}
