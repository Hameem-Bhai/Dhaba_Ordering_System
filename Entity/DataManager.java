package Entity;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;

public class DataManager {

    private DataManager() {
    }

    public static void ensureDataDirectory() {
        // MySQL is used instead of local .dat files.
    }

    public static void saveConfirmedOrder(
            Order order, double cashReceived, double changeAmount)
            throws SQLException {

        if (order == null || order.getCustomer() == null) {
            throw new SQLException("Order or customer is missing.");
        }

        String customerSQL =
            "INSERT INTO customers " +
            "(customer_name, age, gender, phone_number, email, " +
            "registration_date, total_orders, total_spent) " +
            "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

        String orderSQL =
            "INSERT INTO orders " +
            "(customer_id, subtotal, discount_percent, discount_amount, " +
            "total_amount, cash_received, change_amount, order_status) " +
            "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

        String findItemSQL =
            "SELECT item_id FROM menu_items WHERE item_name = ? LIMIT 1";

        String orderItemSQL =
            "INSERT INTO order_items " +
            "(order_id, item_id, quantity, unit_price, line_total) " +
            "VALUES (?, ?, ?, ?, ?)";

        try (Connection con = DBConnection.getConnection()) {

            con.setAutoCommit(false);

            try {
                Customer customer = order.getCustomer();

                // Save customer
                int customerId;

                try (PreparedStatement ps = con.prepareStatement(
                        customerSQL, Statement.RETURN_GENERATED_KEYS)) {

                    ps.setString(1, customer.getName());
                    ps.setInt(2, customer.getAge());
                    ps.setString(3, customer.getGender());
                    ps.setString(4, customer.getPhoneNumber());
                    ps.setString(5, customer.getEmail());

                    if (customer.getRegistrationDate() == null) {
                        ps.setTimestamp(6,
                            new Timestamp(System.currentTimeMillis()));
                    } else {
                        ps.setTimestamp(6, Timestamp.valueOf(
                            customer.getRegistrationDate()));
                    }

                    ps.setInt(7, customer.getTotalOrders());
                    ps.setDouble(8, customer.getTotalSpent());

                    ps.executeUpdate();

                    try (ResultSet rs = ps.getGeneratedKeys()) {
                        if (!rs.next()) {
                            throw new SQLException(
                                "Customer ID was not generated.");
                        }

                        customerId = rs.getInt(1);
                    }
                }

                // Save order
                int orderId;

                try (PreparedStatement ps = con.prepareStatement(
                        orderSQL, Statement.RETURN_GENERATED_KEYS)) {

                    ps.setInt(1, customerId);
                    ps.setDouble(2, order.getSubtotal());
                    ps.setDouble(3, order.getDiscountPercent());
                    ps.setDouble(4, order.getDiscountAmount());
                    ps.setDouble(5, order.getTotalPrice());
                    ps.setDouble(6, cashReceived);
                    ps.setDouble(7, changeAmount);
                    ps.setString(8, order.getOrderStatus());

                    ps.executeUpdate();

                    try (ResultSet rs = ps.getGeneratedKeys()) {
                        if (!rs.next()) {
                            throw new SQLException(
                                "Order ID was not generated.");
                        }

                        orderId = rs.getInt(1);
                    }
                }

                // Save order items
                try (PreparedStatement find =
                            con.prepareStatement(findItemSQL);
                     PreparedStatement insert =
                            con.prepareStatement(orderItemSQL)) {

                                for (OrderItem item : order.getItems()) {
                        find.setString(1, item.getItemName());

                        int itemId;

                        try (ResultSet rs = find.executeQuery()) {
                            if (!rs.next()) {
                                throw new SQLException(
                                    "Menu item not found: " +
                                    item.getItemName());
                            }

                            itemId = rs.getInt("item_id");
                        }

                        insert.setInt(1, orderId);
                        insert.setInt(2, itemId);
                        insert.setInt(3, item.getQuantity());
                        insert.setDouble(4, item.getItemPrice());
                        insert.setDouble(5, item.getTotalPrice());

                        insert.executeUpdate();
                    }
                }

                con.commit();

            } catch (Exception e) {

                con.rollback();

                if (e instanceof SQLException) {
                    throw (SQLException) e;
                }

                throw new SQLException(
                    "Failed to save order.", e);
            }
        }
    }
}