import javax.swing.*;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.nio.file.Path;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.awt.*;
import java.io.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.JLabel;
import java.util.List;

public class SellerForm extends JFrame {
    private JPanel SellerPnl;
    private JPanel HeaderPnl;
    private JPanel BodyPnl;
    private JPanel NavigationPnl;
    private JButton dashboardButton;
    private JButton addProductsButton;
    private JButton FeedbackBtn;
    private JButton OrderHistoryBtn;
    private JPanel DataPnl;
    private JPanel Summary_Report_Pnl;
    private JPanel PnlMain;
    private JPanel DashboardPnl;
    private JPanel MyProductsPnl;
    private JPanel AddProductPnl;
    private JPanel productInfo;
    private JTextField ProductName;
    private JTextField size;
    private JButton uploadProductImageButton;
    private JButton saveProductButton;
    private JButton clearAllFieldButton;
    private JPanel OrderHistory;
    private JTable OrderHistoryTable;
    private JButton myProductButton;
    private JPanel FeedbackPnl;
    private JLabel date;
    private JButton LogOutSeller;
    private JPanel ProductImagePnl;
    private JLabel ProductImageLbl;
    private JLabel accountType;
    private JLabel greetUsername;
    private JPanel ProductDetails;
    private JTextField quantityfield;
    private JButton showAllProducts;
    private JButton showAvailableProducts;
    private JButton showOutOfStockProducts;
    private JTable productsTable;
    private JLabel totalProducts;
    private JLabel pedingProducts;
    private JLabel completedProducts;
    private JLabel totalEarning;
    private JButton orderHistoryUsernameSearchButton;
    private JButton productNameSearchButton;
    private JTextField reportFeedbackSearch;
    private JLabel usernameAccountType;
    private JLabel reasonForReport;
    private JButton reportFeedbackSearchButton;
    private JButton orderHistorySearchButton;
    private JTextField orderHistorySearch;
    private JTextField stackQuantity;
    private JTextField price;
    private JTextField brandName;
    private JTextField descriptionLabel;
    private JLabel usernameAccountTypeMyProducts;
    private JLabel allProductsMyProducts;
    private JLabel availableProducts;
    private JTextField productNameSearch;
    private JTextField orderHistoryUsernameSearch;
    private JLabel outOfStackProduct;
    private JLabel totalProductlbl;
    private JLabel pendinglbl;
    private JLabel completedlbl;
    private JLabel totalEarninglbl;
    private JTable orderTable;
    private double totalEarnings;
    private int totalOrders;
    private int totalPending;
    private int totalCompleted;
    private int totalProduct;
    private JButton clearButton;
    private JButton approvedButton;
    private JTextField priceText;
    private JTextField stockQuantityText;
    private JTable productTable;
    private JLabel availableCnt;
    private JLabel outOfStockCnt;
    private JLabel allProductCnt;
    private JLabel pdName;
    private JLabel pdPrice;
    private JLabel pdQuantity;
    private JButton addStockButton;
    private JScrollPane scrollorder;
    private JLabel totalOrderLbl;
    private JLabel historyPending;
    private JLabel historyCompleted;
    private JLabel OrderIdlbl;
    private JLabel CustomerNameLbl;
    private JLabel ProductLbl;
    private JLabel PriceLbl;
    private JLabel orderQuantityLbl;
    private JPanel OrderSummaryPnl;
    private JLabel totalLbl;
    private JButton btnReportSeller;
    private JPanel ReportFeedbackPnlSeller;
    private JRadioButton rbReportIssue;
    private JRadioButton rbShareFeedback;
    private JComboBox cmbCategory;
    private JTextField txtRelatedOrder;
    private JTextField txtSubject;
    private JTextArea txtDetails;
    private JLabel lblCharCount;
    private JButton btnSubmitReport;
    private JButton btnCancelReport;
    private String newImagepath = "";
    private File selectedImageFile = null;

    private String attachedFileName = "None";


