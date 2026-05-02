/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package models;

/**
 *
 * @author mohammed
 */
/*
 * Name: Mohammed Hammouda
 * ID: 120230487
 */
public class RestaurantTable {
    private int id;
    private int tableNumber;
    private int capacity;

    public RestaurantTable(int id, int tableNumber, int capacity) {
        this.id = id;
        this.tableNumber = tableNumber;
        this.capacity = capacity;
    }

    public int getId() { return id; }
    public int getTableNumber() { return tableNumber; }
    public int getCapacity() { return capacity; }
    
    public void setTableNumber(int tableNumber) { 
        this.tableNumber = tableNumber; 
    }
    public void setCapacity(int capacity) { 
        this.capacity = capacity; 
    }

    public String toFileString() {
        return id + "," + tableNumber + "," + capacity;
    }

    public static RestaurantTable fromFileString(String line) {
        String[] parts = line.split(",");
        return new RestaurantTable(
            Integer.parseInt(parts[0]),
            Integer.parseInt(parts[1]),
            Integer.parseInt(parts[2])
        );
    }
}
