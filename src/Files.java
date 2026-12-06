import javax.swing.*;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.io.*;
import java.util.Scanner;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class Files {

    // Creating a default data
    public static void defaultAccount() {
        System.out.println("default accs");
        new File("Persons").mkdirs();

        createDefaultFile("admin", "Admin|C|123123123|099912712|Secret");
        createDefaultFile("admin", "Admin|B|123123123|099912312|Secret");
        createDefaultFile("admin", "Admin|A|123123123|099911262|Secret");
        createDefaultFile("courier", "Courier|JK Catalo|22223333|09991112233|Cebu City");
        createDefaultFile("seller", "Seller|JP Magdasal|22221111|09991112333|Cebu City");
        createDefaultFile("customer", "Customer|Nico Carato|11112222|09991152233|Cebu City");
        createDefaultFile("seller", "Seller|Shinya Tamaki|11111111|09991192233|Cebu City");

//        // Create banned.txt without adding a default account
//        new File("Persons/banned.txt");
//        new File("Persons/removed.txt");
    }

    private static int ctr = 0;

    // Creating a default account (already made accounts in files such as for Customer, Seller, Courier, and Admin)
    private static void createDefaultFile(String role, String line) {
        // This is to prevent default accounts from reappearing in the
        String[] parts = line.split("\\|");
        try {
            if (isRemoved(role, parts[1])) {
                return;
            }
        } catch (IOException e) {
            System.out.println("Error");
            return;
        }

        File file = new File("Persons/" + role + ".txt");
        ctr++;
        System.out.println(ctr);

        // This will check if an existing accounts already exists or already stored in the file
        if (file.exists()) {
            try(BufferedReader br = new BufferedReader(new FileReader(file))) {
                String thisLine;

                while((thisLine = br.readLine()) != null) {
                    if(thisLine.equals(line)) {
                        return;
                    }
                }
            } catch (IOException e) {
                System.out.println("Error 12 " + role);
                return;
            }
        }

        try (BufferedWriter bw = new BufferedWriter(new FileWriter(file, true))) {
            bw.write(line);
            bw.newLine();
        } catch (IOException e) {
            System.out.println("Error creating " + role + ".txt");
        }
    }


    // This method/function  reads all account from a specific file (reason why we need "String role") and return as ArrayList of that account
    public static ArrayList<String[]> readAccounts(String role) throws IOException {
        ArrayList<String[]> accounts = new ArrayList<>();
        File file = new File("Persons/" + role.toLowerCase() + ".txt");

        if (!file.exists()) {
            return accounts;
        }

        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String line;

            while ((line = br.readLine()) != null) {
                String[] parts = line.split("\\|", -1);

                if (parts.length >= 5) {
                    accounts.add(parts);
                }
            }
        }

        return accounts;
    }

    // Write a list of accounts to a file
    private static void writeAccounts(String role, ArrayList<String[]> accounts) throws IOException {
        File file = new File("Persons/" + role.toLowerCase() + ".txt");

        try (BufferedWriter bw = new BufferedWriter(new FileWriter(file))) {
            for (int i = 0; i < accounts.size(); i++) {
                System.out.println("write" + i);
                bw.write(String.join("|", accounts.get(i)));
                bw.newLine();
            }
        }
    }

    // This
    static String[] findAccount(String username) {
        String[] fileLocation = {"Persons/admin.txt", "Persons/seller.txt", "Persons/customer.txt", "Persons/courier.txt", "Persons/banned.txt"};

        for (int i = 0; i < fileLocation.length; i++) {
            String file = fileLocation[i];
            try {
                Scanner read = new Scanner(new File(file));
                while (read.hasNextLine()) {
                    String line = read.nextLine();
                    String[] row = line.split("\\|");

                    if (row.length >= 5 && row[1].equals(username)) {
                        read.close();
                        return row;
                    }
                }
                read.close();
            } catch (FileNotFoundException e) {
                System.out.println("File not found: " + file);
            }
        }
        return null;
    }

    static boolean findPhoneNum(String phoneNum) {
        String[] fileLocation = {"Persons/admin.txt", "Persons/seller.txt", "Persons/customer.txt", "Persons/courier.txt", "Persons/banned.txt"};

        for (int i = 0; i < fileLocation.length; i++) {
            String file = fileLocation[i];
            try {
                Scanner read = new Scanner(new File(file));
                while (read.hasNextLine()) {
                    String line = read.nextLine();
                    String[] row = line.split("\\|");

                    if (row.length >= 4 && row[3].trim().equals(phoneNum)) {
                        read.close();
                        return true;
                    }
                }
                read.close();
            } catch (FileNotFoundException e) {
                System.out.println("File not found: " + file);
            }
        }
        return false;
    }


    // This saves the account to a file. This is used in signing up
    static void saveAccount(Person p) {
        String path = p.readType().equals("Seller") ? "Persons/seller.txt" : p.readType().equals("Courier") ? "Persons/courier.txt" : "Persons/customer.txt";
        String line = p.readLine();
        File file = new File(path);
        // Reading
        if (file.getParentFile() != null) file.getParentFile().mkdirs();
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(file, true))) {
            System.out.println("save");
            bw.write(line);
            bw.newLine();
        } catch (IOException ex) {
            System.err.println("Could not save " + path + ": " + ex.getMessage());
        }
    }

    // This checks how many customer accounts were made or are stored in the customer.txt file
    public static int customerTotal() {
        File file1 = new File("Persons/customer.txt");
        int count = 0;

        if(file1.exists()) {
            try (BufferedReader br = new BufferedReader(new FileReader(file1))) {
                System.out.println("Exist");
                String line;
                while ((line = br.readLine()) != null) {
                    String[] parts = line.split("\\|");
                    if (parts.length < 5) {
                        continue;
                    }
                    count++;
                }
            } catch (IOException ex) {
                JOptionPane.showMessageDialog(null, "Error5: " + ex.getMessage());
            }
        }
        return count;
    }

    // This checks how many seller accounts were made or are stored in the customer.txt file
    public static int sellerTotal() {
        File file1 = new File("Persons/seller.txt");
        int count = 0;

        if(file1.exists()) {
            try (BufferedReader br = new BufferedReader(new FileReader(file1))) {
                String line;
                while ((line = br.readLine()) != null) {
                    String[] parts = line.split("\\|");
                    if (parts.length < 5) {
                        continue;
                    }
                    count++;
                }
            } catch (IOException ex) {
                JOptionPane.showMessageDialog(null, "Error5: " + ex.getMessage());
            }
        }
        return count;
    }

    // This checks how many courier accounts were made or are stored in the courier.txt file
    public static int courierTotal() {
        File file1 = new File("Persons/courier.txt");
        int count = 0;

        if(file1.exists()) {
            try (BufferedReader br = new BufferedReader(new FileReader(file1))) {
                String line;
                while ((line = br.readLine()) != null) {
                    String[] parts = line.split("\\|");
                    if (parts.length < 5) {
                        continue;
                    }
                    count++;
                }
            } catch (IOException ex) {
                JOptionPane.showMessageDialog(null, "Error5: " + ex.getMessage());
            }
        }
        return count;
    }

    // This checks how many accounts were made or are stored in all files
    public static int totalPeople() {
        return customerTotal() + sellerTotal() + courierTotal();
    }


    // ======== Banning =======//

    // This is