    public SellerForm(String username, String _accountType) {

        accountType.setText(username + " (" + _accountType + ")");
        greetUsername.setText("Hello, " + username);



        //--- Upload Image Button---
        uploadProductImageButton.addActionListener(e -> {

            JFileChooser chooser = new JFileChooser();

            chooser.setFileFilter(                // Only allow image files
                    new javax.swing.filechooser.FileNameExtensionFilter(
                            "Image Files (JPG, PNG)",
                            "jpg", "jpeg", "png"
                    )
            );

            // Open file selection window
            int result = chooser.showOpenDialog(this);

            // Check if seller selected an image
            if (result == JFileChooser.APPROVE_OPTION) {
                java.io.File selectedFile = chooser.getSelectedFile();
                selectedImageFile = chooser.getSelectedFile();
                displayImage(selectedFile);
            }


        });

        // --table Creation and Initialization--

        totalOrders = 0;
        totalCompleted = 0;
        updateTotalProducts(username);
        generateDashboardtable(username);
        generateProductTable(username);
        generateOrderHistorytable(username);


        OrderHistoryTable.getSelectionModel().addListSelectionListener(e -> {

            if (!e.getValueIsAdjusting()) {

                int selectedRow = OrderHistoryTable.getSelectedRow();

                if (selectedRow != -1) {

                    // Get the information from the selected row
                    String orderId = OrderHistoryTable.getValueAt(selectedRow, 0).toString();
                    String customerName = OrderHistoryTable.getValueAt(selectedRow, 1).toString();
                    String productName = OrderHistoryTable.getValueAt(selectedRow, 3).toString();
                    double price = Double.parseDouble(
                            OrderHistoryTable.getValueAt(selectedRow, 4).toString()
                    );
                    int quantity = Integer.parseInt(
                            OrderHistoryTable.getValueAt(selectedRow, 5).toString()
                    );

                    // Calculate total price
                    double total = price * quantity;

                    // Display order information
                    OrderIdlbl.setText(orderId);
                    CustomerNameLbl.setText(customerName);
                    ProductLbl.setText(productName);
                    PriceLbl.setText(String.format("$%.2f", price));
                    orderQuantityLbl.setText(String.valueOf(quantity));
                    totalLbl.setText(String.format("$%.2f", total));

                    // Show Order Summary
                    OrderSummaryPnl.setVisible(true);

                }
            }
        });


        approvedButton.addActionListener(e -> {

            int selectedRow = OrderHistoryTable.getSelectedRow();

            if (selectedRow == -1) {
                JOptionPane.showMessageDialog(this,
                        "Please select an order first!");
                return;
            }

            int modelRow = OrderHistoryTable.convertRowIndexToModel(selectedRow);

            String orderId = OrderHistoryTable.getModel()
                    .getValueAt(modelRow, 0).toString();

            String productName = OrderHistoryTable.getModel()
                    .getValueAt(modelRow, 3).toString();

            approveOrder(username, orderId, productName);

        });




        productTable.getSelectionModel().addListSelectionListener(e -> {

            if (!e.getValueIsAdjusting()) {

                int selectedRow = productTable.getSelectedRow();

                if (selectedRow != -1) {

                    String selectedProduct =
                            productTable.getValueAt(selectedRow, 0).toString();

                    try (BufferedReader br = new BufferedReader(
                            new FileReader("Items/Items.txt"))) {

                        String line;

                        while ((line = br.readLine()) != null) {

                            String[] itemInfo = line.split("\\|", -1);

                            if (itemInfo.length < 5) {
                                continue;
                            }

                            if (itemInfo[1].trim().equals(selectedProduct)
                                    && itemInfo[2].trim().equalsIgnoreCase(username)) {

                                // Display product details
                                pdName.setText(itemInfo[1]);
                                pdPrice.setText(itemInfo[3]);
                                pdQuantity.setText(itemInfo[4]);

                                // Show Product Details
                                ProductDetails.setVisible(true);

                                break;
                            }
                        }

                    } catch (IOException ex) {
                        ex.printStackTrace();
                    }
                }
            }
        });

        addStockButton.addActionListener(e -> {

            int selectedRow = productTable.getSelectedRow();

            if (selectedRow == -1) {
                JOptionPane.showMessageDialog(null, "Please select a product first!");
                return;
            }

            String productName = productTable
                    .getValueAt(selectedRow, 0).toString();

            String input = quantityfield.getText().trim();

            if (input.isEmpty()) {
                JOptionPane.showMessageDialog(null, "Enter quantity!");
                return;
            }

            int additionalStock;

            try {
                additionalStock = Integer.parseInt(input);

                if (additionalStock <= 0) {
                    JOptionPane.showMessageDialog(null,
                            "Quantity must be greater than zero!");
                    return;
                }

            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(null,
                        "Please enter a valid whole number!");
                return;
            }

            addStockToFile(username, productName, additionalStock);
        });

        // -- Log Out Button--

        LogOutSeller.addActionListener(e -> {
            BossStore.showLogInPanel();
            this.dispose();
        });
        showPage("dashboard");

        // -- Save Product Button--

        saveProductButton.addActionListener(e -> {

            //-- check if no missing details --

            if (ProductName.getText().trim().isEmpty()
                    || priceText.getText().trim().isEmpty()
                    || stockQuantityText.getText().trim().isEmpty()) {

                JOptionPane.showMessageDialog(
                        this,
                        "Please complete all product details!"
                );


                return;
            }
// check if the input value is valid and it is greater than 0;
            double price;
            int quantity;

            try {
                price = Double.parseDouble(priceText.getText().trim());
                quantity = Integer.parseInt(stockQuantityText.getText().trim());

                // Check if price is positive
                if (price <= 0) {
                    JOptionPane.showMessageDialog(
                            this,
                            "Price must be greater than 0!"
                    );
                    return;
                }

                // Check if quantity is not negative
                if (quantity < 0) {
                    JOptionPane.showMessageDialog(
                            this,
                            "Stock quantity cannot be negative!"
                    );
                    return;
                }

            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(
                        this,
                        "Price must be a valid number and quantity must be a whole number!"
                );
                return;
            }


            // Check if no image was selected
            if (selectedImageFile == null) {

                JOptionPane.showMessageDialog(
                        this,
                        "Please upload a product image!"
                );

                return;
            }

            try {
                File itemsDir = new File("Items");
                if (!itemsDir.exists()) {
                    itemsDir.mkdirs();
                }
                if (selectedImageFile != null) {

                    // Create Pictures folder
                    Path pictureFolder = Path.of("Pictures");

                    Files.createDirectories(pictureFolder);

                    // Get image filename
                    String extension = selectedImageFile.getName()
                            .substring(selectedImageFile.getName().lastIndexOf("."));

                    // Generate new image filename
                    String imageName = ProductName.getText().replaceAll("[^a-zA-Z0-9]", "_")
                            + extension;

                    // Set destination path
                    Path destination = pictureFolder.resolve(imageName);

                    // Copy image into Pictures folder
                    Files.copy(
                            selectedImageFile.toPath(),
                            destination,
                            StandardCopyOption.REPLACE_EXISTING
                    );

                    // Get copied image path
                    newImagepath = destination.toString();
                }


                BufferedWriter bw = new BufferedWriter(new FileWriter("Items/Items.txt", true));
                String line = newImagepath + "|" + ProductName.getText() + "|" + username + "|" + priceText.getText() + "|" + stockQuantityText.getText();

                bw.write(line);
                bw.newLine();
                bw.close();

            } catch (IOException n) {
                JOptionPane.showMessageDialog(
                        this,
                        "Error saving Item: " + n.getMessage()
                );
                return;
            }

            updateTotalProducts(username);
            generateProductTable(username);
            JOptionPane.showMessageDialog(null, "Product saved!");
            clearButton.doClick();

        });


        dashboardButton.addActionListener(e -> showPage("dashboard"));
        myProductButton.addActionListener(e -> showPage("Myproducts"));
        addProductsButton.addActionListener(e -> showPage("addproducts"));
        OrderHistoryBtn.addActionListener(e -> showPage("OrderHistory"));

        btnReportSeller.addActionListener(e -> showPage("report"));
        setupReportFeedback(username);
        ProductDetails.setVisible(false);
        OrderSummaryPnl.setVisible(false);


        setContentPane(PnlMain);
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("MMMM dd, yyyy");
        date.setText(LocalDate.now().format(formatter));


        clearButton.addActionListener(d -> {
            ProductName.setText("");
            stockQuantityText.setText("");
            priceText.setText("");
            ProductImageLbl.setIcon(null);
            ProductImageLbl.setText("No image to preview");
            selectedImageFile = null;
            newImagepath = "";
        });

    }

