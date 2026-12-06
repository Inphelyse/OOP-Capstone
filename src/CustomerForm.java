import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.*;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.io.*;
import java.util.ArrayList;

public class CustomerForm extends JFrame {
    // Exact bindings from CustomerForm.form
    private JPanel pnlMain;
    private JPanel CustomerHeaderPnl;
    private JTextField txtSearch;
    private JButton btnSearch;
    private JButton logOutCustomer;
    private JPanel CustomerNavigationPnl;
    private JButton btnShop;
    private JButton btnMyCart;
    private JButton btnMyOrders;
    private JButton btnMyAccount;
    private JButton btnReport;
    private JPanel RightShowCasePnl;
    private JPanel MyCartPnl;
    private JPanel OrderedItems;
    private JButton btnProceedCheckout;
    private JPanel showCaseItemPnl;
    private JLabel UserNameJLbl;
    private JPanel AllproductsPnl;
    private JScrollPane shopScrollPane;
    private JPanel InsertItemsPnl;
    private JPanel TrackOrderPnl;
    private JProgressBar orderProgressBar;
    private JPanel MyAccountPnl;
    private JButton btnEditProfile;
    private JButton btnEditAddress;
    private JButton btnChangePassword;
    private JPanel ReportFeedbackPnl;
    private JRadioButton rbReportIssue;
    private JRadioButton rbShareFeedback;
    private JComboBox cmbCategory;
    private JTextField txtRelatedOrder;
    private JTextField txtSubject;
    private JTextArea txtDetails;
    private JLabel lblCharCount;
    private JButton btnSubmitReport;
    private JButton btnCancelReport;

    private String attachedFileName = "None";
    private String selectedOrderId = "";
    private boolean isSearchFiltered = false;

    public CustomerForm(CustomerClass customer) {
        setContentPane(pnlMain);
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        ensureFoldersExist();
        showPage("Shop");
        UserNameJLbl.setText("Hello! " + customer.getName() + " What's on your mind?");

        // 1. Load saved cart, shop products, account info, and cart badge
        loadCartFromFile(customer);
        loadProducts(customer, "");
        loadAccountUI(customer);
        updateCartBadges(customer);

        // 2. Setup Search Bar, My Account dialogs, and Report/Feedback
        setupSearchBar(customer);
        setupAccountButtons(customer);
        setupReportFeedback(customer);

        // 3. MY CART BUTTON
        btnMyCart.addActionListener(e -> {
            setActiveButton(btnMyCart);
            loadCartItems(customer);
            showPage("Cart");
        });

        // 4. PROCEED TO CHECKOUT BUTTON
        btnProceedCheckout.addActionListener(e -> {
            if (customer.cart.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Your cart is empty!");
                return;
            }

            // Re-check stock and seller availability before placing the order
            if (!validateCartBeforeCheckout(customer)) {
                loadCartItems(customer);
                return;
            }

            String orderId = saveOrderToFile(customer);
            if (orderId.isEmpty()) {
                return;
            }

            selectedOrderId = orderId;
            clearCartFile(customer);
            loadCartItems(customer);
            updateCartBadges(customer);

            JOptionPane.showMessageDialog(this, "Order #" + orderId + " placed!");
            setActiveButton(btnMyOrders);
            loadMyOrders(customer);
            showPage("TrackOrder");
        });

        // 5. MY ORDERS BUTTON
        btnMyOrders.addActionListener(e -> {
            setActiveButton(btnMyOrders);
            loadMyOrders(customer);
            showPage("TrackOrder");
        });


        btnShop.addActionListener(e -> {
            setActiveButton(btnShop);
            showPage("Shop");
        });

        btnMyAccount.addActionListener(e -> {
            setActiveButton(btnMyAccount);
            loadAccountUI(customer);
            showPage("MyAccount");
        });

        btnReport.addActionListener(e -> {
            setActiveButton(null);
            loadReportReplyInfo(customer);
            showPage("ReportFeedback");
        });

        logOutCustomer.addActionListener(d -> {
            BossStore.showLogInPanel();
            this.dispose();
        });

        shopScrollPane.setBorder(null);
        shopScrollPane.getViewport().setBackground(Color.decode("#232D4D"));
        shopScrollPane.getVerticalScrollBar().setUnitIncrement(16);
    }

    private void ensureFoldersExist() {
        try {
            File personsDir = new File("Persons");
            if (!personsDir.exists() && !personsDir.mkdirs()) {
                JOptionPane.showMessageDialog(this, "Could not create Persons folder.");
            }

            File itemsDir = new File("Items");
            if (!itemsDir.exists() && !itemsDir.mkdirs()) {
                JOptionPane.showMessageDialog(this, "Could not create Items folder.");
            }

            File reportDir = new File("FeedBack and Reports");
            if (!reportDir.exists() && !reportDir.mkdirs()) {
                JOptionPane.showMessageDialog(this, "Could not create FeedBack and Reports folder.");
            }
        } catch (SecurityException ex) {
            JOptionPane.showMessageDialog(this, "Folder permission error: " + ex.getMessage());
        }
    }

    private void showPage(String panel) {
        MyCartPnl.setVisible(panel.equals("Cart"));
        TrackOrderPnl.setVisible(panel.equals("TrackOrder"));
        MyAccountPnl.setVisible(panel.equals("MyAccount"));
        ReportFeedbackPnl.setVisible(panel.equals("ReportFeedback"));
        showCaseItemPnl.setVisible(panel.equals("Shop"));
    }

    private void setActiveButton(JButton activeButton) {
        JButton[] buttons = {btnShop, btnMyCart, btnMyOrders, btnMyAccount};
        for (int i = 0; i < buttons.length; i++) {
            if (buttons[i] == activeButton) {
                buttons[i].setBackground(Color.decode("#F5A624"));
                buttons[i].setForeground(Color.decode("#1B2341"));
                buttons[i].setOpaque(true);
                buttons[i].setContentAreaFilled(true);
            } else {
                buttons[i].setForeground(Color.decode("#B8C0D6"));
                buttons[i].setOpaque(false);
                buttons[i].setContentAreaFilled(false);
            }
        }
    }

    // =========================================================================
    // 1. SEARCH BAR (FILTERS BY PRODUCT NAME OR SELLER)
    // =========================================================================
    private void setupSearchBar(CustomerClass customer) {
        String placeholder = "Search products or sellers";

        txtSearch.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                if (txtSearch.getText().equals(placeholder)) {
                    txtSearch.setText("");
                    txtSearch.setForeground(Color.BLACK);
                }
            }

