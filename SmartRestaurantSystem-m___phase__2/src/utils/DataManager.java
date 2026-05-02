/*
 * Name: Abdul Rahman Moen Hemaid
 * ID: 120240672
 */
package utils;

import models.MenuItem;
import models.Order;
import models.RestaurantTable;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class DataManager {

    private List<RestaurantTable> tables = new ArrayList<>();
    private List<MenuItem> menuItems = new ArrayList<>();
    private List<Order> orders = new ArrayList<>();

    public DataManager() {
        loadTables();
        loadMenuItems();
        loadOrders();
    }

    private void loadTables() {
        List<String> lines = FileHandler.readLines("data/tables.txt");
        for (String line : lines) {
            tables.add(RestaurantTable.fromFileString(line));
        }
    }

    private void loadMenuItems() {
        List<String> lines = FileHandler.readLines("data/menuitems.txt");
        for (String line : lines) {
            menuItems.add(MenuItem.fromFileString(line));
        }
    }

    private void loadOrders() {
        List<String> lines = FileHandler.readLines("data/orders.txt");
        for (String line : lines) {
            orders.add(Order.fromFileString(line));
        }
    }

    public List<RestaurantTable> getAllTables() {
        return tables;
    }

    public List<MenuItem> getAllMenuItems() {
        return menuItems;
    }

    public List<Order> getAllOrders() {
        return orders;
    }

    public List<RestaurantTable> filterTablesByNumber(int tableNumber) {
        return tables.stream()
                .filter(t -> t.getTableNumber() == tableNumber)
                .collect(Collectors.toList());
    }

    public List<RestaurantTable> sortTablesByCapacity() {
        return tables.stream()
                .sorted((t1, t2) -> t1.getCapacity() - t2.getCapacity())
                .collect(Collectors.toList());
    }

    public List<MenuItem> filterMenuByName(String name) {
        return menuItems.stream()
                .filter(item -> item.getName().toLowerCase().contains(name.toLowerCase()))
                .collect(Collectors.toList());
    }

    public List<MenuItem> filterMenuByCategory(String category) {
        return menuItems.stream()
                .filter(item -> item.getCategory().equalsIgnoreCase(category))
                .collect(Collectors.toList());
    }

    public List<MenuItem> sortMenuByPrice() {
        return menuItems.stream()
                .sorted((i1, i2) -> Double.compare(i1.getPrice(), i2.getPrice()))
                .collect(Collectors.toList());
    }

    public List<Order> filterOrdersByStatus(String status) {
        return orders.stream()
                .filter(o -> o.getStatus().equalsIgnoreCase(status))
                .collect(Collectors.toList());
    }

    public List<Order> filterOrdersByTableId(int tableId) {
        return orders.stream()
                .filter(o -> o.getTableId() == tableId)
                .collect(Collectors.toList());
    }

    public List<Order> sortOrdersByQuantity() {
        return orders.stream()
                .sorted((o1, o2) -> o1.getQuantity() - o2.getQuantity())
                .collect(Collectors.toList());
    }

    public List<Order> sortOrdersByStatus() {
        return orders.stream()
                .sorted((o1, o2) -> o1.getStatus().compareTo(o2.getStatus()))
                .collect(Collectors.toList());
    }

    public void reloadTables() {
        tables.clear();
        loadTables();
    }

    public void reloadMenuItems() {
        menuItems.clear();
        loadMenuItems();
    }

    public void reloadOrders() {
        orders.clear();
        loadOrders();
    }
}