    private void addStockToFile(String username, String productName, int additionalStock) {

        File file = new File("Items/Items.txt");

        try {

            List<String> lines = Files.readAllLines(file.toPath());

            boolean productFound = false;
            int updatedQuantity = 0;

            for (int i = 0; i < lines.size(); i++) {

                String[] itemInfo = lines.get(i).split("\\|", -1);

                if (itemInfo.length < 5) {
                    continue;
                }

                if (itemInfo[1].trim().equals(productName)
                        && itemInfo[2].trim().equalsIgnoreCase(username)) {

                    int currentQuantity = Integer.parseInt(itemInfo[4].trim());

                    updatedQuantity = currentQuantity + additionalStock;

                    // Update quantity
                    itemInfo[4] = String.valueOf(updatedQuantity);

                    // Rebuild the product record
                    lines.set(i, String.join("|", itemInfo));

                    productFound = true;
                    break;
                }
            }

            if (productFound) {

                Files.write(file.toPath(), lines);

                // Refresh table and counters
                generateProductTable(username);

                // Update displayed details
                pdQuantity.setText(String.valueOf(updatedQuantity));

                // Clear input
                quantityfield.setText("");

                // Keep Product Details visible
                ProductDetails.setVisible(true);

                JOptionPane.showMessageDialog(null,
                        "Stock successfully added!");

            } else {

                JOptionPane.showMessageDialog(null,
                        "Product not found!");

            }

        } catch (IOException | NumberFormatException ex) {
            ex.printStackTrace();

            JOptionPane.showMessageDialog(null,
                    "Error updating stock!");
        }
    }

