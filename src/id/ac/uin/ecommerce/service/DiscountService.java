package id.ac.uin.ecommerce.service;

import id.ac.uin.ecommerce.dao.DiscountDAO;
import id.ac.uin.ecommerce.model.Discount;
import id.ac.uin.ecommerce.model.Product;
import java.time.LocalDate;
import java.util.List;

public class DiscountService {
    private final DiscountDAO discountDAO = new DiscountDAO();

    public double getBestItemDiscountPercentage(Product product, LocalDate today) {
        if (product == null)
            return 0.0;
        if (today == null)
            today = LocalDate.now();
        double best = 0.0;

        List<Discount> productDiscounts = discountDAO.findByProduct(product.getId(), today);
        for (Discount d : productDiscounts) {
            if (d.getPercentage() > best) {
                best = d.getPercentage();
            }
        }

        if (product.getCategory() != null) {
            List<Discount> categoryDiscounts = discountDAO.findByCategory(product.getCategory().getId(), today);
            for (Discount d : categoryDiscounts) {
                if (d.getPercentage() > best) {
                    best = d.getPercentage();
                }
            }
        }
        return best;
    }

    public double getBestOrderDiscountPercentage(double orderTotal, LocalDate today) {
        if (orderTotal <= 0)
            return 0.0;
        if (today == null)
            today = LocalDate.now();
        double best = 0.0;
        List<Discount> orderDiscounts = discountDAO.findOrderDiscounts(today);
        for (Discount d : orderDiscounts) {
            Double min = d.getMinOrderTotal();
            if (min == null || orderTotal >= min) {
                if (d.getPercentage() > best) {
                    best = d.getPercentage();
                }
            }
        }
        return best;
    }
}