            @Override
            public void focusLost(FocusEvent e) {
                if (txtSearch.getText().trim().isEmpty()) {
                    txtSearch.setText(placeholder);
                    txtSearch.setForeground(Color.GRAY);
                }
            }
        });

        // Search only runs when clicking the Search button or pressing Enter
        btnSearch.addActionListener(e -> runSearch(customer));
        txtSearch.addActionListener(e -> runSearch(customer));

        // Auto-reload all products only when the user clears a previous search
        txtSearch.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { }
            public void changedUpdate(DocumentEvent e) { }

            public void removeUpdate(DocumentEvent e) {
                if (txtSearch.getText().trim().isEmpty() && isSearchFiltered) {
                    isSearchFiltered = false;
                    loadProducts(customer, "");
                }
            }
        });
    }

    private void runSearch(CustomerClass customer) {
        String text = txtSearch.getText().trim();
        if (text.equals("Search products or sellers")) {
            text = "";
        }
        isSearchFiltered = !text.isEmpty();
        loadProducts(customer, text);
    }

    // =========================================================================
    // 2. MY ACCOUNT: DISPLAY & SINGLE-FORM JOPTIONPANE EDITING
    // File: Persons/customer.txt
    // Format: role|name|password|phoneNum|address
    // =========================================================================
    private File getCustomerFile() {
        return new File("Persons/customer.txt");
    }

    private void loadAccountUI(CustomerClass customer) {
        JPanel leftCol = (JPanel) MyAccountPnl.getComponent(2);
        JPanel personalCard = (JPanel) leftCol.getComponent(0);
        JPanel addressCard = (JPanel) leftCol.getComponent(1);

        JLabel lblFullName = (JLabel) personalCard.getComponent(4);
        JLabel lblEmail = (JLabel) personalCard.getComponent(6);
        JLabel lblPhone = (JLabel) personalCard.getComponent(8);
        JLabel lblType = (JLabel) personalCard.getComponent(10);

        lblFullName.setText(customer.getName());
        lblEmail.setText(customer.getName().toLowerCase().replace(" ", ".") + "@amatobuzz.com");
        lblPhone.setText(customer.getPhoneNum());
        lblType.setText(customer.readType());

        JLabel lblAddrName = (JLabel) addressCard.getComponent(4);
        JLabel lblAddrText = (JLabel) addressCard.getComponent(5);
        lblAddrName.setText(customer.getName());
        lblAddrText.setText("<html>" + customer.getAddress() + "</html>");
    }

    private void setupAccountButtons(CustomerClass customer) {
        // Edit Profile (1 Whole Form: Name + Phone Number + Optional New Password)
        btnEditProfile.addActionListener(e -> {
            JTextField txtName = new JTextField(customer.getName(), 22);
            JTextField txtPhone = new JTextField(customer.getPhoneNum(), 22);
            JPasswordField txtNewPass = new JPasswordField(22);

            JPanel formPanel = new JPanel(new GridLayout(0, 1, 0, 6));
            formPanel.add(new JLabel("Full Name:"));
            formPanel.add(txtName);
            formPanel.add(new JLabel("Phone Number:"));
            formPanel.add(txtPhone);
            formPanel.add(new JLabel("New Password (leave blank to keep current):"));
            formPanel.add(txtNewPass);

            while (true) {
                int result = JOptionPane.showConfirmDialog(
                        this,
                        formPanel,
                        "Edit Profile",
                        JOptionPane.OK_CANCEL_OPTION,
                        JOptionPane.PLAIN_MESSAGE
                );

                if (result != JOptionPane.OK_OPTION) {
                    return;
                }

                String newName = txtName.getText().trim();
                String newPhone = txtPhone.getText().trim();
                String newPass = new String(txtNewPass.getPassword()).trim();

                if (newName.isEmpty() || newPhone.isEmpty()) {
                    JOptionPane.showMessageDialog(this, "Name and phone number cannot be empty!");
                    continue;
                }
                if (newName.contains("|") || newPhone.contains("|") || newPass.contains("|")) {
                    JOptionPane.showMessageDialog(this, "Do not use '|' in your details.");
                    txtNewPass.setText("");
                    continue;
                }
                if (!isValidPhoneNumber(newPhone)) {
                    JOptionPane.showMessageDialog(this, "Please enter a valid phone number (7 to 15 digits).");
                    continue;
                }
                if (!newName.equalsIgnoreCase(customer.getName()) && Files.findAccount(newName) != null) {
                    JOptionPane.showMessageDialog(this, "That username is already taken.");
                    continue;
                }
                if (!newPass.isEmpty() && newPass.length() < 8) {
                    JOptionPane.showMessageDialog(this, "New password must be at least 8 characters.");
                    txtNewPass.setText("");
                    continue;
                }

                String oldName = customer.getName();
                customer.setName(newName);
                customer.setPhoneNum(newPhone);
                if (!newPass.isEmpty()) {
                    customer.setPassword(newPass);
                }

                UserNameJLbl.setText("Hello! " + customer.getName() + " What's on your mind?");

                boolean saved = updateCustomerFile(oldName, customer);
                updateOrderedItemsName(oldName, customer.getName());
                saveCartToFile(customer, oldName);
                loadAccountUI(customer);
                loadReportReplyInfo(customer);

                if (saved) {
                    JOptionPane.showMessageDialog(this, "Profile updated in Persons/customer.txt!");
                }
                return;
            }
        });

        // Edit / Add Shipping Address (1 Whole Form: Recipient Name + Address)
        btnEditAddress.addActionListener(e -> editAddressDialog(customer));


        // Change Password (1 Whole Form: Current + New + Confirm Password, loops on mistake)
        btnChangePassword.addActionListener(e -> {
            JPasswordField txtCurrent = new JPasswordField(20);
            JPasswordField txtNew = new JPasswordField(20);
            JPasswordField txtConfirm = new JPasswordField(20);

            JPanel formPanel = new JPanel(new GridLayout(0, 1, 0, 6));
            formPanel.add(new JLabel("Current Password:"));
            formPanel.add(txtCurrent);
            formPanel.add(new JLabel("New Password:"));
            formPanel.add(txtNew);
            formPanel.add(new JLabel("Confirm New Password:"));
            formPanel.add(txtConfirm);

            while (true) {
                int result = JOptionPane.showConfirmDialog(
                        this,
                        formPanel,
                        "Change Password",
                        JOptionPane.OK_CANCEL_OPTION,
                        JOptionPane.PLAIN_MESSAGE
                );

                if (result != JOptionPane.OK_OPTION) {
                    return;
                }

                String currentPass = new String(txtCurrent.getPassword());
                String newPass = new String(txtNew.getPassword()).trim();
                String confirmPass = new String(txtConfirm.getPassword()).trim();

                if (!currentPass.equals(customer.getPassword())) {
                    JOptionPane.showMessageDialog(this, "Incorrect current password!");
                    txtCurrent.setText("");
                    txtNew.setText("");
                    txtConfirm.setText("");
                    continue;
                }
                if (newPass.isEmpty()) {
                    JOptionPane.showMessageDialog(this, "New password cannot be empty!");
                    txtNew.setText("");
                    txtConfirm.setText("");
                    continue;
                }
                if (newPass.length() < 8) {
                    JOptionPane.showMessageDialog(this, "New password must be at least 8 characters.");
                    txtNew.setText("");
                    txtConfirm.setText("");
                    continue;
                }
                if (newPass.contains("|")) {
                    JOptionPane.showMessageDialog(this, "Password cannot contain '|'.");
                    txtNew.setText("");
                    txtConfirm.setText("");
                    continue;
                }
                if (!newPass.equals(confirmPass)) {
                    JOptionPane.showMessageDialog(this, "New passwords do not match!");
                    txtNew.setText("");
                    txtConfirm.setText("");
                    continue;
                }

                customer.setPassword(newPass);
                if (updateCustomerFile(customer.getName(), customer)) {
                    JOptionPane.showMessageDialog(this, "Password updated in Persons/customer.txt!");
                }
                return;
            }
        });
    }

    private void editAddressDialog(CustomerClass customer) {
        JTextField txtRecipient = new JTextField(customer.getName(), 22);
        JTextArea txtFullAddress = new JTextArea(customer.getAddress(), 3, 22);
        txtFullAddress.setLineWrap(true);
        txtFullAddress.setWrapStyleWord(true);
        JScrollPane scrollAddr = new JScrollPane(txtFullAddress);

        JPanel formPanel = new JPanel(new GridLayout(0, 1, 0, 6));
        formPanel.add(new JLabel("Recipient Name:"));
        formPanel.add(txtRecipient);
        formPanel.add(new JLabel("Complete Shipping Address:"));
        formPanel.add(scrollAddr);

        while (true) {
            int result = JOptionPane.showConfirmDialog(
                    this,
                    formPanel,
                    "Shipping Address",
                    JOptionPane.OK_CANCEL_OPTION,
                    JOptionPane.PLAIN_MESSAGE
            );

            if (result != JOptionPane.OK_OPTION) {
                return;
            }

            String newName = txtRecipient.getText().trim();
            String newAddr = txtFullAddress.getText().trim().replace("\n", ", ");

            if (newName.isEmpty() || newAddr.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Recipient name and address cannot be empty!");
                continue;
            }
            if (newName.contains("|") || newAddr.contains("|")) {
                JOptionPane.showMessageDialog(this, "Do not use '|' in name or address.");
                continue;
            }
            if (!newName.equalsIgnoreCase(customer.getName()) && Files.findAccount(newName) != null) {
                JOptionPane.showMessageDialog(this, "That username is already taken.");
                continue;
            }

            String oldName = customer.getName();
            customer.setName(newName);
            customer.setAddress(newAddr);
            UserNameJLbl.setText("Hello! " + customer.getName() + " What's on your mind?");

            boolean saved = updateCustomerFile(oldName, customer);
            updateOrderedItemsName(oldName, customer.getName());
            saveCartToFile(customer, oldName);
            loadAccountUI(customer);
            loadReportReplyInfo(customer);
            if (saved) {
                JOptionPane.showMessageDialog(this, "Shipping address updated in Persons/customer.txt!");
            }
            return;
        }
    }

    private boolean updateCustomerFile(String matchName, CustomerClass customer) {
        File file = getCustomerFile();
        ArrayList<String> lines = new ArrayList<>();
        boolean updated = false;

        try {
            File parent = file.getParentFile();
            if (parent != null && !parent.exists()) {
                parent.mkdirs();
            }

            if (file.exists()) {
                BufferedReader br = new BufferedReader(new FileReader(file));
                String line;
                while ((line = br.readLine()) != null) {
                    if (line.trim().isEmpty()) {
                        continue;
                    }
                    String delimiter = line.contains("|") ? "\\|" : ",";
                    String joiner = line.contains("|") ? "|" : ",";
                    String[] parts = line.split(delimiter);

                    // Format: role|name|password|phoneNum|address
                    if (parts.length >= 5 && parts[1].trim().equalsIgnoreCase(matchName.trim())) {
                        String newLine = parts[0].trim() + joiner
                                + customer.getName() + joiner
                                + customer.getPassword() + joiner
                                + customer.getPhoneNum() + joiner
                                + customer.getAddress();
                        lines.add(newLine);
                        updated = true;
                    } else if (parts.length == 4 && parts[0].trim().equalsIgnoreCase(matchName.trim())) {
                        // Legacy 4-column fallback: name|password|phoneNum|address
                        String newLine = customer.getName() + joiner
                                + customer.getPassword() + joiner
                                + customer.getPhoneNum() + joiner
                                + customer.getAddress();
                        lines.add(newLine);
                        updated = true;
                    } else {
                        lines.add(line);
                    }
                }
                br.close();
            }

            if (!updated) {
                String role = customer.readType() != null && !customer.readType().isEmpty()
                        ? customer.readType()
                        : "Customer";
                lines.add(role + "|" + customer.getName() + "|" + customer.getPassword() + "|" + customer.getPhoneNum() + "|" + customer.getAddress());
            }

            BufferedWriter bw = new BufferedWriter(new FileWriter(file, false));
            for (int i = 0; i < lines.size(); i++) {
                bw.write(lines.get(i));
                bw.newLine();
            }
            bw.close();
            return true;
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "Failed to update Persons/customer.txt: " + e.getMessage());
            return false;
        }
    }

    // Checks that a phone number contains only digits and is 7 to 15 digits long
    private boolean isValidPhoneNumber(String phone) {
        if (phone.length() < 7 || phone.length() > 15) {
            return false;
        }
        for (int i = 0; i < phone.length(); i++) {
            char c = phone.charAt(i);
            if (c < '0' || c > '9') {
                return false;
            }
        }
        return true;
    }

    // Uses Items/orderedItems.txt consistently across all forms (Seller, Courier, Admin, Customer)
    private File getOrderedItemsFile() {
        File lower = new File("Items/orderedItems.txt");
        if (lower.exists()) {
            return lower;
        }
        File upper = new File("Items/OrderedItems.txt");
        if (upper.exists()) {
            return upper;
        }
        return lower;
    }

    private void updateOrderedItemsName(String oldName, String newName) {
        File file = getOrderedItemsFile();
        if (!file.exists()) {
            return;
        }

        ArrayList<String> lines = new ArrayList<>();
        try {
            BufferedReader br = new BufferedReader(new FileReader(file));
            String line;
            while ((line = br.readLine()) != null) {
                if (line.trim().isEmpty()) {
                    continue;
                }
                String[] parts = line.split("\\|");
                if (parts.length >= 9 && parts[1].trim().equalsIgnoreCase(oldName.trim())) {
                    parts[1] = newName;
                    lines.add(String.join("|", parts));
                } else {
                    lines.add(line);
                }
            }
            br.close();

            BufferedWriter bw = new BufferedWriter(new FileWriter(file, false));
            for (int i = 0; i < lines.size(); i++) {
                bw.write(lines.get(i));
                bw.newLine();
            }
            bw.close();
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "Failed to update Items/OrderedItems.txt: " + e.getMessage());
        }
    }

    // =========================================================================
    // 3. REPORT & FEEDBACK: SAVE TO FeedBack and Reports/Feedbacks_Report.txt
    // =========================================================================
    private void loadReportReplyInfo(CustomerClass customer) {
        JPanel rightCol = (JPanel) ReportFeedbackPnl.getComponent(3);
        JPanel replyCard = (JPanel) rightCol.getComponent(1);
        JLabel lblSubmittingAs = (JLabel) replyCard.getComponent(2);
        JLabel lblReplyContact = (JLabel) replyCard.getComponent(3);
        JLabel lblReplyNote = (JLabel) replyCard.getComponent(4);

        lblSubmittingAs.setText("I'm submitting as " + customer.getName());
        lblReplyContact.setText(customer.getPhoneNum());
        lblReplyNote.setText("Updates will be sent to this phone number.");
    }

    private void setupReportFeedback(CustomerClass customer) {
        loadReportReplyInfo(customer);

        rbReportIssue.addActionListener(e -> {
            rbReportIssue.setBackground(Color.decode("#F5A624"));
            rbShareFeedback.setBackground(Color.WHITE);
            btnSubmitReport.setText("Submit report");
        });

        rbShareFeedback.addActionListener(e -> {
            rbShareFeedback.setBackground(Color.decode("#F5A624"));
            rbReportIssue.setBackground(Color.WHITE);
            btnSubmitReport.setText("Submit feedback");
        });

        String subjectPlaceholder = "Briefly describe your issue";
        txtSubject.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                if (txtSubject.getText().equals(subjectPlaceholder)) {
                    txtSubject.setText("");
                }
            }

            @Override
            public void focusLost(FocusEvent e) {
                if (txtSubject.getText().trim().isEmpty()) {
                    txtSubject.setText(subjectPlaceholder);
                }
            }
        });

        String detailsPlaceholder = "What happened? Include any details that can help us understand the issue.";
        txtDetails.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                if (txtDetails.getText().equals(detailsPlaceholder)) {
                    txtDetails.setText("");
                }
            }

            @Override
            public void focusLost(FocusEvent e) {
                if (txtDetails.getText().trim().isEmpty()) {
                    txtDetails.setText(detailsPlaceholder);
                    lblCharCount.setText("0 / 1,000 characters");
                }
            }
        });

        txtDetails.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { updateCount(); }
            public void removeUpdate(DocumentEvent e) { updateCount(); }
            public void changedUpdate(DocumentEvent e) { updateCount(); }

            private void updateCount() {
                String text = txtDetails.getText();
                if (text.equals(detailsPlaceholder)) {
                    lblCharCount.setText("0 / 1,000 characters");
                } else {
                    lblCharCount.setText(text.length() + " / 1,000 characters");
                    if (text.length() > 1000) {
                        lblCharCount.setForeground(Color.RED);
                    } else {
                        lblCharCount.setForeground(Color.decode("#B8C0D6"));
                    }
                }
            }
        });


        btnSubmitReport.addActionListener(e -> {
            String subject = txtSubject.getText().trim();
            String details = txtDetails.getText().trim();

            if (subject.isEmpty() || subject.equals(subjectPlaceholder)) {
                JOptionPane.showMessageDialog(this, "Please enter a Subject.");
                return;
            }
            if (details.isEmpty() || details.equals(detailsPlaceholder)) {
                JOptionPane.showMessageDialog(this, "Please enter the Details.");
                return;
            }
            if (details.length() > 1000) {
                JOptionPane.showMessageDialog(this, "Details cannot exceed 1,000 characters.");
                return;
            }

            String type = rbReportIssue.isSelected() ? "Report Issue" : "Feedback";
            Object selectedCategory = cmbCategory.getSelectedItem();
            String category = selectedCategory != null ? selectedCategory.toString() : "General";
            String relatedOrder = txtRelatedOrder.getText().trim();
            if (relatedOrder.isEmpty()) {
                relatedOrder = "N/A";
            }

            String cleanDetails = details.replace("\n", " ").replace("|", "/");
            String cleanSubject = subject.replace("|", "/");

            try {
                File folder = new File("FeedBack and Reports");
                if (!folder.exists()) {
                    folder.mkdirs();
                }

                File reportFile = new File(folder, "Feedbacks_Report.txt");
                BufferedWriter bw = new BufferedWriter(new FileWriter(reportFile, true));

                String line = type + "|" + "Customer|"
                        + customer.getName() + "|"
                        + customer.getPhoneNum() + "|"
                        + category + "|"
                        + relatedOrder + "|"
                        + cleanSubject + "|"
                        + cleanDetails + "|"
                        + attachedFileName;

                bw.write(line);
                bw.newLine();
                bw.close();

                JOptionPane.showMessageDialog(this, type + " submitted! Saved to FeedBack and Reports/Feedbacks_Report.txt");

                txtRelatedOrder.setText("");
                txtSubject.setText(subjectPlaceholder);
                txtDetails.setText(detailsPlaceholder);
                lblCharCount.setText("0 / 1,000 characters");
                attachedFileName = "None";


            } catch (IOException ex) {
                JOptionPane.showMessageDialog(this, "Error saving report: " + ex.getMessage());
            }
        });

        btnCancelReport.addActionListener(e -> {
            setActiveButton(btnShop);
            showPage("Shop");
        });
    }

    // =========================================================================
    // 4. CHECKOUT: VALIDATE CART & WRITE TO Items/orderedItems.txt
    // Format: orderId|customerName|address|seller|itemName|imagePath|price|qty|status
    // =========================================================================

    // Checks every cart item against Items/Items.txt before checkout
    // (catches out-of-stock items or products whose seller was banned/removed)
    private boolean validateCartBeforeCheckout(CustomerClass customer) {
        for (int i = 0; i < customer.cart.size(); i++) {
            Item item = customer.cart.get(i);
            int availableStock = getAvailableStock(item.getName(), item.getSeller());

            if (availableStock == -1) {
                JOptionPane.showMessageDialog(this,
                        "\"" + item.getName() + "\" by " + item.getSeller()
                                + " is no longer available.\nPlease remove it from your cart before checking out.");
                return false;
            }

            if (availableStock == 0) {
                JOptionPane.showMessageDialog(this,
                        "\"" + item.getName() + "\" is currently out of stock.\nPlease remove it from your cart.");
                return false;
            }

            if (item.getQuantity() > availableStock) {
                JOptionPane.showMessageDialog(this,
                        "Not enough stock for \"" + item.getName() + "\".\n"
                                + "Available: " + availableStock + " | In your cart: " + item.getQuantity()
                                + "\nPlease lower the quantity before checking out.");
                return false;
            }
        }
        return true;
    }

    // Generates a random AB-XXXXX order ID that does not already exist in orderedItems.txt
    private String generateUniqueOrderId() {
        ArrayList<String> existingIds = new ArrayList<>();
        File orderFile = getOrderedItemsFile();

        if (orderFile.exists()) {
            try (BufferedReader br = new BufferedReader(new FileReader(orderFile))) {
                String line;
                while ((line = br.readLine()) != null) {
                    if (line.trim().isEmpty()) {
                        continue;
                    }
                    String[] parts = line.split("\\|");
                    if (parts.length > 0 && !existingIds.contains(parts[0].trim())) {
                        existingIds.add(parts[0].trim());
                    }
                }
            } catch (IOException e) {
                // If reading fails, still fall back to a random ID below
            }
        }

        String orderId;
        do {
            orderId = "AB-" + (int) (Math.random() * 90000 + 10000);
        } while (existingIds.contains(orderId));

        return orderId;
    }

    private String saveOrderToFile(CustomerClass customer) {
        String orderId = generateUniqueOrderId();

        try {
            File itemsDir = new File("Items");
            if (!itemsDir.exists()) {
                itemsDir.mkdirs();
            }

            // Each Item in customer.cart is already unique and holds its own quantity
            File orderFile = getOrderedItemsFile();
            BufferedWriter bw = new BufferedWriter(new FileWriter(orderFile, true));
            for (int i = 0; i < customer.cart.size(); i++) {
                Item item = customer.cart.get(i);

                String line = orderId + "|"
                        + customer.getName() + "|"
                        + customer.getAddress() + "|"
                        + item.getSeller() + "|"
                        + item.getName() + "|"
                        + item.getImagePath() + "|"
                        + item.getPrice() + "|"
                        + item.getQuantity() + "|"
                        + "Pending";

                bw.write(line);
                bw.newLine();
            }
            bw.close();
            return orderId;
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "Error saving order to Items/orderedItems.txt: " + e.getMessage());
            return "";
        }
    }

    // =========================================================================
    // 5. MY ORDERS: READ STATUS & SWITCH BETWEEN ALL CUSTOMER ORDERS
    // =========================================================================
    private void loadMyOrders(CustomerClass customer) {
        ArrayList<String[]> myOrders = new ArrayList<>();
        ArrayList<String> orderIds = new ArrayList<>();

        try {
            File file = getOrderedItemsFile();
            if (file.exists()) {
                BufferedReader br = new BufferedReader(new FileReader(file));
                String line;
                while ((line = br.readLine()) != null) {
                    if (line.trim().isEmpty()) {
                        continue;
                    }
                    String[] parts = line.split("\\|");
                    if (parts.length >= 9 && parts[1].trim().equalsIgnoreCase(customer.getName().trim())) {
                        myOrders.add(parts);
                        String id = parts[0].trim();
                        if (!orderIds.contains(id)) {
                            orderIds.add(id);
                        }
                    }
                }
                br.close();
            }
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "Error reading Items/orderedItems.txt: " + e.getMessage());
        }

        JLabel lblOrderSub = (JLabel) TrackOrderPnl.getComponent(1);
        JPanel leftCol = (JPanel) TrackOrderPnl.getComponent(3);
        JPanel statusCard = (JPanel) leftCol.getComponent(0);
        JPanel updatesCard = (JPanel) leftCol.getComponent(1);
        JPanel shipmentCard = (JPanel) TrackOrderPnl.getComponent(4);

        JLabel lblHeadline = (JLabel) statusCard.getComponent(0);
        JLabel lblStatusText = (JLabel) statusCard.getComponent(1);

        if (myOrders.isEmpty()) {
            selectedOrderId = "";
            lblOrderSub.setText("No orders placed yet.");
            lblHeadline.setText("You have no active orders");
            lblStatusText.setText("Order something from the Shop first.");
            orderProgressBar.setValue(0);
            orderProgressBar.setString("0%");
            updatesCard.removeAll();
            TrackOrderPnl.revalidate();
            TrackOrderPnl.repaint();
            return;
        }

        if (selectedOrderId.isEmpty() || !orderIds.contains(selectedOrderId)) {
            selectedOrderId = orderIds.get(orderIds.size() - 1);
        }

        ArrayList<String[]> currentOrder = new ArrayList<>();
        int totalQty = 0;
        double subtotal = 0.0;

        for (int i = 0; i < myOrders.size(); i++) {
            String[] row = myOrders.get(i);
            if (row[0].trim().equals(selectedOrderId)) {
                currentOrder.add(row);
                try {
                    double price = Double.parseDouble(row[6].trim());
                    int qty = Integer.parseInt(row[7].trim());
                    subtotal += price * qty;
                    totalQty += qty;
                } catch (NumberFormatException ex) {
                    JOptionPane.showMessageDialog(this, "Bad number format in orderedItems.txt for order " + selectedOrderId);
                }
            }
        }

        int progress = 25;
        String currentStatus = "Pending";

        // Pick the highest status stage reached across the items in this order
        for (int i = 0; i < currentOrder.size(); i++) {
            String st = currentOrder.get(i)[8].trim();
            int itemProgress = 25;
            String itemStatus = "Pending";

            if (st.equalsIgnoreCase("Delivered")) {
                itemProgress = 100;
                itemStatus = "Delivered";
            } else if (st.equalsIgnoreCase("In transit") || st.equalsIgnoreCase("To be delivered") || st.equalsIgnoreCase("Shipping")) {
                itemProgress = 75;
                itemStatus = "In transit";
            } else if (st.equalsIgnoreCase("To be grabbed")) {
                itemProgress = 75;
                itemStatus = "To be grabbed";
            } else if (st.equalsIgnoreCase("Accepted") || st.equalsIgnoreCase("Approved")) {
                itemProgress = 50;
                itemStatus = "Approved by seller (Packed)";
            }

            if (itemProgress > progress) {
                progress = itemProgress;
                currentStatus = itemStatus;
            }
        }

        lblOrderSub.setText("Order #" + selectedOrderId + " · " + totalQty + " items (Total orders: " + orderIds.size() + ")");
        lblStatusText.setText("Status: " + currentStatus);
        orderProgressBar.setValue(progress);
        orderProgressBar.setString(progress + "% - " + currentStatus);

        if (progress == 25) {
            lblHeadline.setText("Waiting for seller to accept");
        } else if (progress == 50) {
            lblHeadline.setText("Seller accepted — order packed");
        } else if (progress == 75) {
            lblHeadline.setText("Your order is on its way");
        } else {
            lblHeadline.setText("Your order has been delivered!");
        }

        JLabel lblStep1 = (JLabel) statusCard.getComponent(3);
        JLabel lblStep2 = (JLabel) statusCard.getComponent(4);
        JLabel lblStep3 = (JLabel) statusCard.getComponent(5);
        JLabel lblStep4 = (JLabel) statusCard.getComponent(6);

        Color gold = new Color(0xF5A624);
        Color muted = new Color(0xB8C0D6);
        lblStep1.setForeground(progress >= 25 ? gold : muted);
        lblStep2.setForeground(progress >= 50 ? gold : muted);
        lblStep3.setForeground(progress >= 75 ? gold : muted);
        lblStep4.setForeground(progress >= 100 ? gold : muted);

        updatesCard.removeAll();
        updatesCard.setLayout(new BorderLayout(0, 8));

        // Top section: order selector (scrollable horizontally if there are many orders)
        JPanel topSection = new JPanel();
        topSection.setLayout(new BoxLayout(topSection, BoxLayout.Y_AXIS));
        topSection.setOpaque(false);

        if (orderIds.size() > 1) {
            JPanel switchRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 2));
            switchRow.setOpaque(false);
            JLabel lblPick = new JLabel("Select order:");
            lblPick.setForeground(Color.WHITE);
            lblPick.setFont(new Font("SansSerif", Font.BOLD, 12));
            switchRow.add(lblPick);

            for (int i = 0; i < orderIds.size(); i++) {
                String id = orderIds.get(i);
                JButton btnOrd = new JButton("#" + id);
                btnOrd.setFocusPainted(false);
                if (id.equals(selectedOrderId)) {
                    btnOrd.setBackground(gold);
                    btnOrd.setForeground(Color.decode("#1B2341"));
                } else {
                    btnOrd.setBackground(Color.WHITE);
                    btnOrd.setForeground(Color.decode("#1B2341"));
                }
                btnOrd.addActionListener(e -> {
                    selectedOrderId = id;
                    loadMyOrders(customer);
                });
                switchRow.add(btnOrd);
            }

            JScrollPane switchScroll = new JScrollPane(switchRow,
                    JScrollPane.VERTICAL_SCROLLBAR_NEVER,
                    JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED);
            switchScroll.setBorder(null);
            switchScroll.setOpaque(false);
            switchScroll.getViewport().setOpaque(false);
            switchScroll.setPreferredSize(new Dimension(0, 44));
            topSection.add(switchScroll);
        }

        JLabel title = new JLabel("Order items & status");
        title.setFont(new Font("SansSerif", Font.BOLD, 16));
        title.setForeground(Color.WHITE);
        title.setBorder(BorderFactory.createEmptyBorder(4, 0, 4, 0));
        title.setAlignmentX(Component.LEFT_ALIGNMENT);
        topSection.add(title);

        updatesCard.add(topSection, BorderLayout.NORTH);

        // Center section: scrollable list of items in the selected order
        JPanel itemsListPnl = new JPanel();
        itemsListPnl.setLayout(new BoxLayout(itemsListPnl, BoxLayout.Y_AXIS));
        itemsListPnl.setOpaque(false);

        for (int i = 0; i < currentOrder.size(); i++) {
            String[] row = currentOrder.get(i);
            JLabel itemLbl = new JLabel("• " + row[4].trim() + " (x" + row[7].trim()
                    + ") - Seller: " + row[3].trim() + " [" + row[8].trim() + "]");
            itemLbl.setFont(new Font("SansSerif", Font.PLAIN, 12));
            itemLbl.setForeground(gold);
            itemLbl.setBorder(BorderFactory.createEmptyBorder(4, 0, 2, 0));
            itemsListPnl.add(itemLbl);
        }

        JScrollPane updatesScroll = new JScrollPane(itemsListPnl);
        updatesScroll.setBorder(null);
        updatesScroll.setOpaque(false);
        updatesScroll.getViewport().setOpaque(false);
        updatesScroll.getVerticalScrollBar().setUnitIncrement(12);
        updatesScroll.setPreferredSize(new Dimension(0, 180));
        updatesCard.add(updatesScroll, BorderLayout.CENTER);

        JLabel lblTracking = (JLabel) shipmentCard.getComponent(3);
        lblTracking.setText("ParcelPost · " + selectedOrderId);

        JLabel lblCustName = (JLabel) shipmentCard.getComponent(6);
        JLabel lblCustAddr = (JLabel) shipmentCard.getComponent(7);
        lblCustName.setText(customer.getName());
        lblCustAddr.setText("<html>" + customer.getAddress() + "</html>");

        double totalPaid = subtotal + 5.00;
        JLabel lblPaid = (JLabel) shipmentCard.getComponent(11);
        lblPaid.setText(String.format("$%.2f", totalPaid));

        TrackOrderPnl.revalidate();
        TrackOrderPnl.repaint();
    }

    // =========================================================================
    // 6. PER-CUSTOMER CART SAVE / LOAD / CLEAR (Items/CustomerCart.txt)
    // Format: customerName|imagePath|itemName|seller|price|quantity
    // =========================================================================
    private void loadCartFromFile(CustomerClass customer) {
        File file = new File("Items/CustomerCart.txt");
        if (!file.exists()) {
            return;
        }

        customer.cart.clear();
        try {
            BufferedReader br = new BufferedReader(new FileReader(file));
            String line;
            while ((line = br.readLine()) != null) {
                if (line.trim().isEmpty()) {
                    continue;
                }
                String[] parts = line.split("\\|");
                if (parts.length >= 5 && parts[0].trim().equalsIgnoreCase(customer.getName().trim())) {
                    try {
                        String imagePath = parts[1].trim();
                        String itemName = parts[2].trim();
                        String seller = parts[3].trim();
                        double price = Double.parseDouble(parts[4].trim());

                        // Support both new 6-column format (with quantity) and old 5-column lines
                        int qty = 1;
                        if (parts.length >= 6) {
                            qty = Integer.parseInt(parts[5].trim());
                            if (qty < 1) {
                                qty = 1;
                            }
                        }

                        // If an older file has duplicate lines for the same item, merge their quantities
                        Item existing = customer.findCartItem(itemName, seller);
                        if (existing != null) {
                            existing.setQuantity(existing.getQuantity() + qty);
                        } else {
                            customer.cart.add(new Item(imagePath, itemName, seller, price, qty));
                        }
                    } catch (NumberFormatException ex) {
                        JOptionPane.showMessageDialog(this, "Skipping invalid cart entry in CustomerCart.txt: " + line);
                    }
                }
            }
            br.close();
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "Error loading cart from Items/CustomerCart.txt: " + e.getMessage());
        }
    }

    // Convenience overload when the customer's name did not change
    private void saveCartToFile(CustomerClass customer) {
        saveCartToFile(customer, customer.getName());
    }

    // Rewrites Items/CustomerCart.txt so each item has 1 updated line with its current quantity
    private void saveCartToFile(CustomerClass customer, String oldCustomerName) {
        File file = new File("Items/CustomerCart.txt");
        ArrayList<String> otherCustomerLines = new ArrayList<>();

        try {
            File parent = file.getParentFile();
            if (parent != null && !parent.exists()) {
                parent.mkdirs();
            }

            // Keep all lines that belong to OTHER customers
            if (file.exists()) {
                BufferedReader br = new BufferedReader(new FileReader(file));
                String line;
                while ((line = br.readLine()) != null) {
                    if (line.trim().isEmpty()) {
                        continue;
                    }
                    String[] parts = line.split("\\|");
                    if (parts.length >= 5) {
                        String rowOwner = parts[0].trim();
                        boolean isCurrentCustomer = rowOwner.equalsIgnoreCase(customer.getName().trim())
                                || (oldCustomerName != null && rowOwner.equalsIgnoreCase(oldCustomerName.trim()));
                        if (!isCurrentCustomer) {
                            otherCustomerLines.add(line);
                        }
                    }
                }
                br.close();
            }

            // Rewrite the file cleanly: other customers' lines + 1 line per item for this customer
            BufferedWriter bw = new BufferedWriter(new FileWriter(file, false));
            for (int i = 0; i < otherCustomerLines.size(); i++) {
                bw.write(otherCustomerLines.get(i));
                bw.newLine();
            }
            for (int i = 0; i < customer.cart.size(); i++) {
                Item item = customer.cart.get(i);
                bw.write(customer.getName() + "|"
                        + item.getImagePath() + "|"
                        + item.getName() + "|"
                        + item.getSeller() + "|"
                        + item.getPrice() + "|"
                        + item.getQuantity());
                bw.newLine();
            }
            bw.close();
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "Error saving cart to Items/CustomerCart.txt: " + e.getMessage());
        }
    }

    private void clearCartFile(CustomerClass customer) {
        customer.cart.clear();
        saveCartToFile(customer);
    }

    // Reads the current available stock for a product from Items/Items.txt (-1 if not found)
    private int getAvailableStock(String itemName, String seller) {
        File file = new File("Items/Items.txt");
        if (!file.exists()) {
            return -1;
        }
        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = br.readLine()) != null) {
                if (line.trim().isEmpty()) {
                    continue;
                }
                String[] parts = line.split("\\|");
                if (parts.length >= 5
                        && parts[1].trim().equalsIgnoreCase(itemName.trim())
                        && parts[2].trim().equalsIgnoreCase(seller.trim())) {
                    return Integer.parseInt(parts[4].trim());
                }
            }
        } catch (IOException | NumberFormatException e) {
            return -1;
        }
        return -1;
    }

    // =========================================================================
    // 7. SHOP PRODUCTS & SEARCH FILTER
    // =========================================================================
    private void loadProducts(CustomerClass customer, String keyword) {
        InsertItemsPnl.setLayout(new GridLayout(0, 3, 20, 20));
        InsertItemsPnl.removeAll();

        String searchLower = keyword.toLowerCase();
        int matchCount = 0;

        try {
            BufferedReader br = new BufferedReader(new FileReader("Items/Items.txt"));
            String line;
            while ((line = br.readLine()) != null) {
                if (line.trim().isEmpty()) {
                    continue;
                }
                String[] itemArray = line.split("\\|");
                if (itemArray.length < 4) {
                    continue;
                }

                String itemName = itemArray[1].trim();
                String sellerName = itemArray[2].trim();

                if (!searchLower.isEmpty()) {
                    boolean matchesName = itemName.toLowerCase().contains(searchLower);
                    boolean matchesSeller = sellerName.toLowerCase().contains(searchLower);
                    if (!matchesName && !matchesSeller) {
                        continue;
                    }
                }

                try {
                    Item item = new Item(
                            itemArray[0].trim(),
                            itemName,
                            sellerName,
                            Double.parseDouble(itemArray[3].trim())
                    );

                    // Read stock count if column 5 exists in Items.txt
                    int availableStock = -1;
                    if (itemArray.length >= 5) {
                        availableStock = Integer.parseInt(itemArray[4].trim());
                    }

                    InsertItemsPnl.add(createProductCard(item, customer, availableStock));
                    matchCount++;
                } catch (NumberFormatException ex) {
                    JOptionPane.showMessageDialog(this, "Skipping product with invalid number: " + itemName);
                }
            }
            br.close();
        } catch (FileNotFoundException e) {
            JOptionPane.showMessageDialog(this, "Items/Items.txt was not found.");
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "Error reading Items/Items.txt: " + e.getMessage());
        }

        if (matchCount == 0) {
            InsertItemsPnl.setLayout(new FlowLayout(FlowLayout.LEFT));
            JLabel noMatch = new JLabel("No products or sellers found matching \"" + keyword + "\".");
            noMatch.setForeground(Color.WHITE);
            noMatch.setFont(new Font("SansSerif", Font.PLAIN, 14));
            InsertItemsPnl.add(noMatch);
        }

        InsertItemsPnl.revalidate();
        InsertItemsPnl.repaint();
    }

    // Safely loads and scales a product image; shows "No Image" if the file is missing
    private JLabel createImageLabel(String imagePath, int width, int height) {
        JLabel lblImage = new JLabel();
        lblImage.setHorizontalAlignment(SwingConstants.CENTER);
        lblImage.setVerticalAlignment(SwingConstants.CENTER);
        lblImage.setPreferredSize(new Dimension(width, height));
        lblImage.setOpaque(true);
        lblImage.setBackground(new Color(0xE8E5DF));

        File imgFile = new File(imagePath);
        if (imgFile.exists()) {
            ImageIcon raw = new ImageIcon(imagePath);
            if (raw.getIconWidth() > 0 && raw.getIconHeight() > 0) {
                Image scaled = raw.getImage().getScaledInstance(width, height, Image.SCALE_SMOOTH);
                lblImage.setIcon(new ImageIcon(scaled));
                return lblImage;
            }
        }

        // Fallback text when image file is missing or unreadable
        lblImage.setText("No Image");
        lblImage.setFont(new Font("SansSerif", Font.BOLD, 12));
        lblImage.setForeground(new Color(0x475569));
        return lblImage;
    }

    private JPanel createProductCard(Item item, CustomerClass customer, int availableStock) {
        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(new Color(0x1E2942));
        card.setBorder(BorderFactory.createLineBorder(new Color(0x33415C), 1));

        JLabel lblImage = createImageLabel(item.getImagePath(), 360, 175);
        card.add(lblImage, BorderLayout.NORTH);

        JPanel body = new JPanel(new GridLayout(4, 1, 0, 6));
        body.setBackground(new Color(0x1E2942));
        body.setBorder(BorderFactory.createEmptyBorder(12, 16, 16, 16));

        JLabel lblName = new JLabel(item.getName());
        lblName.setFont(new Font("SansSerif", Font.BOLD, 16));
        lblName.setForeground(Color.WHITE);

        JLabel lblSeller = new JLabel("Sold by " + item.getSeller());
        lblSeller.setFont(new Font("SansSerif", Font.PLAIN, 12));
        lblSeller.setForeground(new Color(0x94A3B8));

        JPanel priceRow = new JPanel(new BorderLayout());
        priceRow.setOpaque(false);

        JLabel lblPrice = new JLabel(String.format("$%.2f", item.getPrice()));
        lblPrice.setFont(new Font("SansSerif", Font.BOLD, 17));
        lblPrice.setForeground(Color.WHITE);

        // Show real stock status from Items.txt
        String stockText;
        Color stockColor = new Color(0x94A3B8);
        if (availableStock == 0) {
            stockText = "Out of stock";
            stockColor = new Color(0xF87171);
        } else if (availableStock > 0) {
            stockText = "In stock (" + availableStock + ")";
        } else {
            stockText = "In stock";
        }
        JLabel lblStock = new JLabel(stockText);
        lblStock.setFont(new Font("SansSerif", Font.PLAIN, 11));
        lblStock.setForeground(stockColor);

        priceRow.add(lblPrice, BorderLayout.WEST);
        priceRow.add(lblStock, BorderLayout.EAST);

        JButton btnAdd = new JButton(availableStock == 0 ? "Out of stock" : "Add to cart");
        btnAdd.setUI(new javax.swing.plaf.basic.BasicButtonUI());
        btnAdd.setBackground(availableStock == 0 ? new Color(0x475569) : new Color(0xF5A623));
        btnAdd.setForeground(availableStock == 0 ? new Color(0xCBD5E1) : new Color(0x1A202C));
        btnAdd.setFont(new Font("SansSerif", Font.BOLD, 13));
        btnAdd.setFocusPainted(false);
        btnAdd.setOpaque(true);
        btnAdd.setContentAreaFilled(true);
        btnAdd.setBorderPainted(true);
        btnAdd.setEnabled(availableStock != 0);
        btnAdd.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnAdd.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(0xFFF4D6), 2),
                BorderFactory.createEmptyBorder(8, 14, 8, 14)
        ));

        Timer resetTimer = new Timer(2000, evt -> {
            btnAdd.setBackground(new Color(0xF5A623));
            btnAdd.setForeground(new Color(0x1A202C));
            btnAdd.setText("Add to cart");
        });
        resetTimer.setRepeats(false);

        btnAdd.addActionListener(e -> {
            // Check available stock before increasing quantity in cart
            int stock = getAvailableStock(item.getName(), item.getSeller());
            Item existing = customer.findCartItem(item.getName(), item.getSeller());
            int currentQty = existing != null ? existing.getQuantity() : 0;

            if (stock >= 0 && currentQty >= stock) {
                JOptionPane.showMessageDialog(this, "Cannot add more. Only " + stock + " in stock.");
                return;
            }

            // Adds item or increments quantity if already in cart, then rewrites CustomerCart.txt
            customer.addToCart(item);
            saveCartToFile(customer);
            updateCartBadges(customer);

            btnAdd.setBackground(new Color(0x2B3559));
            btnAdd.setForeground(new Color(0xE8E4DC));
            btnAdd.setText("Added to Cart!");

            resetTimer.restart();
        });

        body.add(lblName);
        body.add(lblSeller);
        body.add(priceRow);
        body.add(btnAdd);

        card.add(body, BorderLayout.CENTER);
        return card;
    }

    // Shows total item quantity (sum of quantities) on the My cart button
    private void updateCartBadges(CustomerClass customer) {
        btnMyCart.setText("My cart (" + customer.getTotalCartItems() + ")");
    }

    // =========================================================================
    // 8. CART ITEMS & ORDER SUMMARY
    // =========================================================================
    private void loadCartItems(CustomerClass customer) {
        if (!(OrderedItems.getLayout() instanceof BoxLayout)) {
            JPanel headerBar = new JPanel(new BorderLayout());
            headerBar.setOpaque(false);
            headerBar.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
            headerBar.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(0x64748B)),
                    BorderFactory.createEmptyBorder(0, 0, 8, 0)
            ));

            JLabel lblProd = (JLabel) OrderedItems.getComponent(0);
            JLabel lblPrc = (JLabel) OrderedItems.getComponent(1);
            JLabel lblQtyHdr = (JLabel) OrderedItems.getComponent(2);
            JLabel lblTotHdr = (JLabel) OrderedItems.getComponent(3);

            JPanel rightHdr = new JPanel(new FlowLayout(FlowLayout.RIGHT, 42, 0));
            rightHdr.setOpaque(false);
            rightHdr.add(lblPrc);
            rightHdr.add(lblQtyHdr);
            rightHdr.add(lblTotHdr);

            headerBar.add(lblProd, BorderLayout.WEST);
            headerBar.add(rightHdr, BorderLayout.EAST);

            OrderedItems.removeAll();
            OrderedItems.setLayout(new BoxLayout(OrderedItems, BoxLayout.Y_AXIS));
            OrderedItems.add(headerBar);
        } else {
            while (OrderedItems.getComponentCount() > 1) {
                OrderedItems.remove(1);
            }
        }

        // Track unique sellers for the subtitle text
        ArrayList<String> uniqueSellers = new ArrayList<>();

        // Put all cart rows inside a scrollable panel so long carts never clip off-screen
        JPanel cartRowsPanel = new JPanel();
        cartRowsPanel.setLayout(new BoxLayout(cartRowsPanel, BoxLayout.Y_AXIS));
        cartRowsPanel.setOpaque(false);

        // Loop directly through customer.cart (each Item already holds its own quantity)
        for (int i = 0; i < customer.cart.size(); i++) {
            Item item = customer.cart.get(i);
            int qty = item.getQuantity();

            if (!uniqueSellers.contains(item.getSeller())) {
                uniqueSellers.add(item.getSeller());
            }

            JPanel row = new JPanel(new BorderLayout(15, 0));
            row.setOpaque(false);
            row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 105));
            row.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(0x64748B)),
                    BorderFactory.createEmptyBorder(12, 0, 12, 0)
            ));

            JPanel left = new JPanel(new BorderLayout(15, 0));
            left.setOpaque(false);

            JLabel lblImg = createImageLabel(item.getImagePath(), 80, 70);

            JPanel info = new JPanel(new GridLayout(4, 1, 0, 2));
            info.setOpaque(false);

            JLabel lblName = new JLabel(item.getName());
            lblName.setFont(new Font("SansSerif", Font.BOLD, 14));
            lblName.setForeground(Color.WHITE);

            JLabel lblSeller = new JLabel("Sold by " + item.getSeller());
            lblSeller.setFont(new Font("SansSerif", Font.PLAIN, 11));
            lblSeller.setForeground(new Color(0xB8C0D6));

            // Show live stock status for this item in the cart
            int availableStock = getAvailableStock(item.getName(), item.getSeller());
            String stockLabelText;
            Color stockLabelColor = new Color(0xB8C0D6);
            if (availableStock == -1) {
                stockLabelText = "Unavailable (please remove)";
                stockLabelColor = new Color(0xF87171);
            } else if (availableStock == 0) {
                stockLabelText = "Out of stock";
                stockLabelColor = new Color(0xF87171);
            } else {
                stockLabelText = "In stock (" + availableStock + ")";
            }
            JLabel lblStock = new JLabel(stockLabelText);
            lblStock.setFont(new Font("SansSerif", Font.PLAIN, 10));
            lblStock.setForeground(stockLabelColor);

            JButton btnRemove = new JButton("Remove");
            btnRemove.setFont(new Font("SansSerif", Font.PLAIN, 10));
            btnRemove.setForeground(new Color(0xF5A624));
            btnRemove.setContentAreaFilled(false);
            btnRemove.setBorderPainted(false);
            btnRemove.setHorizontalAlignment(SwingConstants.LEFT);
            btnRemove.setBorder(null);
            btnRemove.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            btnRemove.addActionListener(e -> {
                // Remove this item completely and rewrite CustomerCart.txt
                customer.removeFromCart(item.getName(), item.getSeller());
                saveCartToFile(customer);
                loadCartItems(customer);
            });

            info.add(lblName);
            info.add(lblSeller);
            info.add(lblStock);
            info.add(btnRemove);

            left.add(lblImg, BorderLayout.WEST);
            left.add(info, BorderLayout.CENTER);

            JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 20, 22));
            right.setOpaque(false);

            JLabel lblPrice = new JLabel(String.format("$%.2f", item.getPrice()));
            lblPrice.setForeground(Color.WHITE);

            JButton btnMinus = new JButton("-");
            btnMinus.setPreferredSize(new Dimension(42, 26));
            btnMinus.setFocusPainted(false);
            btnMinus.addActionListener(e -> {
                // Decrease quantity by 1 (or remove if 1) and rewrite CustomerCart.txt
                customer.decreaseItemQuantity(item.getName(), item.getSeller());
                saveCartToFile(customer);
                loadCartItems(customer);
            });

            JLabel lblQty = new JLabel(String.valueOf(qty), SwingConstants.CENTER);
            lblQty.setFont(new Font("SansSerif", Font.BOLD, 12));
            lblQty.setForeground(Color.WHITE);

            JButton btnPlus = new JButton("+");
            btnPlus.setPreferredSize(new Dimension(42, 26));
            btnPlus.setFocusPainted(false);
            btnPlus.addActionListener(e -> {
                // Check available stock before increasing quantity
                int stock = getAvailableStock(item.getName(), item.getSeller());
                if (stock == -1) {
                    JOptionPane.showMessageDialog(this, "This product is no longer available.");
                    return;
                }
                if (item.getQuantity() >= stock) {
                    JOptionPane.showMessageDialog(this, "Cannot add more. Only " + stock + " in stock.");
                    return;
                }
                // Increase quantity by 1 and rewrite CustomerCart.txt (no duplicate line!)
                customer.increaseItemQuantity(item.getName(), item.getSeller());
                saveCartToFile(customer);
                loadCartItems(customer);
            });

            JLabel lblRowTotal = new JLabel(String.format("$%.2f", item.getTotalPrice()));
            lblRowTotal.setFont(new Font("SansSerif", Font.BOLD, 12));
            lblRowTotal.setForeground(Color.WHITE);

            right.add(lblPrice);
            right.add(btnMinus);
            right.add(lblQty);
            right.add(btnPlus);
            right.add(lblRowTotal);

            row.add(left, BorderLayout.WEST);
            row.add(right, BorderLayout.EAST);
            cartRowsPanel.add(row);
        }

        JScrollPane cartScroll = new JScrollPane(cartRowsPanel);
        cartScroll.setBorder(null);
        cartScroll.setOpaque(false);
        cartScroll.getViewport().setOpaque(false);
        cartScroll.getVerticalScrollBar().setUnitIncrement(16);
        cartScroll.setPreferredSize(new Dimension(0, 420));
        OrderedItems.add(cartScroll);

        int totalItems = customer.getTotalCartItems();
        double subtotal = customer.getCartSubtotal();
        double shipping = totalItems > 0 ? 5.00 : 0.00;
        double grandTotal = subtotal + shipping;

        JLabel lblSubtitle = (JLabel) MyCartPnl.getComponent(1);
        lblSubtitle.setText(totalItems + " items from " + uniqueSellers.size() + " sellers. Review your items before checkout.");

        JPanel orderSummaryPnl = (JPanel) MyCartPnl.getComponent(4);
        JLabel lblSubtotalText = (JLabel) orderSummaryPnl.getComponent(2);
        JLabel lblSubtotalVal  = (JLabel) orderSummaryPnl.getComponent(3);
        JLabel lblShippingVal  = (JLabel) orderSummaryPnl.getComponent(5);
        JLabel lblTotalVal     = (JLabel) orderSummaryPnl.getComponent(8);

        lblSubtotalText.setText("Subtotal (" + totalItems + " items)");
        lblSubtotalVal.setText(String.format("$%.2f", subtotal));
        lblShippingVal.setText(String.format("$%.2f", shipping));
        lblTotalVal.setText(String.format("$%.2f", grandTotal));
        new javax.swing.JTextField();
        updateCartBadges(customer);

        OrderedItems.revalidate();
        OrderedItems.repaint();
    }
}