    private void generateDashboardtable(String username) {
        totalPending = 0;
        totalCompleted =0;
        totalEarnings = 0.00;
       int totalorders = 0;
        try (BufferedReader br = new BufferedReader(new FileReader("Items/orderedItems.txt"))) {
            String[] columns = {
                    "Order ID", "Customer Name", "Location", "Product", "Price", "Quantity", "Status"
            };

            DefaultTableModel model = new DefaultTableModel(columns, 0) {

                @Override
                public boolean isCellEditable(int row, int column) {
                    return false;
                }
            };

            orderTable.setModel(model);
            DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();

            centerRenderer.setHorizontalAlignment(JLabel.CENTER);

            for (int i = 0; i < orderTable.getColumnCount(); i++) {
                orderTable.getColumnModel()
                        .getColumn(i)
                        .setCellRenderer(centerRenderer);
            }

            String line = null;

            while ((line = br.readLine()) != null) {
                String[] orderInfo = line.split("\\|", -1);

                if (orderInfo.length < 9) {
                    continue;
                }

                if (username.equalsIgnoreCase(orderInfo[3].trim())) {
                    String status = orderInfo[8].trim();
                    if (status.equalsIgnoreCase("Pending")) {
                        totalPending++;
                    }
                    else if (status.equalsIgnoreCase("Delivered")) {
                        totalCompleted++;

                        double price = Double.parseDouble(orderInfo[6].trim());
                        int quantity = Integer.parseInt(orderInfo[7].trim());

                        totalEarnings += price * quantity;

                    }
                    model.addRow(new Object[]{orderInfo[0], orderInfo[1], orderInfo[2], orderInfo[4], orderInfo[6], orderInfo[7], orderInfo[8]});
                    totalorders++;
                }
            }
        } catch (IOException e) {
            System.out.println("No Order Info!");
        }
        pendinglbl.setText(String.valueOf(totalPending));
        completedlbl.setText(String.valueOf(totalCompleted));
        totalEarninglbl.setText(String.valueOf(String.format("%.2f", totalEarnings)));
    }


