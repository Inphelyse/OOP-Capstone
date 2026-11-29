import javax.swing.*;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.awt.*;
import java.io.*;
import javax.swing.table.DefaultTableModel;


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
    private JTable table1;
    private JButton myProductButton;
    private JPanel FeedbackPnl;
    private JLabel date;
    private JPanel FeedBacks_and_Report;
    private JTable SubmissionsTbl;
    private JPanel Info_Details;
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
    private JButton addStock;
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
    private JButton btnProceedCheckout;

    public SellerForm(String username, String _accountType){

        accountType.setText(username + " (" + _accountType + ")");
        greetUsername.setText("Hello, " + username);

        uploadProductImageButton.addActionListener(e -> {

            JFileChooser chooser = new JFileChooser();

            // Only allow image files
            chooser.setFileFilter(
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

                // Display selected image
                displayImage(selectedFile);
            }

        });

        totalEarnings=0.00;
        totalOrders= 0;
        totalPending=0;
        totalCompleted=0;
        totalProduct=0;

        generatetable(username);

        LogOutSeller.addActionListener(e->{
            BossStore.showLogInPanel();
            this.dispose();
        });
        showPage("dashboard");

        dashboardButton.addActionListener(e->showPage("dashboard"));
        myProductButton.addActionListener(e->showPage("Myproducts"));
        addProductsButton.addActionListener(e->showPage("addproducts"));
        FeedbackBtn.addActionListener(e->showPage("feedback"));
        OrderHistoryBtn.addActionListener(e->showPage("OrderHistory"));

        totalEarninglbl.setText(String.valueOf(String.format("%.2f", totalEarnings)));
        totalProductlbl.setText(String.valueOf(totalProduct));
        pendinglbl.setText(String.valueOf(totalPending));
        completedlbl.setText(String.valueOf(totalCompleted));


        setContentPane(PnlMain);
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("MMMM dd, yyyy");
        date.setText(LocalDate.now().format(formatter));


    }





    private void generatetable(String username){
            totalPending = 0;

            try (BufferedReader br = new BufferedReader(new FileReader("Items/orderedItems.txt"))) {
                String[] columns = {
                        "Order ID", "Customer Name", "Location", "Product", "Price", "Quantity", "Status"
                };

                DefaultTableModel model = new DefaultTableModel(columns, 0);
                orderTable.setModel(model);
                String line = null;

                while ((line = br.readLine()) != null) {
                    String[] orderInfo = line.split("\\|", -1);

                    if (orderInfo.length < 9) {
                        continue;
                    }

                    String sellerName = getSellerForProduct(orderInfo[5]);

                    if (sellerName != null && sellerName.equalsIgnoreCase(orderInfo[3].trim())) {
                        if (orderInfo[8].equalsIgnoreCase("Pending")) {
                            totalPending++;
                        }
                        model.addRow(new Object[]{orderInfo[0], orderInfo[1], orderInfo[2], orderInfo[4], orderInfo[6], orderInfo[7], orderInfo[8]});
                    }
                }
            } catch (IOException e) {
                System.out.println("No customers Info!");
            }


    }



    private String getSellerForProduct(String productName) {

        try (BufferedReader itemBr = new BufferedReader(
                new FileReader("Items/Items.txt"))) {

            String itemLine;

            while ((itemLine = itemBr.readLine()) != null) {

                String[] itemInfo = itemLine.split("\\|", -1);

                if (itemInfo.length >= 3 &&
                        itemInfo[0].trim().equalsIgnoreCase(productName.trim())) {

                    return itemInfo[2].trim();
                }
            }

        } catch (IOException e) {
            e.printStackTrace();
        }

        return null;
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

    private void showPage(String page) {
        // Home part

        boolean home = page.equals("dashboard");
        DashboardPnl.setVisible(home);
        MyProductsPnl.setVisible(page.equals("Myproducts"));
        AddProductPnl.setVisible(page.equals("addproducts"));
        FeedbackPnl.setVisible(page.equals("feedback"));
        OrderHistory.setVisible(page.equals("OrderHistory"));

        //update navigation Button
        switch (page){
            case "dashboard":
                setActiveNavigation(dashboardButton);
                break;
            case "Myproducts":
                setActiveNavigation(myProductButton);
                break;
            case "addproducts":
                setActiveNavigation(addProductsButton);
                break;
            case "feedback":
                setActiveNavigation(FeedbackBtn);
                break;
            case "OrderHistory":
                setActiveNavigation(OrderHistoryBtn);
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
                FeedbackBtn,
                OrderHistoryBtn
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




}




