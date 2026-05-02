/*
 * Name: Abdul Rahman Moen Hemaid
 * ID: 120240672
 */
package utils;

import models.MenuItem;
import models.Order;
import models.RestaurantTable;
import java.util.List;
import java.util.stream.Collectors;

public class StreamService {

    public List<RestaurantTable> filterByTableNumber(List<RestaurantTable> tables, int tableNumber) {
        return tables.stream()
                .filter(t -> t.getTableNumber() == tableNumber)
                .collect(Collectors.toList());
    }

    public List<RestaurantTable> sortByCapacity(List<RestaurantTable> tables) {
        return tables.stream()
                .sorted((t1, t2) -> t1.getCapacity() - t2.getCapacity())
                .collect(Collectors.toList());
    }

    public List<MenuItem> filterByName(List<MenuItem> items, String name) {
        return items.stream()
                .filter(item -> item.getName().toLowerCase().contains(name.toLowerCase()))
                .collect(Collectors.toList());
    }

    public List<MenuItem> filterByCategory(List<MenuItem> items, String category) {
        return items.stream()
                .filter(item -> item.getCategory().equalsIgnoreCase(category))
                .collect(Collectors.toList());
    }

    public List<MenuItem> sortByPrice(List<MenuItem> items) {
        return items.stream()
                .sorted((i1, i2) -> Double.compare(i1.getPrice(), i2.getPrice()))
                .collect(Collectors.toList());
    }

    public List<Order> filterByStatus(List<Order> orders, String status) {
        return orders.stream()
                .filter(o -> o.getStatus().equalsIgnoreCase(status))
                .collect(Collectors.toList());
    }

    public List<Order> filterByTableId(List<Order> orders, int tableId) {
        return orders.stream()
                .filter(o -> o.getTableId() == tableId)
                .collect(Collectors.toList());
    }

    public List<Order> sortByQuantity(List<Order> orders) {
        return orders.stream()
                .sorted((o1, o2) -> o1.getQuantity() - o2.getQuantity())
                .collect(Collectors.toList());
    }

    public List<Order> sortByStatus(List<Order> orders) {
        return orders.stream()
                .sorted((o1, o2) -> o1.getStatus().compareTo(o2.getStatus()))
                .collect(Collectors.toList());
    }
}
