// A single item and a group of items are treated the same way, so the code can ask any of them for its total price without checking what it is
public interface CartComponent {
    String getName();
    double getTotalPrice();
    int getItemCount();
    String describe(String indent);
}