//    public static void banAccount(String role, String[] account, String reason) throws IOException {
//        ArrayList<String[]> accounts = readAccounts(role);
//        ArrayList<String[]> banned = readAccounts("banned");
//
//        boolean flag = false;
//
//        for (int i = 0; i < accounts.size(); i++) {String[] parts = accounts.get(i);
//            if (parts[0].equals(role) && parts[1].equals(account[1]) && parts[2].equals(account[2])) {
//                String[] bannedAccount = {parts[0], parts[1], parts[2], parts[3], parts[4], reason};
//                banned.add(bannedAccount);
//                accounts.remove(i);
//                flag = true;
//                break;
//            }
//        }
//
//        if (!flag) {
//
//            throw new IOException("Account not found.");
//        }
//
//        // Save the banned account first
//        writeAccounts("banned", banned);
//        writeAccounts(role, accounts);
//    }
    public static void banAccount(String role, String[] account, String reason) throws IOException {
        ArrayList<String[]> accounts = readAccounts(role);
        ArrayList<String[]> banned = readAccounts("banned");

        if (isBanned(role, account[1])) {
            throw new IOException("Account is already banned");
        }

        for (int i = 0; i < accounts.size(); i++) {
            String[] parts = accounts.get(i);

            if (parts[0].equalsIgnoreCase(role) && parts[1].equals(account[1])) {
                String[] bannedAccount = {parts[0], parts[1], parts[2], parts[3], parts[4], reason};

                banned.add(bannedAccount);
                writeAccounts("banned", banned);

                if (role.equalsIgnoreCase("Seller")) {
                    hideSellerItems(parts[1]);
                }


                return;
            }
        }

        throw new IOException("Account not found.");
    }

    // Restore a banned account to its original role file
