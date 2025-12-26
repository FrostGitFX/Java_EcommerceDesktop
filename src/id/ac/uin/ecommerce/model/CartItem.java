package id.ac.uin.ecommerce.model;

public class CartItem {
    private Product product;
    private int quantity;
    private double appliedDiscountPercentage;

    public CartItem() {
    }

    public CartItem(Product product, int quantity, double appliedDiscountPercentage) {
        this.product = product;
        this.quantity = quantity;
        this.appliedDiscountPercentage = appliedDiscountPercentage;
    }

    public CartItem(Product product, int quantity) {
        this(product, quantity, 0.0);
    }

    public Product getProduct() {
        return product;
    }

    public void setProduct(Product product) {
        this.product = product;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public double getAppliedDiscountPercentage() {
        return appliedDiscountPercentage;
    }

    public void setAppliedDiscountPercentage(double appliedDiscountPercentage) {
        this.appliedDiscountPercentage = appliedDiscountPercentage;
    }

    public double getSubtotalBeforeDiscount() {
        if (product == null)
            return 0.0;
        return product.getPrice() * quantity;
    }

    public double getDiscountAmount() {
        return getSubtotalBeforeDiscount() * (appliedDiscountPercentage / 100.0);
    }

    public double getSubtotalAfterDiscount() {
        return getSubtotalBeforeDiscount() - getDiscountAmount();
    }
}
