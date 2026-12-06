import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.io.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;



public class Admin extends JFrame {
    private JPanel AdminPnl;
    private JPanel HeaderPnl;
    private JPanel BodyPnl;
    private JPanel NavigationPnl;
    private JButton HomeBtn;
    private JButton SellersButton;
    private JButton CustomersBtn;
    private JButton CouriersBtn;
    private JButton FeedbackBtn;
    private JButton BansBtn;
    private JButton HistoryBtn;
    private JPanel DataPnl;
    private JPanel Summary_Report_Pnl;
    private JPanel Report_Details_Admin;
    private JPanel SellersPnl;
    private JPanel CustomersPnl;
    private JPanel CouriersPnl;
    private JPanel FeedbackPnl;
    private JPanel FeedBacks_and_Report;
    private JTable SubmissionsTbl;
    private JPanel Info_Details;
    private JPanel BansPnl;
    private JPanel BannedAccountsPnl;
    private JTable BannedTbl;
    private JPanel Band_DetailsPnl;
    private JPanel HistoryPnl;
    private JPanel ActiveLog_or_HistoryPnl;
    private JTable activityLogHistoryTbl;
    private JPanel ActionDetailsPnl;
    private JPanel pnlMain;
    private JTable customerAccountsTable;
    private JPanel CustomerDetailsPnl;
    private JTable courierAccountsTable;
    private JLabel totalCourierAccount;
    private JLabel CourierStatusLbl;
    private JLabel CourierNameLbl;
    private JLabel CourierPhoneLbl;
    private JLabel CourierPhoneValueLbl;
    private JLabel CourierAddressLbl;
    private JScrollPane CouriersScroll;
    private JButton logOutAdmin;
    private JLabel showTotalPeople;
    private JLabel SellerNameLbl;
    private JLabel SellerPhoneLbl;
    private JLabel customerTotal;
    private JLabel sellerTotal;
    private JLabel courierTotal;
    private JLabel accountType;
    private JLabel greetUsername;
    private JTextField searchSellerAccount;
    private JTextField searchCustomerAccount;
    private JTextField searchCourierAccount;
    private JTable sellerAccountsTable;
    private JButton searchSellerAccountButton;
    private JButton searchCourierAccountButton;
    private JLabel CustomerNameLbl;
    private JLabel CustomerPhoneLbl;
    private JLabel CustomerStatusLbl;
    private JLabel CustomerPhoneValueLbl;
    private JLabel CustomerAddressLbl;
    private JLabel SellerPhoneValueLbl;
    private JLabel SellerAddressLbl;
    private JPanel SellerDetailsPnl;
    private JLabel SellerStatusLbl;
    private JPanel CourierDetailsPnl;
    private JButton banCourierButton;
    private JTextField allSearchSubmissionsReport;
    private JButton allSearchSubmissionsReportButton;
    private JTextField bannedSearchAccounts;
    private JButton bannedSearchAccountsButton;
    private JComboBox sortAccountTypes;
    private JComboBox sortStatusReport;
    private JComboBox sortStatusCourierReports;
    private JComboBox sortStatusCustomerReports;
    private JComboBox sortStatusSellerrReports;
    private JButton sellerBanButton;
    private JTextArea banReasonDisplayInLogIn;
    private JLabel accountName;
    private JLabel accountRole;
    private JTable customerCurrentCartTable;
    private JLabel customerCartTotal;
    private JButton unbanningAccount;
    private JLabel accountUsernameRemovedAccount;
    private JLabel accountTypeRemoved;
    private JTextArea reasonForRemoving;
    private JTable ReportsTbl;
    private JTextField activityLogAccountSearch;
    private JButton activityLogAccountSearchButton;
    private JButton allSubmissionsButton;
    private JButton reportSubmissionsButton;
    private JButton feedSubmissionsButton;
    private JButton customerBanButton;
    private JTextArea reportMessage_feedbackMessage;
    private JButton removeAccountButton;
    private JLabel bannedAccountsTotal;
    private JTable deliveredItemsTable;
    private JLabel courierPhoneNum;
    private JLabel courierAddress;
    private JLabel customerTotalBannedAccount;
    private JLabel sellerTotalBannedAccount;
    private JLabel courierTotalBannedAccount;
    private JLabel sellerPhoneNum;
    private JLabel sellerAddress;
    private JTable sellerListedItemsTable;
    private JLabel countSellerListedItems;
    private JLabel customePhoneNum;
    private JLabel customerAddress;
    private JLabel accountNameAndType;
    private JLabel accountPhoneNum;
    private JLabel accountPhoneNumBannedAcc;
    private JLabel totalBannedAccount;
    private JLabel totalSubmissions;
    private JLabel totalCustomerAccount;
    private JLabel totalSellerAccount;
    private JLabel accountGotWhat;
    private JLabel currentDate;
    private JComboBox reportAndFeedbackSortAccountType;
    private JButton markResolvedButton;
    private JButton viewFullHistoryButton;
    private JLabel openReportsLbl;
    private JLabel resolvedTodayLbl;
    private JLabel reportStatusLbl;
    private JLabel reportInfoLbl;
    private JLabel reportSubjectLbl;
    private static final int COURIERS_PER_PAGE = 20;
    private static final int CUSTOMER_PER_PAGE = 20;
    private static final int SELLER_PER_PAGE = 20;