    private void generateOrderHistorytable(String username) {

        totalOrders = 0;
        totalCompleted = 0;
        totalPending = 0;
        totalEarnings = 0;

        String[] columns = {
                "Order ID", "Customer Name", "Location",
                "Product", "Price", "Quantity", "Status"
        };

        DefaultTableModel model = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        OrderHistoryTable.setModel(model);

        DefaultTableCellRenderer centerRenderer =
                new DefaultTableCellRenderer();

        centerRenderer.setHorizontalAlignment(JLabel.CENTER);

        for (int i = 0; i < OrderHistoryTable.getColumnCount(); i++) {
            OrderHistoryTable.getColumnModel()
                    .getColumn(i)
                    .setCellRenderer(centerRenderer);
        }

        try (BufferedReader br = new BufferedReader(
                new FileReader("Items/orderedItems.txt"))) {

            String line;

            while ((line = br.readLine()) != null) {

                String[] orderInfo = line.split("\\|", -1);

                if (orderInfo.length < 9) {
                    continue;
                }

                if (username.equalsIgnoreCase(orderInfo[3].trim())) {

                    String status = orderInfo[8].trim();

                    if (status.equalsIgnoreCase("Pending")) {
                        totalPending++;
                    }
                    else if (status.equalsIgnoreCase("Delivered")) {
                        totalCompleted++;

                        double price = Double.parseDouble(orderInfo[6].trim());
                        int quantity = Integer.parseInt(orderInfo[7].trim());
                        totalEarnings += price * quantity;
                    }

                    totalOrders++;

                    model.addRow(new Object[]{
                            orderInfo[0],
                            orderInfo[1],
                            orderInfo[2],
                            orderInfo[4],
                            orderInfo[6],
                            orderInfo[7],
                            orderInfo[8]
                    });
                }
            }

        } catch (IOException | NumberFormatException e) {
            e.printStackTrace();
        }

        historyPending.setText(String.valueOf(totalPending));
        historyCompleted.setText(String.valueOf(totalCompleted));
       totalOrderLbl.setText(String.valueOf(totalOrders));
    }


    private void displayImage(java.io.File file) {

        // Load original image
        ImageIcon originalIcon = new ImageIcon(file.getAbsolutePath());

        Image originalImage = originalIcon.getImage();

        // Get original dimensions
        int originalWidth = originalIcon.getIconWidth();
        int originalHeight = originalIcon.getIconHeight();

        // Get JLabel dimensions
        int labelWidth = ProductImageLbl.getWidth();
        int labelHeight = ProductImageLbl.getHeight();

        // Check dimensions
        if (originalWidth <= 0 || originalHeight <= 0 ||
                labelWidth <= 0 || labelHeight <= 0) {
            return;
        }

        // Calculate resizing ratio
        double scale = Math.min(
                (double) labelWidth / originalWidth,
                (double) labelHeight / originalHeight
        );

        // Calculate new dimensions
        int newWidth = (int) (originalWidth * scale);
        int newHeight = (int) (originalHeight * scale);

        // Resize image
        Image resizedImage = originalImage.getScaledInstance(
                newWidth,
                newHeight,
                Image.SCALE_SMOOTH
        );

        // Display image
        ProductImageLbl.setIcon(new ImageIcon(resizedImage));
        ProductImageLbl.setText("");

        // Center image
        ProductImageLbl.setHorizontalAlignment(SwingConstants.CENTER);
        ProductImageLbl.setVerticalAlignment(SwingConstants.CENTER);
    }

