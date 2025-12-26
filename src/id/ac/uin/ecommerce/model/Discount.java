package id.ac.uin.ecommerce.model;

import java.time.LocalDate;

public class Discount {
    public enum DiscountType {
        PRODUCT,
        CATEGORY,
        ORDER
    }

    private int id;
    private String name;
    private DiscountType type;
    private Integer productId;
    private Integer categoryId;
    private Double minOrderTotal;
    private double percentage;
    private LocalDate startDate;
    private LocalDate endDate;
    private boolean active;

    public Discount() {
    }

    public Discount(int id, String name, DiscountType type, Integer productId, Integer categoryId, Double minOrderTotal,
            double percentage, LocalDate startDate, LocalDate endDate, boolean active) {
        this.id = id;
        this.name = name;
        this.type = type;
        this.productId = productId;
        this.categoryId = categoryId;
        this.minOrderTotal = minOrderTotal;
        this.percentage = percentage;
        this.startDate = startDate;
        this.endDate = endDate;
        this.active = active;
    }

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

    public DiscountType getType() {
        return type;
    }

    public void setType(DiscountType type) {
        this.type = type;
    }

    public Integer getProductId() {
        return productId;
    }

    public void setProductId(Integer productId) {
        this.productId = productId;
    }

    public Integer getCategoryId() {
        return categoryId;
    }

    public void setCategoryId(Integer categoryId) {
        this.categoryId = categoryId;
    }

    public Double getMinOrderTotal() {
        return minOrderTotal;
    }

    public void setMinOrderTotal(Double minOrderTotal) {
        this.minOrderTotal = minOrderTotal;
    }

    public double getPercentage() {
        return percentage;
    }

    public void setPercentage(double percentage) {
        this.percentage = percentage;
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public void setStartDate(LocalDate startDate) {
        this.startDate = startDate;
    }

    public LocalDate getEndDate() {
        return endDate;
    }

    public void setEndDate(LocalDate endDate) {
        this.endDate = endDate;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    public boolean isCurrentlyActive(LocalDate today) {
        if (!active)
            return false;
        if (startDate != null && today.isBefore(startDate))
            return false;
        if (endDate != null && today.isAfter(endDate))
            return false;
        return true;
    }

    @Override
    public String toString() {
        return name + " (" + percentage + "%)";
    }
}
