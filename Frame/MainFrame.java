package Frame;

import Entity.*;
import java.awt.*;
import java.awt.event.*;
import javax.swing.*;

public class MainFrame extends JFrame implements MouseListener, ActionListener {

    private Font f1, f2, f3, f4;
    private Color c1, c2, c3, c4, c5;

    private JPanel panel1, panel2, panel3, panel4, panel5;
    private JLabel label1, label2, label3, label4, label5, label6;

    private JTextField tf1, tf2;
    private JTextField tfCash;

    private JButton bt1, bt2, bt3, bt4, bt5;

    private JRadioButton rb1, rb2, rb3, rb4;
    private ButtonGroup bg1;

    private JComboBox<Integer> jb1;
    private JTextArea ta1, ta2;
    private ImageIcon img1;

    private Order currentOrder;
    private Customer customer;
    private MenuManager menuManager;
    private OrderService orderService;

    public MainFrame() {

        super("Hameem Dhaba Ordering System");

        setBounds(100, 50, 1400, 800);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        panel1 = new JPanel(new BorderLayout());

        c2 = new Color(212, 175, 55);
        panel1.setBackground(c2);

        f1 = new Font("Copperplate", Font.BOLD, 19);
        f2 = new Font("Segoe UI Semibold", Font.BOLD, 15);
        f3 = new Font("Tahoma", Font.BOLD, 15);
        f4 = new Font("Georgia", Font.PLAIN, 14);

        c1 = new Color(94, 58, 47);
        c3 = new Color(222, 170, 100);
        c4 = new Color(15, 15, 25);
        c5 = new Color(128, 0, 32);

        // Initialize MySQL-backed menu and order service.
        try {

            menuManager = new MenuManager();
            orderService = new OrderServiceImpl(menuManager);

            customer = new Customer();
            currentOrder = orderService.createOrder(customer);

            DataManager.ensureDataDirectory();

        } catch (Exception e) {

            JOptionPane.showMessageDialog(
                this,
                "Could not initialize the application:\n" + e.getMessage()
                + "\n\nCause: " + (e.getCause() != null ? e.getCause() : e),                "Initialization Error",
                JOptionPane.ERROR_MESSAGE
            );

            throw new RuntimeException(
                "Application initialization failed.", e
            );
        }

        // ================= MENU PANEL =================

        panel2 = new JPanel(new GridLayout(5, 6, 2, 2));
        panel2.setBackground(c3);

        panel2.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(c1, 3),
            "Dhaba Menu",
            javax.swing.border.TitledBorder.CENTER,
            javax.swing.border.TitledBorder.TOP,
            f1,
            c1
        ));

        java.util.List<Entity.MenuItem> items =
            menuManager.getAvailableItems();

        for (Entity.MenuItem item : items) {

            String key = item.getName().toLowerCase()
                .replace(" ", "_") + ".jpg";

            ImageIcon itemIcon = loadIcon(key, 50, 50);

            String buttonLabel =
                "<html><div style='text-align:center; font-size:12px; color:#800020;'>" +
                item.getName() + "-" +
                String.format("%.2f", item.getPrice()) +
                "৳</div></html>";

            JButton itemButton = new JButton(buttonLabel, itemIcon);

            itemButton.setFont(new Font("Garamond", Font.BOLD, 10));
            itemButton.setBackground(Color.PINK);
            itemButton.setForeground(new Color(74, 44, 42));

            itemButton.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(c1, 2),
                BorderFactory.createEmptyBorder(1, 0, 0, 0)
            ));

            itemButton.setFocusPainted(false);
            itemButton.setHorizontalTextPosition(SwingConstants.CENTER);
            itemButton.setVerticalTextPosition(SwingConstants.BOTTOM);
            itemButton.setIconTextGap(5);
            itemButton.setPreferredSize(new Dimension(80, 40));

            itemButton.putClientProperty("menuItem", item);
            itemButton.addActionListener(this);

            panel2.add(itemButton);
        }

        // ================= ORDER PANEL =================

        panel3 = new JPanel(new BorderLayout());
        panel3.setBackground(c3);

        panel3.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(c1, 3),
            "Customer Order",
            javax.swing.border.TitledBorder.CENTER,
            javax.swing.border.TitledBorder.TOP,
            f1,
            c1
        ));

        // Discount section.
        panel4 = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 2));
        panel4.setOpaque(false);

        label1 = new JLabel("Discount (%):");
        label1.setFont(f3);

        panel4.add(label1);

        tf2 = new JTextField(5);
        tf2.setForeground(new Color(255, 255, 240));
        tf2.setBackground(new Color(128, 0, 32));

        panel4.add(tf2);

        bt2 = new JButton(" Apply Discount ");

        bt2.setFont(new Font("Garamond", Font.BOLD, 14));
        bt2.setBackground(new Color(34, 139, 34));
        bt2.setForeground(Color.WHITE);

        bt2.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(c1, 3),
            BorderFactory.createEmptyBorder(1, 1, 1, 1)
        ));

        bt2.addActionListener(this);

        panel4.add(bt2);

        panel3.add(panel4, BorderLayout.NORTH);

        // Order summary.
        ta1 = new JTextArea();

        ta1.setEditable(false);
        ta1.setFont(new Font("Segoe UI", Font.BOLD, 16));
        ta1.setBackground(Color.PINK);
        ta1.setForeground(new Color(128, 0, 32));

        ta1.setText(
            "Welcome to Hameem's Dhaba Sir!\nYour order:\n"
        );

        JScrollPane scrollPane1 = new JScrollPane(ta1);
        scrollPane1.setPreferredSize(new Dimension(400, 500));

        panel3.add(scrollPane1, BorderLayout.CENTER);

        // ================= CUSTOMER PANEL =================

        panel5 = new JPanel(new GridBagLayout());
        panel5.setBackground(c3);

        panel5.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(c1, 3),
            "Customer Information",
            javax.swing.border.TitledBorder.TOP,
            javax.swing.border.TitledBorder.TOP,
            f1,
            c1
        ));

        GridBagConstraints gc = new GridBagConstraints();

        gc.insets = new Insets(6, 8, 6, 8);
        gc.fill = GridBagConstraints.HORIZONTAL;
        gc.gridy = 0;

        // Customer name.
        label2 = new JLabel("Customer Name:");
        label2.setFont(f3);
        label2.setForeground(c5);

        gc.gridx = 0;
        gc.weightx = 0;

        panel5.add(label2, gc);

        tf1 = new JTextField();

        tf1.setFont(f4);
        tf1.setPreferredSize(new Dimension(200, 30));
        tf1.setBackground(Color.PINK);
        tf1.setForeground(c5);
        tf1.setBorder(BorderFactory.createLineBorder(c1, 1));

        gc.gridx = 1;
        gc.weightx = 1;

        panel5.add(tf1, gc);

        // Customer gender.
        label3 = new JLabel("Customer Gender:");
        label3.setFont(f3);
        label3.setForeground(c5);

        gc.gridy++;
        gc.gridx = 0;
        gc.weightx = 0;

        panel5.add(label3, gc);

        JPanel genderPanel =
            new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));

        genderPanel.setBackground(c3);

        rb1 = new JRadioButton("Male");
        rb2 = new JRadioButton("Female");
        rb3 = new JRadioButton("Other");
        rb4 = new JRadioButton("Monkey");

        Font radioFont = new Font("Fraktur", Font.BOLD, 15);

        JRadioButton[] radios = {rb1, rb2, rb3, rb4};

        for (JRadioButton radio : radios) {

            radio.setFont(radioFont);
            radio.setForeground(c5);
            radio.setBackground(c3);
        }

        bg1 = new ButtonGroup();

        for (JRadioButton radio : radios) {

            bg1.add(radio);
            genderPanel.add(radio);
        }

        rb1.setSelected(true);

        gc.gridx = 1;
        gc.weightx = 1;

        panel5.add(genderPanel, gc);

        // Customer age.
        label4 = new JLabel("Customer Age:");
        label4.setFont(f3);
        label4.setForeground(c5);

        gc.gridy++;
        gc.gridx = 0;
        gc.weightx = 0;

        panel5.add(label4, gc);

        jb1 = new JComboBox<>();

        jb1.setFont(f4);
        jb1.setPreferredSize(new Dimension(100, 30));
        jb1.setBackground(new Color(255, 255, 240));
        jb1.setForeground(c5);

        for (int i = 15; i <= 109; i++) {
            jb1.addItem(i);
        }

        gc.gridx = 1;
        gc.weightx = 1;

        panel5.add(jb1, gc);

        // Cash input.
        gc.gridy++;
        gc.gridx = 0;
        gc.gridwidth = 1;
        gc.fill = GridBagConstraints.HORIZONTAL;

        JLabel cashLbl = new JLabel("Cash Given:");

        cashLbl.setFont(f3);
        cashLbl.setForeground(c5);

        panel5.add(cashLbl, gc);

        gc.gridx = 1;
        gc.weightx = 1;

        tfCash = new JTextField();

        tfCash.setFont(f4);
        tfCash.setBackground(Color.PINK);
        tfCash.setForeground(c5);
        tfCash.setBorder(BorderFactory.createLineBorder(c1, 1));

        panel5.add(tfCash, gc);

        // Receipt area.
        ta2 = new JTextArea();

        ta2.setEditable(false);
        ta2.setFont(new Font("Playfair Display", Font.BOLD, 15));
        ta2.setBackground(new Color(128, 0, 32));
        ta2.setForeground(new Color(255, 255, 240));

        ta2.setText(
            "Order invoice will appear here after confirming order.\n" +
            "Please order something first.\n"
        );

        gc.gridy++;
        gc.gridx = 0;
        gc.gridwidth = 10;
        gc.fill = GridBagConstraints.BOTH;

        JScrollPane receiptScroll = new JScrollPane(ta2);

        receiptScroll.setPreferredSize(new Dimension(380, 400));

        panel5.add(receiptScroll, gc);

        // ================= ACTION BUTTONS =================

        JPanel actionPanel =
            new JPanel(new GridLayout(1, 4, 15, 15));

        actionPanel.setBackground(c4);

        actionPanel.setBorder(
            BorderFactory.createEmptyBorder(10, 10, 5, 10)
        );

        bt3 = createActionButton("Remove Last Item");
        bt3.addActionListener(this);
        actionPanel.add(bt3);

        bt4 = createActionButton("Clear Order");
        bt4.addActionListener(this);
        actionPanel.add(bt4);

        bt5 = createActionButton("Confirm Order");
        bt5.addActionListener(this);
        actionPanel.add(bt5);

        bt1 = createActionButton("Show Total");
        bt1.addActionListener(this);
        actionPanel.add(bt1);

        // Status bar.
        label5 = new JLabel("Welcome!");

        label5.setFont(f4);
        label5.setForeground(Color.WHITE);
        label5.setBackground(c1);
        label5.setOpaque(true);

        label5.setBorder(
            BorderFactory.createEmptyBorder(8, 12, 8, 12)
        );

        // Logo.
        img1 = loadIcon("logo.jpg", 100, 90);

        if (img1 != null) {

            label6 = new JLabel(img1);
            actionPanel.add(label6);
        }

        // Main layout.
        panel1.add(panel2, BorderLayout.WEST);
        panel1.add(panel3, BorderLayout.CENTER);
        panel1.add(panel5, BorderLayout.EAST);
        panel1.add(actionPanel, BorderLayout.NORTH);
        panel1.add(label5, BorderLayout.SOUTH);

        add(panel1);
    }

    // ================= ACTION BUTTON DESIGN =================

    private JButton createActionButton(String text) {

        JButton button = new JButton(text);

        button.setFont(f2);
        button.setBackground(c1);
        button.setForeground(Color.WHITE);
        button.setBorder(BorderFactory.createLineBorder(c5, 1));
        button.setFocusPainted(false);
        button.setPreferredSize(new Dimension(150, 40));

        return button;
    }

    // ================= BUTTON ACTIONS =================

    @Override
    public void actionPerformed(ActionEvent ae) {

        if (ae.getSource() == bt2) {

            try {

                double discount =
                    Double.parseDouble(tf2.getText().trim());

                orderService.applyDiscount(currentOrder, discount);

                ta2.append(
                    "\nDiscount set: " +
                    String.format("%.1f", discount) +
                    "% (applies on confirm)\n"
                );

                label5.setText(
                    "Discount noted; will apply on confirm"
                );

                refreshSummary();

            } catch (Exception ex) {

                ta2.append("\nInvalid discount input!\n");
                label5.setText("Invalid discount input");
            }

        } else if (ae.getSource() == bt3) {

            try {

                if (orderService.removeItemFromOrder(currentOrder, "")) {

                    label5.setText("Removed last item");
                    refreshSummary();

                } else {

                    label5.setText("No items to remove");
                }

            } catch (Exception e) {

                label5.setText("Error: " + e.getMessage());
            }

        } else if (ae.getSource() == bt4) {

            try {

                currentOrder.clear();

                label5.setText("Order cleared");
                refreshSummary();

            } catch (Exception e) {

                label5.setText("Error: " + e.getMessage());
            }

        } else if (ae.getSource() == bt5) {

            confirmCurrentOrder();

        } else if (ae.getSource() == bt1) {

            try {

                refreshSummary();

                String totalMsg =
                    "Current Total: " +
                    String.format("%.2f", currentOrder.getTotalPrice()) +
                    "৳";

                label5.setText(totalMsg);

                ta2.append(
                    totalMsg + "\nItems: " +
                    currentOrder.getTotalItems() + "\n"
                );

            } catch (Exception e) {

                label5.setText("Error: " + e.getMessage());
            }

        } else if (ae.getSource() instanceof JButton) {

            JButton clickedButton = (JButton) ae.getSource();

            Object value =
                clickedButton.getClientProperty("menuItem");

            if (value instanceof Entity.MenuItem) {

                Entity.MenuItem item =
                    (Entity.MenuItem) value;

                try {

                    orderService.addItemToOrder(
                        currentOrder, item, 1
                    );

                    label5.setText("Added: " + item.getName());

                    refreshSummary();

                } catch (Exception e) {

                    label5.setText("Error: " + e.getMessage());
                }
            }
        }
    }

    // ================= CONFIRM ORDER / MYSQL =================

    private void confirmCurrentOrder() {

        try {

            // Validate customer information.
            String name = tf1.getText().trim();

            Integer ageVal =
                (Integer) jb1.getSelectedItem();

            boolean genderSelected =
                rb1.isSelected() ||
                rb2.isSelected() ||
                rb3.isSelected() ||
                rb4.isSelected();

            if (name.isEmpty() || ageVal == null || !genderSelected) {

                ta2.append(
                    "\nPlease fill all customer information before confirming.\n"
                );

                label5.setText(
                    "Customer information incomplete"
                );

                return;
            }

            if (currentOrder.isEmpty()) {

                label5.setText("Your order is empty");
                return;
            }

            // Validate cash.
            String cashText = tfCash.getText().trim();

            double cashReceived = 0.0;

            if (!cashText.isEmpty()) {

                cashReceived = Double.parseDouble(cashText);
            }

            if (cashReceived < 0) {

                JOptionPane.showMessageDialog(
                    this,
                    "Cash cannot be negative."
                );

                return;
            }

            currentOrder.lockDiscount();

            double total = currentOrder.getTotalPrice();
            if (!cashText.isEmpty() && cashReceived < total) {

                JOptionPane.showMessageDialog(
                    this,
                    "Insufficient cash received!"
                );

                return;
            }

            double changeAmount =
                cashText.isEmpty() ? 0.0 : cashReceived - total;

            // Set customer details.
            customer.setName(name);
            customer.setAge(ageVal);

            String gender =
                rb1.isSelected() ? "Male" :
                rb2.isSelected() ? "Female" :
                rb3.isSelected() ? "Other" : "Monkey";

            customer.setGender(gender);

            // Confirm the order and update customer statistics.
            orderService.confirmOrder(currentOrder);

            // Save customer, order and order items to MySQL.
            DataManager.saveConfirmedOrder(
                currentOrder,
                cashReceived,
                changeAmount
            );

            // Show receipt after successful database save.
            ta2.append(
                "\n================ RECEIPT ================\n"
            );

            ta2.append(currentOrder.getBill());

            if (!cashText.isEmpty()) {

                ta2.append(
                    "Cash Given: " +
                    String.format("%.2f", cashReceived) +
                    "৳\n"
                );

                ta2.append(
                    "Change: " +
                    String.format("%.2f", changeAmount) +
                    "৳\n"
                );
            }

            ta2.append(
                "Database Status: Successfully Saved\n"
            );

            ta2.append(
                "==========================================\n"
            );

            label5.setText(
                "Order successfully saved to MySQL!"
            );

            JOptionPane.showMessageDialog(
                this,
                "Order successfully saved to MySQL!"
            );

            // Create a fresh customer for the next order.
            customer = new Customer();

            currentOrder =
                orderService.createOrder(customer);

            // Reset customer input fields.
            tf1.setText("");
            tf2.setText("");
            tfCash.setText("");

            bg1.clearSelection();

            rb1.setSelected(true);
            jb1.setSelectedItem(15);

            refreshSummary();

        } catch (NumberFormatException e) {

            JOptionPane.showMessageDialog(
                this,
                "Please enter a valid cash amount."
            );

        } catch (Exception e) {

            JOptionPane.showMessageDialog(
                this,
                "Could not save order to MySQL:\n" +
                e.getMessage(),
                "Order Saving Error",
                JOptionPane.ERROR_MESSAGE
            );

            label5.setText("Database saving failed!");

            e.printStackTrace();
        }
    }

    // ================= REFRESH ORDER SUMMARY =================

    private void refreshSummary() {

        ta1.setText(
            "Welcome to Hameem's Dhaba Sir!\nYour order:\n"
        );

        for (OrderItem item : currentOrder.getItems()) {
            Entity.MenuItem menuItem = item.getItem();

            String details =
                formatItemDetailsForSummary(menuItem);

            StringBuilder line = new StringBuilder();

            line.append(menuItem.getName());

            if (!details.isEmpty()) {

                line.append(" [")
                    .append(details)
                    .append("]");
            }

            line.append(" x").append(item.getQuantity());

            line.append(
                String.format(" %.2f", item.getTotalPrice())
            );

            line.append("৳");

            ta1.append(line.toString());
            ta1.append("\n");
        }

        ta1.append(
            "=====================\nTotal: " +
            String.format("%.2f", currentOrder.getTotalPrice()) +
            "৳\n"
        );
    }

    // ================= ITEM DETAILS =================

    private String formatItemDetailsForSummary(
            Entity.MenuItem item) {

        try {

            if (item instanceof Entity.Food) {

                Entity.Food food = (Entity.Food) item;

                String veg =
                    food.isVegetarian() ? "Veg" : "Non-Veg";

                return food.getCuisine() + ", " +
                    food.getSpiceLevel() + ", " + veg;

            } else if (item instanceof Entity.Drinks) {

                Entity.Drinks drink =
                    (Entity.Drinks) item;

                return drink.getServingInfo();

            } else {

                return item.getCategory();
            }

        } catch (Exception e) {

            return item.getCategory();
        }
    }

    // ================= IMAGE LOADER =================

    private ImageIcon loadIcon(
            String filename, int width, int height) {

        String[] candidates = {
            "/images/" + filename,
            "/cafe/images/" + filename
        };

        java.net.URL url = null;

        for (String path : candidates) {

            url = getClass().getResource(path);

            if (url != null) {
                break;
            }
        }

        if (url == null) {

            java.io.File file =
                new java.io.File("src/cafe/images", filename);

            if (file.exists()) {

                ImageIcon fileIcon =
                    new ImageIcon(file.getAbsolutePath());

                Image scaled =
                    fileIcon.getImage().getScaledInstance(
                        width,
                        height,
                        Image.SCALE_SMOOTH
                    );

                return new ImageIcon(scaled);
            }

            return null;
        }

        ImageIcon icon = new ImageIcon(url);

        Image scaled =
            icon.getImage().getScaledInstance(
                width,
                height,
                Image.SCALE_SMOOTH
            );

        return new ImageIcon(scaled);
    }

    // ================= MOUSE LISTENER =================

    @Override
    public void mouseClicked(MouseEvent e) {
    }

    @Override
    public void mousePressed(MouseEvent e) {
    }

    @Override
    public void mouseReleased(MouseEvent e) {
    }

    @Override
    public void mouseEntered(MouseEvent e) {
    }

    @Override
    public void mouseExited(MouseEvent e) {
    }
}