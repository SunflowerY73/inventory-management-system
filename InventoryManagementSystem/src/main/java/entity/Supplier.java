package main.java.entity;

public class Supplier {
    private Integer supplierId;
    private String supplierName;
    private String contact;
    private String cooperationStatus; // 正常/暂停

    public Supplier() {}

    public Supplier(String supplierName, String contact) {
        this.supplierName = supplierName;
        this.contact = contact;
        this.cooperationStatus = "正常";
    }

    // Getters and Setters
    public Integer getSupplierId() { return supplierId; }
    public void setSupplierId(Integer supplierId) { this.supplierId = supplierId; }

    public String getSupplierName() { return supplierName; }
    public void setSupplierName(String supplierName) { this.supplierName = supplierName; }

    public String getContact() { return contact; }
    public void setContact(String contact) { this.contact = contact; }

    public String getCooperationStatus() { return cooperationStatus; }
    public void setCooperationStatus(String cooperationStatus) { this.cooperationStatus = cooperationStatus; }

    @Override
    public String toString() {
        return String.format("SUP%05d - %s", supplierId, supplierName);
    }
}