//    public static void unbanAccount(String role, String username) throws IOException {
//        ArrayList<String[]> banned = readAccounts("banned");
//        ArrayList<String[]> accounts = readAccounts(role);
//
//        boolean found = false;
//
//        for (int i = 0; i < banned.size(); i++) {
//            String[] parts = banned.get(i);
//            if (parts[0].equals(role) && parts[1].equals(username)) {
//                System.out.println("restore" + i);
//                String[] restored = {parts[0], parts[1], parts[2], parts[3], parts[4]};
//                accounts.add(restored);
//                banned.remove(i);
//                found = true;
//                break;
//            }
//        }
//
//        if (!found) {
//            throw new IOException("Banned account not found.");
//        }
//
//        System.out.println("Unban success");
//
//        writeAccounts(role, accounts);
//        writeAccounts("banned", banned);
//    }
    public static void unbanAccount(String role, String username) throws IOException {
        ArrayList<String[]> banned = readAccounts("banned");

        for (int i = 0; i < banned.size(); i++) {
            String[] parts = banned.get(i);
            if (parts[0].equalsIgnoreCase(role) && parts[1].equals(username)) {
                banned.remove(i);
                writeAccounts("banned", banned);

                //the unbanned seller's products come back to the shop
                if (role.equalsIgnoreCase("Seller")) {
                    restoreSellerItems(username);
                }

                return;
            }
        }

        throw new IOException("Banned account not found");
    }

    // This creates a new file named history.txt, it saves the activity of the admin whenever they uses their authority like banning
    public static void saveHistory(String action, String username, String role, String admin) throws IOException {
        File file = new File("Persons/history.txt");

        // Getting the current date and time
        LocalDateTime myObj = LocalDateTime.now();
        DateTimeFormatter myFormat = DateTimeFormatter.ofPattern("MMM dd, yyyy hh:mm a");
        String dateTime = myObj.format(myFormat);

        try (BufferedWriter bw = new BufferedWriter(new FileWriter(file, true))) {
            bw.write(action + "|" + username + "|" + role + "|" + admin + "|" + dateTime);
            bw.newLine();
        }
    }

    public static int bannedAccountsTotal() {
        System.out.println("Counting banned acc");
        File file1 = new File("Persons/banned.txt");
        int count = 0;

        if(file1.exists()) {
            try (BufferedReader br = new BufferedReader(new FileReader(file1))) {
                String line;
                while ((line = br.readLine()) != null) {
                    String[] parts = line.split("\\|");
                    if (parts.length < 5) {
                        continue;
                    }
                    count++;
                }
            } catch (IOException ex) {
                JOptionPane.showMessageDialog(null, "Error5: " + ex.getMessage());
            }
        }
        return count;
    }

    public static boolean isBanned(String role, String username) throws IOException {

        ArrayList<String[]> banned = readAccounts("banned");

        for (int i = 0; i < banned.size(); i++) {
            String[] parts = banned.get(i);

            if (parts[0].equalsIgnoreCase(role) && parts[1].equals(username)) {
                return true;
            }
        }

        return false;
    }

    // === Removing Account ==
    public static void removeAccount(String role, String[] account, String reason) throws IOException {
        ArrayList<String[]> accounts = readAccounts(role);
        ArrayList<String[]> banned = readAccounts("banned");
        ArrayList<String[]> removed = readAccounts("removed");

        if (isRemoved(role, account[1])) {
            throw new IOException("Account has already been removed");
        }

        int accountIdx = -1;
        int bannedIdx = -1;

        // Finding the account in its original file
        for (int i = 0; i < accounts.size(); i++) {
            String[] parts = accounts.get(i);
            if (parts[0].equalsIgnoreCase(role)
                    && parts[1].equals(account[1])) {
                accountIdx = i;
                break;
            }
        }

        // Finding the account in banned.txt
        for (int i = 0; i < banned.size(); i++) {
            String[] parts = banned.get(i);
            if (parts[0].equalsIgnoreCase(role) && parts[1].equals(account[1])) {
                bannedIdx = i;
                break;
            }
        }

        if (accountIdx == -1 || bannedIdx == -1) {
            throw new IOException("Account not found.");
        }

        String[] parts = accounts.get(accountIdx);
        String[] removedAccount = {parts[0], parts[1], parts[2], parts[3], parts[4], reason};

        System.out.println("test removed12");
        removed.add(removedAccount);
        accounts.remove(accountIdx);
        banned.remove(bannedIdx);
        writeAccounts("removed", removed);
        writeAccounts(role, accounts);
        writeAccounts("banned", banned);
    }

    public static boolean isRemoved(String role, String username) throws IOException {
        ArrayList<String[]> banned = readAccounts("removed");

        for (int i = 0; i < banned.size(); i++) {
            String[] parts = banned.get(i);

            if (parts[0].equalsIgnoreCase(role) && parts[1].equals(username)) {
                return true;
            }
        }

        return false;
    }

    // ===For reading reports===
    // Every row is type|role|name|phone|category|order|subject|details|attachment|status|date resolved
   // The customer only saves the first 9 so the status and date resolved are added here
    public static ArrayList<String[]> readReports() throws IOException {
        System.out.println("Read reports");
        ArrayList<String[]> reports = new ArrayList<>();
        File file = new File("FeedBack and Reports/Feedbacks_Report.txt");

        if (!file.exists()) {
            return reports;
        }

        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String line;

            while ((line = br.readLine()) != null) {
                String[] parts = line.split("\\|", -1);
                if (parts.length < 9) {
                    continue;
                }

                String[] report = new String[11];
                for (int i = 0; i < 11; i++) {
                    if (i < parts.length) {
                        report[i] = parts[i];
                    } else {
                        report[i] = "";
                    }
                }

                //a report that was just submitted has no status yet so it starts as "New"
                if (report[9].trim().isEmpty()) {
                    report[9] = "New";
                }

                reports.add(report);
            }
        }
        return reports;
    }

    // Save all the reports again (it is used when the status changed like if it got resolved and sht)
    // very helpful it is like the refresh function in the admin
    public static void writeReports(ArrayList<String[]> reports) throws IOException {
        System.out.println("Write");
        File file = new File("FeedBack and Reports/Feedbacks_Report.txt");

        try (BufferedWriter bw = new BufferedWriter(new FileWriter(file))) {
            for (int i = 0; i < reports.size(); i++) {
                System.out.println("Write" + i);
                bw.write(String.join("|", reports.get(i)));
                bw.newLine();
            }
        }
    }

    // This reads the history.txt
    public static ArrayList<String[]> readHistory() throws IOException {
        ArrayList<String[]> history = new ArrayList<>();
        File file = new File("Persons/history.txt");
        // No history yet
        if (!file.exists()) {
            return history;
        }
        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = br.readLine()) != null) {
                String[] parts = line.split("\\|", -1);

                if (parts.length >= 5) {
                    history.add(parts);
                }
            }
        }
        return history;
    }

    public static void createDirectories(Path pictureFolder) {
    }

    // (Log in panel/BossStore) This gets the reason why an account was banned, it can be used in the log in to show the reason
    public static String getBanReason(String username) {
        try {
            ArrayList<String[]> banned = readAccounts("banned");

            for (int i = 0; i < banned.size(); i++) {
                String[] parts = banned.get(i);

                if (parts[1].equals(username) && parts.length >= 6) {
                    return parts[5];
                }
            }
        } catch (IOException e) {
            System.out.println("Could not read the ban reason");
        }
        return "No reason saved";
    }

    // Moves all the products of a banned seller from Itemss.txt to HiddenItems.txt ;<
    // the customer shop only reads Items.txt so the products disappear from the shop
    public static void hideSellerItems(String seller) throws IOException {
        System.out.println("hide test");
        moveSellerItems(seller, new File("Items/Items.txt"), new File("Items/HiddenItems.txt"));
    }

    // moves the products of an unbanned seller from HiddenItems.txt back to Items.txt
    public static void restoreSellerItems(String seller) throws IOException {
        moveSellerItems(seller, new File("Items/HiddenItems.txt"), new File("Items/Items.txt"));
    }

    // line format is imagePath|name|seller|price|quantity
    private static void moveSellerItems(String seller, File from, File to) throws IOException {
        System.out.println("moving");
        if (!from.exists()) {
            return;
        }

        ArrayList<String> keep = new ArrayList<>();
        ArrayList<String> move = new ArrayList<>();
        // ArrayList<String> curr = new ArrayList<>();

        try (BufferedReader br = new BufferedReader(new FileReader(from))) {
            System.out.println("inside moving");
            String line;
            while ((line = br.readLine()) != null) {
                String[] parts = line.split("\\|", -1);
                if (parts.length >= 5 && parts[2].trim().equalsIgnoreCase(seller)) {
                    move.add(line);
                } else {
                    keep.add(line);
                }
            }
        }

        if (move.isEmpty()) {
            return;
        }

        if (to.getParentFile() != null) to.getParentFile().mkdirs();

        // Writing to the destination first so nothing is lost if something fails
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(to, true))) {
            for (int i = 0; i < move.size(); i++) {
                bw.write(move.get(i));
                bw.newLine();
            }
        }

        try (BufferedWriter bw = new BufferedWriter(new FileWriter(from, false))) {
            for (int i = 0; i < keep.size(); i++) {
                bw.write(keep.get(i));
                bw.newLine();
            }
        }
    }
}