    private String findPhone(String username) {
        File file = new File("Persons/seller.txt");
        if (file.exists()) {
            try (BufferedReader br = new BufferedReader(new FileReader(file))) {
                String line;
                while ((line = br.readLine()) != null) {
                    String[] row = line.split("\\|", -1);
                    if (row.length >= 4 && row[1].trim().equals(username)) {
                        return row[3].trim();
                    }
                }
            } catch (IOException ex) {
                // fall through and use N/A
            }
        }
        return "N/A";
    }

    // REPORT & FEEDBACK SAVE TO FeedBack and Feedbacks_Report.txt
    private void setupReportFeedback(String username) {
        // The phone number is read from the saved account since the form only gets the username
        String phone = findPhone(username);

        // Fill in the "Reply details" card (same layout as the customer page)
        JPanel rightCol = (JPanel) ReportFeedbackPnlSeller.getComponent(3);
        JPanel replyCard = (JPanel) rightCol.getComponent(1);
        ((JLabel) replyCard.getComponent(2)).setText("I'm submitting as " + username);
        ((JLabel) replyCard.getComponent(3)).setText(phone);
        ((JLabel) replyCard.getComponent(4)).setText("Updates will be sent to this phone number.");

        cmbCategory.setModel(new DefaultComboBoxModel<>(new String[]{"Orders", "Payment", "Products", "Courier", "Account", "Other"}));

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
        txtSubject.setText(subjectPlaceholder);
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
        txtDetails.setText(detailsPlaceholder);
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
            String category = cmbCategory.getSelectedItem().toString();
            String relatedOrder = txtRelatedOrder.getText().trim();
            if (relatedOrder.isEmpty()) {
                relatedOrder = "N/A";
            }

            // The file uses | to split the fields so it cannot be inside the text
            String cleanDetails = details.replace("\r", " ").replace("\n", " ").replace("|", "/");
            String cleanSubject = subject.replace("|", "/");
            String cleanOrder = relatedOrder.replace("|", "/");

            try {
                File folder = new File("FeedBack and Reports");
                if (!folder.exists()) {
                    folder.mkdirs();
                }

                File reportFile = new File(folder, "Feedbacks_Report.txt");
                try (BufferedWriter bw = new BufferedWriter(new FileWriter(reportFile, true))) {
                    String line = type + "|" + "Seller|"
                            + username + "|"
                            + phone + "|"
                            + category + "|"
                            + cleanOrder + "|"
                            + cleanSubject + "|"
                            + cleanDetails + "|"
                            + attachedFileName;

                    bw.write(line);
                    bw.newLine();
                }

                JOptionPane.showMessageDialog(this, type + " submitted! Saved to FeedBack and Reports/Feedbacks_Report.txt");

                txtSubject.setText(subjectPlaceholder);
                txtDetails.setText(detailsPlaceholder);
                txtRelatedOrder.setText("");
                lblCharCount.setText("0 / 1,000 characters");
                attachedFileName = "None";

            } catch (IOException ex) {
                JOptionPane.showMessageDialog(this, "Error saving report: " + ex.getMessage());
            }
        });

        btnCancelReport.addActionListener(e -> showPage("dashboard"));
    }

    private void showPage(String page) {
        // Home part

        boolean home = page.equals("dashboard");
        DashboardPnl.setVisible(home);
        MyProductsPnl.setVisible(page.equals("Myproducts"));
        AddProductPnl.setVisible(page.equals("addproducts"));
        OrderHistory.setVisible(page.equals("OrderHistory"));

        ReportFeedbackPnlSeller.setVisible(page.equals("report"));

        //update navigation Button
        switch (page) {
            case "dashboard":
                setActiveNavigation(dashboardButton);
                break;
            case "Myproducts":
                setActiveNavigation(myProductButton);
                break;
            case "addproducts":
                setActiveNavigation(addProductsButton);
                break;
            case "OrderHistory":
                setActiveNavigation(OrderHistoryBtn);
                break;
            case "report":
                setActiveNavigation(btnReportSeller);
                break;
        }


    }

    private void setActiveNavigation(JButton activeButton) {

        // Default navigation appearance
        Color defaultBackground = new Color(23, 33, 64);
        Color defaultForeground = Color.WHITE;

        // Active navigation appearance
        Color activeBackground = new Color(242, 165, 65);
        Color activeForeground = new Color(30, 42, 74);

        // All navigation buttons
        JButton[] navButtons = {
                dashboardButton,
                myProductButton,
                addProductsButton,
                OrderHistoryBtn,
                btnReportSeller
        };

        // Reset all buttons
        for (JButton button : navButtons) {

            button.setOpaque(true);
            button.setContentAreaFilled(true);
            button.setBackground(defaultBackground);
            button.setForeground(defaultForeground);
            button.setBorderPainted(false);
            button.setFocusPainted(false);

            button.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        }

        // Highlight selected button
        activeButton.setBackground(activeBackground);
        activeButton.setForeground(activeForeground);

        activeButton.setFont(new Font("Segoe Ui", Font.BOLD, 13));

    }

    private void updateTotalProducts(String username) {

        totalProduct = 0;

        File file = new File("Items/Items.txt");

        if (file.exists()) {

            try (BufferedReader br = new BufferedReader(new FileReader(file))) {

                String line;

                while ((line = br.readLine()) != null) {

                    String[] itemInfo = line.split("\\|");

                    if (itemInfo.length >= 5 &&
                            itemInfo[2].trim().equalsIgnoreCase(username)) {

                        totalProduct++;
                    }
                }

            } catch (IOException e) {
                e.printStackTrace();
            }
        }

        totalProductlbl.setText(String.valueOf(totalProduct));
    }


    private void generateProductTable(String username) {

        int availableCount = 0;
        int outOfStockCount = 0;
        int totalProducts = 0;

        String[] columns = {
                "Product Name",
                "Price",
                "Quantity",
                "Status"
        };

        DefaultTableModel model = new DefaultTableModel(columns, 0) {

            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        productTable.setModel(model);

        // Center table content
        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(JLabel.CENTER);

        for (int i = 0; i < productTable.getColumnCount(); i++) {
            productTable.getColumnModel()
                    .getColumn(i)
                    .setCellRenderer(centerRenderer);
        }

        File file = new File("Items/Items.txt");

        if (!file.exists()) {
            allProductCnt.setText("0");
            availableCnt.setText("0");
            outOfStockCnt.setText("0");
            return;
        }

        try (BufferedReader br = new BufferedReader(new FileReader(file))) {

            String line;

            while ((line = br.readLine()) != null) {

                String[] itemInfo = line.split("\\|", -1);

                if (itemInfo.length < 5) {
                    continue;
                }

                if (itemInfo[2].trim().equalsIgnoreCase(username)) {

                    int quantity = Integer.parseInt(itemInfo[4].trim());

                    String status;

                    if (quantity > 0) {
                        status = "Available";
                        availableCount++;
                    } else {
                        status = "Out of Stock";
                        outOfStockCount++;
                    }

                    model.addRow(new Object[]{
                            itemInfo[1], // Product Name
                            itemInfo[3], // Price
                            quantity,    // Quantity
                            status       // Status
                    });
                }
            }

            availableCnt.setText(String.valueOf(availableCount));
            outOfStockCnt.setText(String.valueOf(outOfStockCount));
            allProductCnt.setText(String.valueOf(totalProduct));

        } catch (IOException | NumberFormatException e) {
            e.printStackTrace();
        }

    }


    private void approveOrder(String username,
                              String orderId,
                              String productName) {

        File orderFile = new File("Items/orderedItems.txt");
        File itemFile = new File("Items/Items.txt");

        try {

            List<String> orderLines = Files.readAllLines(orderFile.toPath());
            List<String> itemLines = Files.readAllLines(itemFile.toPath());

            List<String> originalItemLines =
                    new java.util.ArrayList<>(itemLines);

            int orderIndex = -1;
            int itemIndex = -1;

            int orderedQuantity = 0;
            int currentStock = 0;

            // 1. Find the exact selected order
            for (int i = 0; i < orderLines.size(); i++) {

                String[] orderInfo = orderLines.get(i).split("\\|", -1);

                if (orderInfo.length < 9) {
                    continue;
                }

                if (orderInfo[0].trim().equals(orderId)
                        && orderInfo[3].trim().equalsIgnoreCase(username)
                        && orderInfo[4].trim().equalsIgnoreCase(productName)) {

                    String status = orderInfo[8].trim();

                    if (status.equalsIgnoreCase("Approved")) {
                        JOptionPane.showMessageDialog(this,
                                "This product has already been approved!");
                        return;
                    }

                    if (!status.equalsIgnoreCase("Pending")) {
                        JOptionPane.showMessageDialog(this,
                                "Only Pending orders can be approved!");
                        return;
                    }

                    orderIndex = i;

                    orderedQuantity =
                            Integer.parseInt(orderInfo[7].trim());

                    break;
                }
            }

            if (orderIndex == -1) {
                JOptionPane.showMessageDialog(this,
                        "Order not found!");
                return;
            }

            if (orderedQuantity <= 0) {
                JOptionPane.showMessageDialog(this,
                        "Invalid order quantity!");
                return;
            }

            // 2. Find the seller's product
            for (int i = 0; i < itemLines.size(); i++) {

                String[] itemInfo = itemLines.get(i).split("\\|", -1);

                if (itemInfo.length < 5) {
                    continue;
                }

                if (itemInfo[1].trim().equalsIgnoreCase(productName)
                        && itemInfo[2].trim().equalsIgnoreCase(username)) {

                    itemIndex = i;

                    currentStock =
                            Integer.parseInt(itemInfo[4].trim());

                    break;
                }
            }

            if (itemIndex == -1) {
                JOptionPane.showMessageDialog(this,
                        "Product not found in your inventory!");
                return;
            }

            // 3. Check available stock
            if (currentStock < orderedQuantity) {

                JOptionPane.showMessageDialog(this,
                        "Insufficient stock!\n"
                                + "Available: " + currentStock
                                + "\nOrdered: " + orderedQuantity);

                return;
            }

            // 4. Deduct stock
            String[] itemInfo =
                    itemLines.get(itemIndex).split("\\|", -1);

            int updatedStock = currentStock - orderedQuantity;

            itemInfo[4] = String.valueOf(updatedStock);

            itemLines.set(itemIndex, String.join("|", itemInfo));

            // 5. Update only the selected order
            String[] orderInfo =
                    orderLines.get(orderIndex).split("\\|", -1);

            orderInfo[8] = "Approved";

            orderLines.set(orderIndex, String.join("|", orderInfo));

            // 6. Save files
            Files.write(itemFile.toPath(), itemLines);

            try {

                Files.write(orderFile.toPath(), orderLines);

            } catch (IOException ex) {

                Files.write(itemFile.toPath(), originalItemLines);

                throw ex;
            }

            // 7. Refresh tables
            generateOrderHistorytable(username);
            generateDashboardtable(username);
            generateProductTable(username);

            OrderSummaryPnl.setVisible(false);

            JOptionPane.showMessageDialog(this,
                    "Product successfully approved!\n"
                            + "Product: " + productName
                            + "\nStock deducted: " + orderedQuantity
                            + "\nRemaining stock: " + updatedStock);

        } catch (IOException | NumberFormatException ex) {

            ex.printStackTrace();

            JOptionPane.showMessageDialog(this,
                    "Error processing order: " + ex.getMessage());
        }
    }


    private void createUIComponents() {
        // TODO: place custom component creation code here
    }
}




