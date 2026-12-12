import java.io.*;
import java.util.ArrayList;

public class Courier extends Person {
    public Courier(String name, String password, String phoneNum, String address) {
        super(name, password, phoneNum, address);
    }

    @Override
    public String readType() {
        return "Courier";
    }

    // This change the status of the order (delivered, shipped, or on the way) and it
    public String updateOrderStatus(String sourceLine, String newStatus) throws IOException {
        File file = ordersFile();
        ArrayList<String> lines = new ArrayList<>();
        String updated = null;

        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = br.readLine()) != null) {
                if (updated == null && line.equals(sourceLine)) {
                    System.out.println("updating status");
                    String[] row = line.split("\\|", -1);
                    row[8] = newStatus;
                    updated = String.join("|", row);
                    lines.add(updated);
                } else {
                    lines.add(line);
                }
            }
        }
        if (updated == null) {
            return null;
        }

        try (BufferedWriter bw = new BufferedWriter(new FileWriter(file, false))) {
            for (String line : lines) {
                bw.write(line);
                bw.newLine();
            }
        }
        return updated;
    }
    private File ordersFile() {
        File ordered = new File("Items/OrderedItems.txt");
        if (ordered.exists()) {
            return ordered;
        }
        return new File("Items/orderedItems.txt");
    }
}