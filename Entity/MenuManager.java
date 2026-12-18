
package Entity;

import java.sql.*;
import java.util.*;
import java.util.stream.Collectors;

public class MenuManager {

    private List<MenuItem> menuItems;

    public MenuManager() {
        menuItems = new ArrayList<>();
        loadMenuItems();
    }

    // Keep this constructor in case another class uses it.
    // The file path is no longer needed.
    public MenuManager(String dataFilePath) {
        this();
    }

    public List<MenuItem> getMenuItems() {
        return new ArrayList<>(menuItems);
    }

    public List<MenuItem> getAvailableItems() {
        return menuItems.stream()
                .filter(MenuItem::isAvailable)
                .collect(Collectors.toList());
    }

    public List<MenuItem> getItemsByCategory(String category) {
        return menuItems.stream()
                .filter(item -> item.getCategory()
                .equalsIgnoreCase(category))
                .collect(Collectors.toList());
    }

    // LOAD MENU ITEMS FROM MYSQL
    public void loadMenuItems() {

        menuItems.clear();

        String sql = "SELECT item_name, item_type, price, "
                   + "description, image_path, is_available "
                   + "FROM menu_items";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement pst = con.prepareStatement(sql);
             ResultSet rs = pst.executeQuery()) {

            while (rs.next()) {

                String name = rs.getString("item_name");
                String type = rs.getString("item_type");
                double price = rs.getDouble("price");
                String description = rs.getString("description");
                String imagePath = rs.getString("image_path");
                boolean available = rs.getBoolean("is_available");

                MenuItem item;

                if ("Drinks".equalsIgnoreCase(type)) {
                    item = new Drinks(name, price, description);
                } 
                else if ("Food".equalsIgnoreCase(type)) {
                    item = new Food(name, price, description);
                } 
                else {
                    continue;
                }

                item.setImagePath(imagePath);
                item.setAvailable(available);

                menuItems.add(item);
            }

            System.out.println("Menu loaded from MySQL: "
                    + menuItems.size() + " items");

        } catch (SQLException e) {
            throw new RuntimeException(
                    "Could not load menu from MySQL", e);
        }
    }

    // ADD ITEM TO MYSQL
    public void addMenuItem(MenuItem item) {

        if (item == null) {
            throw new IllegalArgumentException(
                    "Menu item cannot be null");
        }

        String sql = "INSERT INTO menu_items "
                + "(item_name, item_type, price, description, "
                + "image_path, is_available) "
                + "VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement pst = con.prepareStatement(sql)) {

            pst.setString(1, item.getName());
            pst.setString(2, item.getClass().getSimpleName());
            pst.setDouble(3, item.getPrice());
            pst.setString(4, item.getDescription());
            pst.setString(5, item.getImagePath());
            pst.setBoolean(6, item.isAvailable());

            pst.executeUpdate();

            loadMenuItems();

        } catch (SQLException e) {
            throw new RuntimeException(
                    "Could not add menu item", e);
        }
    }

    // REMOVE ITEM FROM MYSQL
    public void removeMenuItem(String name) {

        String sql = "DELETE FROM menu_items WHERE item_name = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement pst = con.prepareStatement(sql)) {

            pst.setString(1, name);
            pst.executeUpdate();

            loadMenuItems();

        } catch (SQLException e) {
            throw new RuntimeException(
                    "Could not remove menu item", e);
        }
    }

    public MenuItem findMenuItem(String name) {

        return menuItems.stream()
                .filter(item -> item.getName()
                .equalsIgnoreCase(name))
                .findFirst()
                .orElse(null);
    }

    // UPDATE PRICE IN MYSQL
    public void updateMenuItemPrice(String name, double newPrice) {

        String sql = "UPDATE menu_items SET price = ? "
                   + "WHERE item_name = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement pst = con.prepareStatement(sql)) {

            pst.setDouble(1, newPrice);
            pst.setString(2, name);

            int updated = pst.executeUpdate();

            if (updated == 0) {
                throw new NoSuchElementException(
                        "Menu item not found: " + name);
            }

            loadMenuItems();

        } catch (SQLException e) {
            throw new RuntimeException(
                    "Could not update menu item price", e);
        }
    }

    // SAVE EXISTING MENU ITEM CHANGES TO MYSQL
    public void saveMenuItems() {

        String sql = "UPDATE menu_items SET "
                + "price = ?, description = ?, image_path = ?, "
                + "is_available = ? WHERE item_name = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement pst = con.prepareStatement(sql)) {

            for (MenuItem item : menuItems) {

                pst.setDouble(1, item.getPrice());
                pst.setString(2, item.getDescription());
                pst.setString(3, item.getImagePath());
                pst.setBoolean(4, item.isAvailable());
                pst.setString(5, item.getName());

                pst.addBatch();
            }

            pst.executeBatch();

        } catch (SQLException e) {
            throw new RuntimeException(
                    "Could not save menu items", e);
        }
    }

    public int getTotalItems() {
        return menuItems.size();
    }

    public int getAvailableItemsCount() {
        return (int) menuItems.stream()
                .filter(MenuItem::isAvailable)
                .count();
    }
}