    // Each row is type|username|password|phone|address, same as Persons/courier.txt
    private final ArrayList<String[]> couriers = new ArrayList<>();
    private int courierPage = 0;
    private final ArrayList<String[]> customer = new ArrayList<>();
    private int customerPage = 0;
    private final ArrayList<String[]> seller = new ArrayList<>();
    private int sellerPage = 0;

    // All the reports and feedbacks in the file and the ones that are shown in the table
    private ArrayList<String[]> allReports = new ArrayList<>();
    private ArrayList<String[]> shownReports = new ArrayList<>();
    // "All", "Report Issue" or "Feedback" depends on the button that was clicked
    private String reportType = "All";
    // The rows that are shown in the moderation history table
    private ArrayList<String[]> historyList = new ArrayList<>();

    // Admin name
    private String adminUsername;

    public Admin(String username, String _accountType){
        adminUsername = username;

        accountType.setText(username + " (" + _accountType + ")");
        greetUsername.setText("Hello, " + username);

        CustomerDetailsPnl.setVisible(false);
        SellersPnl.setVisible(false);
        CustomersPnl.setVisible(false);
        CouriersPnl.setVisible(false);
        BansPnl.setVisible(false);
        HistoryPnl.setVisible(false);
        FeedbackPnl.setVisible(false);

        HomeBtn.addActionListener(d -> showPage("home"));
        SellersButton.addActionListener(d -> showPage("sellers"));
        CustomersBtn.addActionListener(d -> showPage("customers"));
        CouriersBtn.addActionListener(d -> showPage("couriers"));
        FeedbackBtn.addActionListener(d -> showPage("feedbacks"));
        //
        BansBtn.addActionListener(d -> {
            loadBannedAccounts();
            showPage("bans");
        });
        //
        HistoryBtn.addActionListener(e -> {
            loadActivityHistory();
            showPage("history");
        });

        courierAccountsTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                showSelectedCourier();
            }
        });
        customerAccountsTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                showSelectedCustomer();
            }
        });
        sellerAccountsTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                showSelectedSeller();
            }
        });


        loadCouriers();
        loadCustomer();
        loadSeller();

        setContentPane(pnlMain);
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        generateTable();
        loadBannedAccounts();

        CourierDetailsPnl.setVisible(false);
        CustomerDetailsPnl.setVisible(false);
        SellerDetailsPnl.setVisible(false);

        logOutAdmin.addActionListener(d->{
            BossStore.showLogInPanel();
            this.dispose();
        });

        LocalDateTime myObj = LocalDateTime.now();
        DateTimeFormatter myFormat = DateTimeFormatter.ofPattern("MMMM dd, yyyy");
        currentDate.setText(myObj.format(myFormat));

        reportMessage_feedbackMessage.setLineWrap(true);
        reportMessage_feedbackMessage.setWrapStyleWord(true);
        reportMessage_feedbackMessage.setEditable(false);
        reasonForRemoving.setLineWrap(true);
        reasonForRemoving.setWrapStyleWord(true);
        reasonForRemoving.setEditable(false);

        int _customerTotal = Files.customerTotal();
        int _sellerTotal = Files.sellerTotal();
        int _courierTotal = Files.courierTotal();
        int _totalPeople = Files.totalPeople();
        int _bannedAccountsTotal = Files.bannedAccountsTotal();

        customerTotal.setText("Customer: " + _customerTotal);
        sellerTotal.setText("Seller: " + _sellerTotal);
        courierTotal.setText("Courier: " + _courierTotal);
        showTotalPeople.setText(String.valueOf(_totalPeople));
        bannedAccountsTotal.setText(String.valueOf(_bannedAccountsTotal));

        //==== For banning and banning an account=====//
        unbanningAccount.addActionListener(e -> unbanSelectedAccount());

        BannedTbl.getSelectionModel().addListSelectionListener(e -> {
//            if (!e.getValueIsAdjusting()) {
//                showSelectedBannedAccount();
//            }
            showSelectedBannedAccount();
        });

        banCourierButton.addActionListener(e -> {
            int row = courierAccountsTable.getSelectedRow();
            if (row < 0) {
                JOptionPane.showMessageDialog(this, "Please select a courier first");
                return;
            }

            System.out.println("Banning courier");

            int index = courierAccountsTable.getSelectedRow();
            // -1 indicates that the user did not selected a row or clicked any row
            if (index != -1) {
                banAccount("Courier", couriers.get(index));
            }
        });


        sellerBanButton.addActionListener(e -> {
            int row = sellerAccountsTable.getSelectedRow();
            if (row < 0) {
                JOptionPane.showMessageDialog(this, "Please select a seller first");
                return;
            }
            System.out.println("Banning seller");

            int index = sellerAccountsTable.getSelectedRow();
            if (index != -1) {
                banAccount("Seller", seller.get(index));
            }
        });

        customerBanButton.addActionListener(e -> {
            int row = customerAccountsTable.getSelectedRow();
            if (row < 0) {
                JOptionPane.showMessageDialog(this, "Please select a customer first");
                return;
            }
            System.out.println("Banning customer");

            int index = customerAccountsTable.getSelectedRow();
            if (index != -1) {
                banAccount("Customer", customer.get(index));
            }
        });

        // ====Removing Account===//

        removeAccountButton.addActionListener(e -> {
            int row = BannedTbl.getSelectedRow();

            if (row < 0 || row >= bannedAccounts.size()) {
                JOptionPane.showMessageDialog(this, "Please select an account first");
                return;
            }

            String[] account = bannedAccounts.get(row);
            removeAccount(account[0], account);
        });

        //
        BannedTbl.getSelectionModel().addListSelectionListener(e -> {
            int row = BannedTbl.getSelectedRow();

            if (row < 0 || row >= bannedAccounts.size()) {
                accountPhoneNumBannedAcc.setText("");
                return;
            }
            accountPhoneNumBannedAcc.setText(bannedAccounts.get(row)[3]);
        });

        courierAccountsTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                showCourierDeliveries();
            }
        });

        HomeBtn.addActionListener(e -> {
            showAccountCounts();
            loadUpdatedAct();
            loadReports();
        });

        searchSellerAccountButton.addActionListener(e -> searchSeller());
        searchSellerAccount.addActionListener(e -> searchSeller());
        sortStatusSellerrReports.addActionListener(e -> searchSeller());

        searchCustomerAccount.addActionListener(e -> searchCustomer());
        sortStatusCustomerReports.addActionListener(e -> searchCustomer());


        SellersButton.addActionListener(e -> showAccountCounts());
        CustomersBtn.addActionListener(e -> showAccountCounts());
        CouriersBtn.addActionListener(e -> showAccountCounts());
        BansBtn.addActionListener(e -> searchBannedAccounts());
        FeedbackBtn.addActionListener(e -> loadReports());

        bannedSearchAccountsButton.addActionListener(e -> searchBannedAccounts());
        bannedSearchAccounts.addActionListener(e -> searchBannedAccounts());
        sortAccountTypes.addActionListener(e -> searchBannedAccounts());

        activityLogAccountSearchButton.addActionListener(e -> loadActivityHistory());
        activityLogAccountSearch.addActionListener(e -> loadActivityHistory());

        viewFullHistoryButton.addActionListener(e -> {
            loadActivityHistory();
            showPage("history");
        });

        activityLogHistoryTbl.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                showSelectedHistory();
            }
        });

        sellerAccountsTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                showSellerItems();
            }
        });
        customerAccountsTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                showCustomerCart();
            }
        });

        //==Reports and feedbacks part
        allSubmissionsButton.addActionListener(e -> {
            reportType = "All";
            showReports();
        });
        reportSubmissionsButton.addActionListener(e -> {
            reportType = "Report Issue";
            showReports();
        });
        feedSubmissionsButton.addActionListener(e -> {
            reportType = "Feedback";
            showReports();
        });
        allSearchSubmissionsReportButton.addActionListener(e -> showReports());
        allSearchSubmissionsReport.addActionListener(e -> showReports());
        sortStatusReport.addActionListener(e -> showReports());
        reportAndFeedbackSortAccountType.addActionListener(e -> showReports());


        SubmissionsTbl.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                showSelectedReport();
            }
        });
        markResolvedButton.addActionListener(e -> markReportResolved());

        // Search courier actions
        searchCourierAccountButton.addActionListener(e -> searchCourier());
        searchCourierAccount.addActionListener(e -> searchCourier());
        sortStatusCourierReports.addActionListener(e -> searchCourier());

        // ==== First loading ====
        showAccountCounts();
        loadUpdatedAct();
        loadReports();

        //==== ======================================//

    }


    // The items that the selected seller is selling
    private void showSellerItems() {
        DefaultTableModel model = makeModel(new String[]{"Item", "Price"});
        int row = sellerAccountsTable.getSelectedRow();

        if (row >= 0 && row < seller.size()) {
            String sellerName = seller.get(row)[1];
            File file = new File("Items/Items.txt");

            if (file.exists()) {
                try (BufferedReader br = new BufferedReader(new FileReader(file))) {
                    String line;
                    while ((line = br.readLine()) != null) {
                        String[] parts = line.split("\\|");
                        if (parts.length >= 4 && parts[2].trim().equalsIgnoreCase(sellerName)) {
                            model.addRow(new Object[]{parts[1], "$" + parts[3]});
                        }
                    }
                } catch (IOException e) {
                    JOptionPane.showMessageDialog(this, "Error: " + e.getMessage());
                }
            }
        }

        sellerListedItemsTable.setModel(model);
        countSellerListedItems.setText(model.getRowCount() + " listed items");
    }

    // The cart of the selected customer
    private void showCustomerCart() {
        DefaultTableModel model = makeModel(new String[]{"Item", "Seller", "Price", "Qty"});
        double total = 0;
        int row = customerAccountsTable.getSelectedRow();

        if (row >= 0 && row < customer.size()) {
            String customerName = customer.get(row)[1];
            File file = new File("Items/CustomerCart.txt");

            if (file.exists()) {
                try (BufferedReader br = new BufferedReader(new FileReader(file))) {
                    String line;
                    while ((line = br.readLine()) != null) {
                        String[] parts = line.split("\\|");

                        if (parts.length < 5 || !parts[0].trim().equalsIgnoreCase(customerName)) {
                            continue;
                        }

                        double price;
                        int lineQty = 1;
                        try {
                            price = Double.parseDouble(parts[4].trim());
                            // Support new 6-column format (with quantity) and old 5-column lines
                            if (parts.length >= 6) {
                                lineQty = Integer.parseInt(parts[5].trim());
                            }
                            total += price * lineQty;
                        } catch (NumberFormatException e) {
                            continue;
                        }

                        // If the item (same name & seller) is already in the table, add to its quantity
                        boolean found = false;
                        for (int i = 0; i < model.getRowCount(); i++) {
                            if (model.getValueAt(i, 0).toString().equals(parts[2])
                                    && model.getValueAt(i, 1).toString().equals(parts[3])) {
                                int qty = Integer.parseInt(model.getValueAt(i, 3).toString());
                                model.setValueAt(qty + lineQty, i, 3);
                                found = true;
                                break;
                            }
                        }

                        if (!found) {
                            model.addRow(new Object[]{parts[2], parts[3], "$" + parts[4], lineQty});
                        }
                    }
                } catch (IOException e) {
                    JOptionPane.showMessageDialog(this, "Error: " + e.getMessage());
                }
            }
        }

        customerCurrentCartTable.setModel(model);
        customerCartTotal.setText(String.format("$%.2f", total));
    }

    // ===== For search and filter=========

    private void searchSeller() {
        filterAccounts("seller", seller, searchSellerAccount.getText(), sortStatusSellerrReports.getSelectedItem().toString());
    }

    private void searchCustomer() {
        filterAccounts("customer", customer, searchCustomerAccount.getText(), sortStatusCustomerReports.getSelectedItem().toString());
    }


    // Reads the accounts again from the file then removes the accounts that do not match the search text (name or phone) and the status (All status, Active, or Banned)
    private void filterAccounts(String role, ArrayList<String[]> accounts, String text, String status) {
        try {
            accounts.clear();
            accounts.addAll(Files.readAccounts(role));
            text = text.trim().toLowerCase();

            // Looping backwards so removing an account will not skip the next one
            for (int i = accounts.size() - 1; i >= 0; i--) {
                String[] parts = accounts.get(i);
                boolean isBanned = Files.isBanned(parts[0], parts[1]);
                boolean remove = false;

                if (!parts[1].toLowerCase().contains(text) && !parts[3].contains(text)) {
                    remove = true;
                }
                if (status.equals("Active") && isBanned) {
                    remove = true;
                }
                if (status.equals("Banned") && !isBanned) {
                    remove = true;
                }

                if (remove) {
                    accounts.remove(i);
                }
            }

            generateTable();
            showAccountCounts();
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, e.getMessage());
        }
    }


    // Search and filter in the Bans page
    private void searchBannedAccounts() {
        try {
            bannedAccounts = Files.readAccounts("banned");
            String text = bannedSearchAccounts.getText().trim().toLowerCase();
            String role_accountType = sortAccountTypes.getSelectedItem().toString();

            for (int i = bannedAccounts.size() - 1; i >= 0; i--) {
                String[] parts = bannedAccounts.get(i);
                boolean flag = false;
                if (!parts[1].toLowerCase().contains(text) && !parts[3].contains(text)) {
                    flag = true;
                }
                if (!role_accountType.equals("All roles") && !parts[0].equalsIgnoreCase(role_accountType)) {
                    flag = true;
                }

                if (flag) {
                    bannedAccounts.remove(i);
                }
            }

            DefaultTableModel banModel = makeModel(new String[]{"Name", "Role"});

            for (int i = 0; i < bannedAccounts.size(); i++) {
                String[] parts = bannedAccounts.get(i);
                banModel.addRow(new Object[]{parts[1], parts[0]});
            }

            BannedTbl.setModel(banModel);
            totalBannedAccount.setText(bannedAccounts.size() + " accounts");
            showAccountCounts();
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, e.getMessage());
        }
    }

    //============================//



    // Show total accounts banned for each role
    private void showAccountCounts() {
        totalSellerAccount.setText(seller.size() + " accounts");
        totalCustomerAccount.setText(customer.size() + " accounts");
        totalCourierAccount.setText(couriers.size() + " accounts");

        //Default data set to 0
        int _customerBanned = 0;
        int _sellerBanned = 0;
        int _courierBanned = 0;

        try {
            ArrayList<String[]> banned = Files.readAccounts("banned");

            for (int i = 0; i < banned.size(); i++) {
                String role = banned.get(i)[0];

                if (role.equalsIgnoreCase("Customer")) {
                    _customerBanned++;
                } else if (role.equalsIgnoreCase("Seller")) {
                    _sellerBanned++;
                } else if (role.equalsIgnoreCase("Courier")) {
                    _courierBanned++;
                }
            }
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, e.getMessage());
        }

        customerTotalBannedAccount.setText("Customer: " + _customerBanned);
        sellerTotalBannedAccount.setText("Seller: " + _sellerBanned);
        courierTotalBannedAccount.setText("Courier: " + _courierBanned);
    }

    // Recent Activity in Home page/dashboard
    private void loadUpdatedAct() {
        DefaultTableModel model = makeModel(new String[]{"Action", "Username", "Role", "Date and Time"});

        try {
            ArrayList<String[]> history = Files.readHistory();
            int count = 0;

            for (int i = history.size() - 1; i >= 0 && count < 5; i--) {
                String[] parts = history.get(i);
                model.addRow(new Object[]{parts[0], parts[1], parts[2], parts[4]});
                count++;
            }
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, e.getMessage());
        }

        ReportsTbl.setModel(model);
    }

    // This is for Moderation History, where the admin can see the history when they banned, unbanned, and removed an account
    // Activity Log Table
    private void loadActivityHistory() {
        String[] columns = {"Action", "Username", "Role", "Admin", "Date and Time"};
        DefaultTableModel model = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        historyList.clear();

        try {
            ArrayList<String[]> history = Files.readHistory();

            String search = activityLogAccountSearch.getText().trim().toLowerCase();
            // The newest activity is shown first
            for (int i = history.size() - 1; i >= 0; i--) {
                String[] parts = history.get(i);
                String all = (parts[0] + " " + parts[1] + " " + parts[2] + " " + parts[3]).toLowerCase();

                if (all.contains(search)) {
                    historyList.add(parts);
                    model.addRow(parts);
                }
            }

        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, e.getMessage());
        }

        activityLogHistoryTbl.setModel(model);
    }

    private void loadCouriers() {
        couriers.clear();
        File file = new File("Persons/courier.txt");

        if (file.exists()) {
            try (BufferedReader br = new BufferedReader(new FileReader(file))) {
                String line;
                while ((line = br.readLine()) != null) {
                    String[] parts = line.split("\\|");
                    if (parts.length < 5) {
                        continue;
                    }
                    couriers.add(parts);
                }
            } catch (IOException ex) {
                JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
            }
        }
    }

    private void loadCustomer() {
        customer.clear();
        File file = new File("Persons/customer.txt");

        if (file.exists()) {
            try (BufferedReader br = new BufferedReader(new FileReader(file))) {
                String line;
                while ((line = br.readLine()) != null) {
                    String[] parts = line.split("\\|");
                    if (parts.length < 5) {
                        continue;
                    }
                    customer.add(parts);
                }
            } catch (IOException ex) {
                JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
            }
        }
    }

    private void loadSeller() {
        seller.clear();
        File file = new File("Persons/seller.txt");

        if (file.exists()) {
            try (BufferedReader br = new BufferedReader(new FileReader(file))) {
                String line;
                while ((line = br.readLine()) != null) {
                    String[] parts = line.split("\\|");
                    if (parts.length < 5) {
                        continue;
                    }
                    seller.add(parts);
                }
            } catch (IOException ex) {
                JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
            }
        }
    }

    //
    private void searchCourier() {
        filterAccounts("courier", couriers, searchCourierAccount.getText(), sortStatusCourierReports.getSelectedItem().toString());
    }

    // Same file that the CourierForm is using
    private File ordersFile() {
        File ordered = new File("Items/OrderedItems.txt");
        if (ordered.exists()) {
            return ordered;
        }
        return new File("Items/orderedItems.txt");
    }

    // The delivered items in the courier page
    // The orders do not save which courier delivered them. If a 10th col (courier name) is added later then
    // this will show only the deliveries of the selected courier if wala (none) then all delivered orders are shown
    private void showCourierDeliveries() {
        DefaultTableModel model = makeModel(new String[]{"Order", "Item", "Drop-off", "Qty"});
        int row = courierAccountsTable.getSelectedRow();

        if (row >= 0 && row < couriers.size()) {
            String courierName = couriers.get(row)[1];
            File file = ordersFile();

            if (file.exists()) {
                try (BufferedReader br = new BufferedReader(new FileReader(file))) {
                    String line;
                    while ((line = br.readLine()) != null) {
                        String[] parts = line.split("\\|", -1);
                        if (parts.length < 9 || !parts[8].trim().equalsIgnoreCase("Delivered")) {
                            continue;
                        }
                        if (parts.length >= 10 && !parts[9].trim().isEmpty() && !parts[9].trim().equalsIgnoreCase(courierName)) {
                            continue;
                        }

                        model.addRow(new Object[]{parts[0], parts[4], parts[2], parts[7]});
                    }
                } catch (IOException e) {
                    JOptionPane.showMessageDialog(this, "Error: " + e.getMessage());
                }
            }
        }
        deliveredItemsTable.setModel(model);
    }

    private void showSelectedCourier() {
        int row = courierAccountsTable.getSelectedRow();
        int index = courierPage * COURIERS_PER_PAGE + row;
        if (row < 0 || index >= couriers.size()) {
            CourierStatusLbl.setText("");
            CourierNameLbl.setText("");
            CourierPhoneLbl.setText("");
            CourierPhoneValueLbl.setText("");
            CourierAddressLbl.setText("");
            return;
        }
        String[] parts = couriers.get(index);
        CourierDetailsPnl.setVisible(true);
        CourierStatusLbl.setText(parts[0]);
        CourierNameLbl.setText(parts[1]);
        CourierPhoneLbl.setText(parts[3]);
        CourierPhoneValueLbl.setText(parts[3]);
        CourierAddressLbl.setText(parts[4]);
    }

    private void showSelectedCustomer() {
        int row = customerAccountsTable.getSelectedRow();
        int index = customerPage * CUSTOMER_PER_PAGE + row;

        if (row < 0 || index >= customer.size()) {
            CustomerStatusLbl.setText("");
            CustomerNameLbl.setText("");
            CustomerPhoneLbl.setText("");
            CustomerPhoneValueLbl.setText("");
            CustomerAddressLbl.setText("");
            CustomerDetailsPnl.setVisible(false);
            return;
        }
        String[] parts = customer.get(index);
        CustomerDetailsPnl.setVisible(true);
        CustomerStatusLbl.setText(parts[0]);
        CustomerNameLbl.setText(parts[1]);
        CustomerPhoneLbl.setText(parts[3]);
        CustomerPhoneValueLbl.setText(parts[3]);
        CustomerAddressLbl.setText(parts[4]);
    }

    private void showSelectedSeller() {
        int row = sellerAccountsTable.getSelectedRow();
        int index = sellerPage * SELLER_PER_PAGE + row;

        if (row < 0 || index >= seller.size()) {
            SellerStatusLbl.setText("");
            SellerNameLbl.setText("");
            SellerPhoneLbl.setText("");
            SellerPhoneValueLbl.setText("");
            SellerAddressLbl.setText("");
            SellerDetailsPnl.setVisible(false);
            return;
        }

        String[] parts = seller.get(index);
        SellerDetailsPnl.setVisible(true);
        SellerStatusLbl.setText(parts[0]);
        SellerNameLbl.setText(parts[1]);
        SellerPhoneLbl.setText(parts[3]);
        SellerPhoneValueLbl.setText(parts[3]);
        SellerAddressLbl.setText(parts[4]);
    }

    private void showPage(String page) {
        // Home part
        boolean home = page.equals("home");
        Summary_Report_Pnl.setVisible(home);
        Report_Details_Admin.setVisible(home);
        // Other pages
        SellersPnl.setVisible(page.equals("sellers"));
        CustomersPnl.setVisible(page.equals("customers"));
        CouriersPnl.setVisible(page.equals("couriers"));
        FeedbackPnl.setVisible(page.equals("feedbacks"));
        BansPnl.setVisible(page.equals("bans"));
        HistoryPnl.setVisible(page.equals("history"));
    }

    // This refresh accounts. Very helpful function when you ban and unban an account
    // because it will refresh your table every time you ban and unban an account
    private void refreshAccounts() {
        try {
            System.out.println("refreshed");
            couriers.clear();
            couriers.addAll(Files.readAccounts("courier"));

            customer.clear();
            customer.addAll(Files.readAccounts("customer"));

            seller.clear();
            seller.addAll(Files.readAccounts("seller"));

            //
            int _customerTotal = Files.customerTotal();
            int _sellerTotal = Files.sellerTotal();
            int _courierTotal = Files.courierTotal();
            int _totalPeople = Files.totalPeople();
            int _bannedAccountsTotal = Files.bannedAccountsTotal();

            customerTotal.setText("Customer: " + _customerTotal);
            sellerTotal.setText("Seller: " + _sellerTotal);
            courierTotal.setText("Courier: " + _courierTotal);
            showTotalPeople.setText(String.valueOf(_totalPeople));
            bannedAccountsTotal.setText(String.valueOf(_bannedAccountsTotal));

            generateTable();
            loadBannedAccounts();
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, e.getMessage());
        }
    }


    //==========Banning and unbanning funxtions============//

    // Generating Tables for Customer, Seller, and Courier ()
