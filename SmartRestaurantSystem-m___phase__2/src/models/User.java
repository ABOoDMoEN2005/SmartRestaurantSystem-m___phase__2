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
public class User {
    private int id;
    private String firstName;
    private String lastName;
    private String email;
    private String passwordHash; 

    public User(int id, String firstName, String lastName, 
                String email, String passwordHash) {
        this.id = id;
        this.firstName = firstName;
        this.lastName = lastName;
        this.email = email;
        this.passwordHash = passwordHash;
    }

    public int getId() { return id; }
    public String getFirstName() { return firstName; }
    public String getLastName() { return lastName; }
    public String getEmail() { return email; }
    public String getPasswordHash() { return passwordHash; }

    public String toFileString() {
        return id + "," + firstName + "," + lastName + 
               "," + email + "," + passwordHash;
    }

    public static User fromFileString(String line) {
        String[] parts = line.split(",");
        return new User(
            Integer.parseInt(parts[0]),
            parts[1],
            parts[2],
            parts[3],
            parts[4]
        );
    }
}