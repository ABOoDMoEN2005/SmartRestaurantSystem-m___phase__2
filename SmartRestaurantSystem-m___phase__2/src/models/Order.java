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
public class Order {
    private int id;
    private int tableId;
    private int itemId;
    private int quantity;
    private String status;

    public Order(int id, int tableId, int itemId, 
                 int quantity, String status) {
        this.id = id;
        this.tableId = tableId;
        this.itemId = itemId;
        this.quantity = quantity;
        this.status = status;
    }

    public int getId() { return id; }
    public int getTableId() { return tableId; }
    public int getItemId() { return itemId; }
    public int getQuantity() { return quantity; }
    public String getStatus() { return status; }
    
    public void setStatus(String status) { this.status = status; }

    public String toFileString() {
        return id + "," + tableId + "," + itemId + 
               "," + quantity + "," + status;
    }

    public static Order fromFileString(String line) {
        String[] parts = line.split(",");
        return new Order(
            Integer.parseInt(parts[0]),
            Integer.parseInt(parts[1]),
            Integer.parseInt(parts[2]),
            Integer.parseInt(parts[3]),
            parts[4]
        );
    }
}
