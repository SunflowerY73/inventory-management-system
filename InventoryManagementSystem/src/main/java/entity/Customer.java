package main.java.entity;

public class Customer {
    private Integer customerId;
    private String customerName;
    private String contact;

    public Customer() {}

    public Customer(String customerName, String contact) {
        this.customerName = customerName;
        this.contact = contact;
    }

    // Getters and Setters
    public Integer getCustomerId() { return customerId; }
    public void setCustomerId(Integer customerId) { this.customerId = customerId; }

    public String getCustomerName() { return customerName; }
    public void setCustomerName(String customerName) { this.customerName = customerName; }

    public String getContact() { return contact; }
    public void setContact(String contact) { this.contact = contact; }

    @Override
    public String toString() {
        return String.format("CUS%05d - %s", customerId, customerName);
    }
}