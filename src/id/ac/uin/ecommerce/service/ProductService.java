package id.ac.uin.ecommerce.service;

import id.ac.uin.ecommerce.dao.CategoryDAO;
import id.ac.uin.ecommerce.dao.ProductDAO;
import id.ac.uin.ecommerce.model.Category;
import id.ac.uin.ecommerce.model.Product;
import java.util.List;

public class ProductService {
    private final ProductDAO productDAO = new ProductDAO();
    private final CategoryDAO categoryDAO = new CategoryDAO();

    public List<Category> getAllActiveCategories() {
        return categoryDAO.findAllActive();
    }

    public List<Product> getAllProducts() {
        return productDAO.findAll();
    }

    public List<Product> getProductsByCategory(int categoryId) {
        return productDAO.findByCategory(categoryId);
    }

    public List<Product> searchProducts(String keyword, Integer categoryId) {
        if (keyword == null)
            keyword = "";
        return productDAO.search(keyword.trim(), categoryId);
    }

    // TAMBAHAN: Method untuk mendapatkan produk berdasarkan ID
    public Product getProductById(int id) {
        return productDAO.findById(id);
    }

    public boolean saveProduct(Product p) {
        if (p.getId() == 0) {
            return productDAO.insert(p);
        } else {
            return productDAO.update(p);
        }
    }

    public boolean deleteProduct(int id) {
        return productDAO.delete(id);
    }

    public boolean updateStock(int productId, int newStock) {
        return productDAO.updateStock(productId, newStock);
    }

    public Category getCategoryById(int id) {
        return categoryDAO.findById(id);
    }
}