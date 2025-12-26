package id.ac.uin.ecommerce.service;

import id.ac.uin.ecommerce.model.CartItem;
import id.ac.uin.ecommerce.model.Product;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class CartService {
    private final List<CartItem> items = new ArrayList<>();

    public List<CartItem> getItems() {
        return Collections.unmodifiableList(items);
    }

    public void addItem(Product product, int qty) {
        if (product == null || qty <= 0)
            return;
        for (CartItem ci : items) {
            if (ci.getProduct().getId() == product.getId()) {
                ci.setQuantity(ci.getQuantity() + qty);
                return;
            }
        }
        items.add(new CartItem(product, qty));
    }

    public void updateQuantity(Product product, int qty) {
        if (product == null)
            return;
        for (CartItem ci : items) {
            if (ci.getProduct().getId() == product.getId()) {
                if (qty <= 0) {
                    items.remove(ci);
                } else {
                    ci.setQuantity(qty);
                }
                return;
            }
        }
    }

    public void removeItem(Product product) {
        if (product == null)
            return;
        items.removeIf(ci -> ci.getProduct().getId() == product.getId());
    }

    public void clear() {
        items.clear();
    }

    public double getTotalBeforeDiscount() {
        double total = 0.0;
        for (CartItem ci : items) {
            total += ci.getSubtotalBeforeDiscount();
        }
        return total;
    }
}
