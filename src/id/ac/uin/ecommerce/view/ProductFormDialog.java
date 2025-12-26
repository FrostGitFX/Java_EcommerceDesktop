package id.ac.uin.ecommerce.view;

import id.ac.uin.ecommerce.model.Category;
import id.ac.uin.ecommerce.model.Product;
import javax.swing.*;
import java.awt.*;
import java.util.List;

public class ProductFormDialog extends JDialog {
    private final JTextField txtCode = new JTextField(15);
    private final JTextField txtName = new JTextField(25);
    private final JTextField txtPrice = new JTextField(10);
    private final JTextField txtStock = new JTextField(10);
    private final JComboBox<Category> cbCategory = new JComboBox<>();
    private final JComboBox<String> cbStatus = new JComboBox<>(new String[] { "ACTIVE", "INACTIVE" });
    private final JButton btnSave = new JButton("Simpan");
    private final JButton btnCancel = new JButton("Batal");
    private Product product;
    private boolean saved = false;

    public ProductFormDialog(Dialog parent, Product product, List<Category> categories) {
        super(parent, true);
        this.product = product;
        setTitle(product == null ? "Tambah Produk" : "Edit Produk");
        setSize(500, 350);
        setLocationRelativeTo(parent);
        
        if (categories != null) {
            for (Category c : categories) {
                cbCategory.addItem(c);
            }
        }
        
        initUI();
        initEvents();
        loadData();
    }

    private void initUI() {
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        JPanel formPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        
        int row = 0;
        
        // Kode Produk
        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.weightx = 0;
        formPanel.add(new JLabel("Kode Produk:"), gbc);
        gbc.gridx = 1;
        gbc.weightx = 1;
        formPanel.add(txtCode, gbc);
        
        row++;
        
        // Nama Produk
        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.weightx = 0;
        formPanel.add(new JLabel("Nama Produk:"), gbc);
        gbc.gridx = 1;
        gbc.weightx = 1;
        formPanel.add(txtName, gbc);
        
        row++;
        
        // Kategori
        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.weightx = 0;
        formPanel.add(new JLabel("Kategori:"), gbc);
        gbc.gridx = 1;
        gbc.weightx = 1;
        formPanel.add(cbCategory, gbc);
        
        row++;
        
        // Harga
        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.weightx = 0;
        formPanel.add(new JLabel("Harga:"), gbc);
        gbc.gridx = 1;
        gbc.weightx = 1;
        formPanel.add(txtPrice, gbc);
        
        row++;
        
        // Stok
        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.weightx = 0;
        formPanel.add(new JLabel("Stok:"), gbc);
        gbc.gridx = 1;
        gbc.weightx = 1;
        formPanel.add(txtStock, gbc);
        
        row++;
        
        // Status
        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.weightx = 0;
        formPanel.add(new JLabel("Status:"), gbc);
        gbc.gridx = 1;
        gbc.weightx = 1;
        formPanel.add(cbStatus, gbc);
        
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttonPanel.add(btnSave);
        buttonPanel.add(btnCancel);
        
        mainPanel.add(formPanel, BorderLayout.CENTER);
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);
        
        setContentPane(mainPanel);
    }

    private void initEvents() {
        btnSave.addActionListener(e -> onSave());
        btnCancel.addActionListener(e -> dispose());
    }

    private void loadData() {
        if (product != null) {
            txtCode.setText(product.getCode());
            txtName.setText(product.getName());
            txtPrice.setText(String.valueOf(product.getPrice()));
            txtStock.setText(String.valueOf(product.getStock()));
            cbStatus.setSelectedItem(product.getStatus());
            
            if (product.getCategory() != null) {
                for (int i = 0; i < cbCategory.getItemCount(); i++) {
                    Category c = cbCategory.getItemAt(i);
                    if (c != null && c.getId() == product.getCategory().getId()) {
                        cbCategory.setSelectedIndex(i);
                        break;
                    }
                }
            }
        }
    }

    private void onSave() {
        String code = txtCode.getText().trim();
        String name = txtName.getText().trim();
        String priceStr = txtPrice.getText().trim();
        String stockStr = txtStock.getText().trim();
        Category category = (Category) cbCategory.getSelectedItem();
        String status = (String) cbStatus.getSelectedItem();
        
        // Validasi
        if (code.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Kode produk tidak boleh kosong.");
            txtCode.requestFocus();
            return;
        }
        
        if (name.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Nama produk tidak boleh kosong.");
            txtName.requestFocus();
            return;
        }
        
        if (category == null) {
            JOptionPane.showMessageDialog(this, "Kategori harus dipilih.");
            cbCategory.requestFocus();
            return;
        }
        
        double price;
        try {
            price = Double.parseDouble(priceStr);
            if (price < 0) {
                JOptionPane.showMessageDialog(this, "Harga tidak boleh negatif.");
                txtPrice.requestFocus();
                return;
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Harga harus berupa angka.");
            txtPrice.requestFocus();
            return;
        }
        
        int stock;
        try {
            stock = Integer.parseInt(stockStr);
            if (stock < 0) {
                JOptionPane.showMessageDialog(this, "Stok tidak boleh negatif.");
                txtStock.requestFocus();
                return;
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Stok harus berupa bilangan bulat.");
            txtStock.requestFocus();
            return;
        }
        
        // Set data ke product
        if (product == null) {
            product = new Product();
        }
        
        product.setCode(code);
        product.setName(name);
        product.setCategory(category);
        product.setPrice(price);
        product.setStock(stock);
        product.setStatus(status);
        
        saved = true;
        dispose();
    }

    public boolean isSaved() {
        return saved;
    }

    public Product getProduct() {
        return product;
    }
}