//    private void generateTable() {
//        String[] columns = {"Role", "Name", "Password", "Number", "Location"};
//        System.out.println("generate");
//
//        DefaultTableModel customerModel = new DefaultTableModel(columns, 0);
//        DefaultTableModel sellerModel = new DefaultTableModel(columns, 0);
//        DefaultTableModel courierModel = new DefaultTableModel(columns, 0);
//
//        // This
//        for (int i = 0; i < customer.size(); i++) {
//            customerModel.addRow(customer.get(i));
//        }
//        for (int i = 0; i < seller.size(); i++) {
//            sellerModel.addRow(seller.get(i));
//        }
//        for (int i = 0; i < couriers.size(); i++) {
//            courierModel.addRow(couriers.get(i));
//        }
//
//        customerAccountsTable.setModel(customerModel);
//        sellerAccountsTable.setModel(sellerModel);
//        courierAccountsTable.setModel(courierModel);
//    }
    private void generateTable() {
        String[] columns = {"Role", "Name", "Number", "Location", "Status"};

        DefaultTableModel customerModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        DefaultTableModel sellerModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        DefaultTableModel courierModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        try {
            addAccountRows(customerModel, customer);
            addAccountRows(sellerModel, seller);
            addAccountRows(courierModel, couriers);

            customerAccountsTable.setModel(customerModel);
            sellerAccountsTable.setModel(sellerModel);
            courierAccountsTable.setModel(courierModel);

        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, e.getMessage());
        }
    }

    private void addAccountRows(DefaultTableModel model, ArrayList<String[]> accounts) throws IOException {
        for (int i = 0; i < accounts.size(); i++) {
            String[] parts = accounts.get(i);
            String status = Files.isBanned(parts[0], parts[1]) ? "Banned" : "Active";
            model.addRow(new Object[]{parts[0], parts[1], parts[3], parts[4], status});
        }
    }


    private ArrayList<String[]> bannedAccounts = new ArrayList<>();
    // For loading the banned accounts in the Table
    private void loadBannedAccounts() {
        try {
            bannedAccounts = Files.readAccounts("banned");
            String[] columns = {"Name", "Role"};

            DefaultTableModel banModel = new DefaultTableModel(columns, 0) {
                @Override
                public boolean isCellEditable(int row, int column) {
                    return false;
                }
            };

            for (int i = 0; i < bannedAccounts.size(); i++) {
                String[] parts = bannedAccounts.get(i);
                banModel.addRow(new Object[]{parts[1], parts[0]});
            }

            BannedTbl.setModel(banModel);
            bannedAccountsTotal.setText(
                    String.valueOf(bannedAccounts.size())
            );

        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, e.getMessage());
        }
    }


    // Feature in Ban Table when clicking a banned account
    private void showSelectedBannedAccount() {
        int row = BannedTbl.getSelectedRow();

        if (row < 0 || row >= bannedAccounts.size()) {
            return;
        }

        String[] account = bannedAccounts.get(row);

        accountName.setText(account[1]);
        accountRole.setText(account[0]);

        if (account.length >= 6) {
            banReasonDisplayInLogIn.setText(account[5]);
        }
    }


    // Unbanning an account. Removing the account from the banned.txt and updating the table at the same time
    private void unbanSelectedAccount() {
        int row = BannedTbl.getSelectedRow();

        if (row < 0 || row >= bannedAccounts.size()) {
            JOptionPane.showMessageDialog(this, "Please select an account first");
            return;
        }

        String[] account = bannedAccounts.get(row);

        try {
            System.out.println("unbanning acc");

            Files.unbanAccount(account[0], account[1]);

            // This is for saving the action (unbanning) to the history
            Files.saveHistory("Unbanned", account[1], account[0], adminUsername);

            refreshAccounts();

            accountName.setText("");
            accountRole.setText("");
            banReasonDisplayInLogIn.setText("");

            JOptionPane.showMessageDialog(this, "Account successfully unbanned!");
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, e.getMessage());
        }
    }


    // Banning an account and giving the reason why it was banned
    private void banAccount(String role, String[] account) {
        String reason = JOptionPane.showInputDialog(this, "Reason for ban:");

        if (reason == null || reason.trim().isEmpty()) {
            return;
        }

        try {
            System.out.println("Banning acc");
            Files.banAccount(role, account, reason);

            // This is for saving the action (banning) to the history
            Files.saveHistory("Banned", account[1], account[0], adminUsername);

            refreshAccounts();

            CustomerDetailsPnl.setVisible(false);
            SellerDetailsPnl.setVisible(false);
            CourierDetailsPnl.setVisible(false);

            JOptionPane.showMessageDialog(this, "Account successfully banned!");

        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, e.getMessage());
        }
    }

    // THis is for removing an account
    private void removeAccount(String role, String[] account) {
        String reason = JOptionPane.showInputDialog(this, "Reason for removing:");

        if (reason == null || reason.trim().isEmpty()) {
            return;
        }

        try {
            System.out.println("Test account removal");
            Files.removeAccount(role, account, reason);

            Files.saveHistory("Removed", account[1], account[0], adminUsername);

            refreshAccounts();

            CustomerDetailsPnl.setVisible(false);
            SellerDetailsPnl.setVisible(false);
            CourierDetailsPnl.setVisible(false);

            JOptionPane.showMessageDialog(this, "Account successfully removed!");
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, e.getMessage());
        }
    }

    // Action details when a row in the history table is clicked
    private void showSelectedHistory() {
        int row = activityLogHistoryTbl.getSelectedRow();

        if (row < 0 || row >= historyList.size()) {
            accountGotWhat.setText("");
            accountUsernameRemovedAccount.setText("");
            accountTypeRemoved.setText("");
            reasonForRemoving.setText("");
            return;
        }

        String[] parts = historyList.get(row);
        accountGotWhat.setText("Account " + parts[0].toLowerCase());
        accountUsernameRemovedAccount.setText(parts[1]);
        accountTypeRemoved.setText(parts[2] + " account");
        reasonForRemoving.setText(getReason(parts[0], parts[2], parts[1]));
        //accountT
    }

    private String getReason(String action, String role, String username) {
        String fileName;
        String reason = "No reason saved";

        if (action.equals("Banned")) {
            fileName = "banned";
        } else if (action.equals("Removed")) {
            fileName = "removed";
        } else {
            return "Wala lang. Trip lang namin";
        }


        try {
            ArrayList<String[]> accounts = Files.readAccounts(fileName);
            for (int i = 0; i < accounts.size(); i++) {
                String[] parts = accounts.get(i);
                if (parts[0].equalsIgnoreCase(role) && parts[1].equals(username) && parts.length >= 6) {
                    reason = parts[5];
                }
            }
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, e.getMessage());
        }

        return reason;
    }

    //======== Feedback and Reports==========

    //Very helpful
    private DefaultTableModel makeModel(String[] columns) {
        return new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
    }

    // Reads the file again then shows the table
    private void loadReports() {
        try {
            allReports = Files.readReports();
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, e.getMessage());
        }

        showReports();
        updateReportCounts();
    }

    // Shows the reports and feedbacks that match the search, status, role, and the type button
    private void showReports() {
        System.out.println("Showing reports");
        DefaultTableModel model = makeModel(new String[]{"Type", "From", "Role", "Subject", "Category", "Status"});
        shownReports.clear();

        String text = allSearchSubmissionsReport.getText().trim().toLowerCase();
        String status = sortStatusReport.getSelectedItem().toString();
        String role = reportAndFeedbackSortAccountType.getSelectedItem().toString();

        // Default data
        int allSubs = 0;
        int rprts = 0;
        int feedbacks = 0;


        // The newest submission is shown first
        for (int i = allReports.size() - 1; i >= 0; i--) {
            String[] report = allReports.get(i);
            String words = (report[2] + " " + report[5] + " " + report[6] + " " + report[7]).toLowerCase();

            if (!words.contains(text)) {
                continue;
            }
            if (!status.equals("All statuses") && !report[9].equals(status)) {
                continue;
            }
            if (!role.equals("All roles") && !report[1].equals(role)) {
                continue;
            }

            // These are for the numbers in the 3 buttons
            allSubs++;
            if (report[0].equals("Report Issue")) {
                rprts++;
            } else {
                feedbacks++;
            }

            if (!reportType.equals("All") && !report[0].equals(reportType)) {
                continue;
            }

            shownReports.add(report);
            model.addRow(new Object[]{report[0], report[2], report[1], report[6], report[4], report[9]});
        }

        SubmissionsTbl.setModel(model);
        totalSubmissions.setText(shownReports.size() + " entries");
        allSubmissionsButton.setText("All (" + allSubs + ")");
        reportSubmissionsButton.setText("Reports (" + rprts + ")");
        feedSubmissionsButton.setText("Feedback (" + feedbacks + ")");
    }

    // Details when a report or feedback is clicked
    private void showSelectedReport() {
        int row = SubmissionsTbl.getSelectedRow();

        if (row < 0 || row >= shownReports.size()) {
            reportStatusLbl.setText("");
            reportInfoLbl.setText("");
            reportSubjectLbl.setText("");
            accountNameAndType.setText("");
            accountPhoneNum.setText("");
            reportMessage_feedbackMessage.setText("");
            return;
        }

        String[] reports = shownReports.get(row);

        if (reports[9].equals("New")) {
            reports[9] = "In review";
            SubmissionsTbl.setValueAt("In review", row, 5);

            try {
                Files.writeReports(allReports);
            } catch (IOException e) {
                JOptionPane.showMessageDialog(this, e.getMessage());
            }
        }

        reportStatusLbl.setText(reports[9]);
        reportInfoLbl.setText(reports[0] + " - " + reports[4]);
        reportSubjectLbl.setText(reports[6]);
        accountNameAndType.setText(reports[2] + " - " + reports[1]);
        accountPhoneNum.setText(reports[3]);
        reportMessage_feedbackMessage.setText(reports[7] + "\n\nRelated order: " + reports[5] + "\nAttachment: " + reports[8]);
    }

    // Mark resolved button
    private void markReportResolved() {
        int row = SubmissionsTbl.getSelectedRow();
        if (row < 0 || row >= shownReports.size()) {
            JOptionPane.showMessageDialog(this, "Please select a report or feedback first");
            return;
        }

        String[] rprt = shownReports.get(row);
        if (rprt[9].equals("Resolved")) {
            JOptionPane.showMessageDialog(this, "This is already resolved");
            return;
        }

        rprt[9] = "Resolved";
        rprt[10] = LocalDate.now().toString();

        try {
            System.out.println("Test mark");
            Files.writeReports(allReports);
            showReports();
            updateReportCounts();
            JOptionPane.showMessageDialog(this, "Marked as resolved!");
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, e.getMessage());
        }
    }

    // Open reports and Resolved today in the Home page
    private void updateReportCounts() {
        int resolvedToday = 0;
        String currentDate = LocalDate.now().toString();
        int open = 0;

        for (int i = 0; i < allReports.size(); i++) {
            String[] rprts = allReports.get(i);

            if (rprts[0].equals("Report Issue") && !rprts[9].equals("Resolved")) {
                open++;
            }
            if (rprts[10].equals(currentDate)) {
                resolvedToday++;
            }
        }

        openReportsLbl.setText(String.valueOf(open));
        resolvedTodayLbl.setText(String.valueOf(resolvedToday));
    }
}
