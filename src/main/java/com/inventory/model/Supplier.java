package com.inventory.model;

import java.util.Objects;

/**
 * Supplier model representing product suppliers.
 */
public class Supplier {
    private int id;
    private String name;
    private String contact;
    
    // Constructors
    public Supplier() {}
    
    public Supplier(String name, String contact) {
        this.name = name;
        this.contact = contact;
    }
    
    public Supplier(int id, String name, String contact) {
        this.id = id;
        this.name = name;
        this.contact = contact;
    }
    
    // Getters and Setters
    public int getId() {
        return id;
    }
    
    public void setId(int id) {
        this.id = id;
    }
    
    public String getName() {
        return name;
    }
    
    public void setName(String name) {
        this.name = name;
    }
    
    public String getContact() {
        return contact;
    }
    
    public void setContact(String contact) {
        this.contact = contact;
    }
    
    // Validation methods
    public boolean isValid() {
        return validateName() && validateContact();
    }
    
    public boolean validateName() {
        return name != null && !name.trim().isEmpty() && name.length() <= 100;
    }
    
    public boolean validateContact() {
        return contact != null && !contact.trim().isEmpty() && contact.length() <= 100;
    }
    
    // toString, equals, hashCode
    @Override
    public String toString() {
        return "Supplier{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", contact='" + contact + '\'' +
                '}';
    }
    
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Supplier supplier = (Supplier) o;
        return id == supplier.id && 
               Objects.equals(name, supplier.name) && 
               Objects.equals(contact, supplier.contact);
    }
    
    @Override
    public int hashCode() {
        return Objects.hash(id, name, contact);
    }
}