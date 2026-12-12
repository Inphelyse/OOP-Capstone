import java.io.File;
import java.io.IOException;
import java.nio.file.Path;
import java.util.List;

public class Seller extends Person {
    public Seller(String name, String password, String phoneNum, String address) {
        super(name, password, phoneNum, address);
    }

    @Override
    public String readType() {
        return "Seller";
    }
    // The purpose of this is to add stocks and also returns the new quantity (
    public int addStock(String productName, int additionalStock) throws IOException {
        Path path = new File("Items/Items.txt").toPath();
        List<String> lines = java.nio.file.Files.readAllLines(path);

        for (int i = 0; i < lines.size(); i++) {
            String[] itemInfo = lines.get(i).split("\\|", -1);
            if (itemInfo.length < 5) {
                continue;
            }
            if (itemInfo[1].trim().equals(productName) && itemInfo[2].trim().equalsIgnoreCase(getName())) {
                int updated = Integer.parseInt(itemInfo[4].trim()) + additionalStock;
                itemInfo[4] = String.valueOf(updated);
                lines.set(i, String.join("|", itemInfo));
                java.nio.file.Files.write(path, lines);
                return updated;
            }
        }
        return -1;
    }
}