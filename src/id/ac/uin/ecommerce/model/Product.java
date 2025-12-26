package id.ac.uin.ecommerce.model;

public class Product {
    private int id;
    private Category category;
    private String code;
    private String name;
    private double price;
    private int stock;
    private String status; // "ACTIVE" / "INACTIVE"

    public Product() {
    }

    public Product(int id, Category category, String code, String name, double price, int stock, String status) {
        this.id = id;
        this.category = category;
        this.code = code;
        this.name = name;
        this.price = price;
        this.stock = stock;
        this.status = status;
    }

    public Product(int id, String code, String name, double price, int stock) {
        this.id = id;
        this.code = code;
        this.name = name;
        this.price = price;
        this.stock = stock;
        this.status = "ACTIVE";
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public Category getCategory() {
        return category;
    }

    public void setCategory(Category category) {
        this.category = category;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public double getPrice() {
        return price;
    }

    public void setPrice(double price) {
        this.price = price;
    }

    public int getStock() {
        return stock;
    }

    public void setStock(int stock) {
        this.stock = stock;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public boolean isActive() {
        return "ACTIVE".equalsIgnoreCase(status);
    }

    @Override
    public String toString() {
        return code + " - " + name;
    }
}
