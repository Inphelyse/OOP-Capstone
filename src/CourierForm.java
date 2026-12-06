import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.io.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class CourierForm extends JFrame {
    private JPanel pnlMain;
    private JPanel CourierPnl;
    private JPanel HeaderPnl;
    private JPanel BodyPnl;
    private JPanel NavigationPnl;
    private JButton DeliveriesBtn;
    private JButton HistoryBtn;
    private JButton logOutCourier;
    private JPanel DataPnl;
    private JPanel DeliveriesPnl;
    private JPanel HistoryPnl;
    private JTable DeliveriesTbl;
    private JTable HistoryTbl;
    private JLabel ProductNameLbl;
    private JLabel ProductPriceLbl;
    private JLabel ProductQuantityLbl;
    private JComboBox<String> DeliveryStatusCmb;
    private JLabel accountType;
    private JLabel greetUsername;
    private JLabel date;

    private final List<Delivery> active = new ArrayList<>();
    private final List<Delivery> history = new ArrayList<>();
    private boolean syncingStatus;

    public CourierForm(String username, String _accountType) {
        accountType.setText(username + " (" + _accountType + ")");
        greetUsername.setText("Hello, " + username);
        date.setText(LocalDate.now().format(DateTimeFormatter.ofPattern("MMMM dd, yyyy")));

        DeliveriesBtn.addActionListener(e -> showPage("deliveries"));
        HistoryBtn.addActionListener(e -> showPage("history"));
        logOutCourier.addActionListener(e -> {
            BossStore.showLogInPanel();
            this.dispose();
        });

        DeliveryStatusCmb.addActionListener(e -> applySelectedStatus());
        DeliveriesTbl.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                showSelectedDelivery();
            }
        });

        loadDeliveries();
        showPage("deliveries");

        setContentPane(pnlMain);
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
    }

    private void showPage(String page) {
        DeliveriesPnl.setVisible(page.equals("deliveries"));
        HistoryPnl.setVisible(page.equals("history"));
    }

    private File ordersFile() {
        File ordered = new File("Items/OrderedItems.txt");
        if (ordered.exists()) {
            return ordered;
        }
        return new File("Items/orderedItems.txt");
    }

    private void loadDeliveries() {
        active.clear();
        history.clear();

        File file = ordersFile();
        if (file.exists()) {
            try (BufferedReader br = new BufferedReader(new FileReader(file))) {
                String line;
                while ((line = br.readLine()) != null) {
                    if (line.trim().isEmpty()) {
                        continue;
                    }
                    String[] row = line.split("\\|", -1);
                    if (row.length < 9) {
                        continue;
                    }
                    try {
                        Delivery delivery = new Delivery(
                                row[0].trim(),
                                row[2].trim(),
                                row[8].trim(),
                                row[4].trim(),
                                Double.parseDouble(row[6].trim()),
                                Integer.parseInt(row[7].trim()),
                                line
                        );
                        if (delivery.status.equalsIgnoreCase("Delivered")) {
                            history.add(delivery);
                        } else {
                            active.add(delivery);
                        }
                    } catch (NumberFormatException ex) {
                        continue;
                    }
                }
            } catch (IOException e) {
                JOptionPane.showMessageDialog(this, "Could not read " + file.getPath());
            }
        }

        refreshDeliveriesTable(active.isEmpty() ? -1 : 0);
        refreshHistoryTable();
    }

    private void refreshDeliveriesTable(int selectRow) {
        DefaultTableModel model = new DefaultTableModel(new String[]{"Order", "Drop-off", "Status"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        for (Delivery delivery : active) {
            model.addRow(new Object[]{delivery.order, delivery.dropOff, delivery.status});
        }
        DeliveriesTbl.setModel(model);
        DeliveriesTbl.setRowHeight(44);
        DeliveriesTbl.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        if (selectRow >= 0 && selectRow < active.size()) {
            DeliveriesTbl.setRowSelectionInterval(selectRow, selectRow);
        } else {
            clearProductDetails();
        }
    }

    private void refreshHistoryTable() {
        DefaultTableModel model = new DefaultTableModel(new String[]{"Order", "Drop-off", "Status"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        for (Delivery delivery : history) {
            model.addRow(new Object[]{delivery.order, delivery.dropOff, delivery.status});
        }
        HistoryTbl.setModel(model);
        HistoryTbl.setRowHeight(44);
        HistoryTbl.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
    }

    private void showSelectedDelivery() {
        int row = DeliveriesTbl.getSelectedRow();
        if (row < 0 || row >= active.size()) {
            clearProductDetails();
            return;
        }
        Delivery delivery = active.get(row);
        ProductNameLbl.setText(delivery.name);
        ProductPriceLbl.setText(String.format("$%.2f", delivery.price));
        ProductQuantityLbl.setText(String.valueOf(delivery.quantity));
        DeliveryStatusCmb.setEnabled(true);
        syncingStatus = true;
        DeliveryStatusCmb.setSelectedItem(delivery.status);
        syncingStatus = false;
    }

    private void clearProductDetails() {
        ProductNameLbl.setText("Select a delivery");
        ProductPriceLbl.setText("—");
        ProductQuantityLbl.setText("—");
        syncingStatus = true;
        DeliveryStatusCmb.setSelectedIndex(-1);
        DeliveryStatusCmb.setEnabled(false);
        syncingStatus = false;
    }

    private void applySelectedStatus() {
        if (syncingStatus) {
            return;
        }
        int row = DeliveriesTbl.getSelectedRow();
        if (row < 0 || row >= active.size() || DeliveryStatusCmb.getSelectedItem() == null) {
            return;
        }
        String status = DeliveryStatusCmb.getSelectedItem().toString();
        Delivery delivery = active.get(row);
        if (!saveStatus(delivery, status)) {
            return;
        }
        delivery.status = status;
        if ("Delivered".equals(status)) {
            active.remove(row);
            history.add(0, delivery);
            refreshHistoryTable();
            int next = active.isEmpty() ? -1 : Math.min(row, active.size() - 1);
            refreshDeliveriesTable(next);
            return;
        }
        DeliveriesTbl.setValueAt(status, row, 2);
    }

    private boolean saveStatus(Delivery delivery, String newStatus) {
        File file = ordersFile();
        ArrayList<String> lines = new ArrayList<>();
        boolean replaced = false;

        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = br.readLine()) != null) {
                if (!replaced && line.equals(delivery.sourceLine)) {
                    String[] row = line.split("\\|", -1);
                    row[8] = newStatus;
                    String updated = String.join("|", row);
                    lines.add(updated);
                    delivery.sourceLine = updated;
                    replaced = true;
                } else {
                    lines.add(line);
                }
            }
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "Could not update the selected order.");
            return false;
        }

        if (!replaced) {
            JOptionPane.showMessageDialog(this, "Selected order was not found in the order file.");
            return false;
        }

        try (BufferedWriter bw = new BufferedWriter(new FileWriter(file, false))) {
            for (int i = 0; i < lines.size(); i++) {
                bw.write(lines.get(i));
                bw.newLine();
            }
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "Could not update the selected order.");
            return false;
        }
        return true;
    }

    private static class Delivery {
        private final String order;
        private final String dropOff;
        private String status;
        private final String name;
        private final double price;
        private final int quantity;
        private String sourceLine;

        private Delivery(String order, String dropOff, String status, String name, double price, int quantity, String sourceLine) {
            this.order = order;
            this.dropOff = dropOff;
            this.status = status;
            this.name = name;
            this.price = price;
            this.quantity = quantity;
            this.sourceLine = sourceLine;
        }
    }
}
