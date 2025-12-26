package id.ac.uin.ecommerce.model;

import java.time.LocalDate;

public class ReportRow {
    private LocalDate date;
    private String categoryName;
    private String productCode;
    private String productName;
    private int quantity;
    private double totalAmount;

    public ReportRow() {
    }

    public ReportRow(LocalDate date, String categoryName, String productCode, 
                     String productName, int quantity, double totalAmount) {
        this.date = date;
        this.categoryName = categoryName;
        this.productCode = productCode;
        this.productName = productName;
        this.quantity = quantity;
        this.totalAmount = totalAmount;
    }

    // Getters and Setters
    public LocalDate getDate() {
        return date;
    }

    public void setDate(LocalDate date) {
        this.date = date;
    }

    public String getCategoryName() {
        return categoryName;
    }

    public void setCategoryName(String categoryName) {
        this.categoryName = categoryName;
    }

    public String getProductCode() {
        return productCode;
    }

    public void setProductCode(String productCode) {
        this.productCode = productCode;
    }

    public String getProductName() {
        return productName;
    }

    public void setProductName(String productName) {
        this.productName = productName;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public double getTotalAmount() {
        return totalAmount;
    }

    public void setTotalAmount(double totalAmount) {
        this.totalAmount = totalAmount;
    }
}