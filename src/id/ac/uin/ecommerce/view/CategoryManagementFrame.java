package id.ac.uin.ecommerce.view;

import id.ac.uin.ecommerce.dao.CategoryDAO;
import id.ac.uin.ecommerce.model.Category;
import id.ac.uin.ecommerce.model.User;
import id.ac.uin.ecommerce.service.AuditLogService;
import javax.swing.*;
import javax.swing.table.AbstractTableModel;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class CategoryManagementFrame extends JDialog {
    private final CategoryDAO categoryDAO = new CategoryDAO();
    private final AuditLogService auditService = new AuditLogService();
    private final User currentUser;
    private final JTable table;
    private final CategoryTableModel tableModel;
    private final JButton btnAdd = new JButton("Tambah");
    private final JButton btnEdit = new JButton("Edit");
    private final JButton btnDelete = new JButton("Hapus");
    private final JButton btnRefresh = new JButton("Refresh");
    private final JButton btnClose = new JButton("Tutup");
    private List<Category> categories = new ArrayList<>();

    public CategoryManagementFrame(Frame parent, User user) {
        super(parent, "Manajemen Kategori Produk", true);
        this.currentUser = user;
        setSize(700, 400);
        setLocationRelativeTo(parent);
        
        tableModel = new CategoryTableModel();
        table = new JTable(tableModel);
        
        initUI();
        initEvents();
        loadData();
    }

    private void initUI() {
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JLabel lblTitle = new JLabel("Daftar Kategori Produk");
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 16));
        
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.add(lblTitle, BorderLayout.WEST);

        JScrollPane scrollPane = new JScrollPane(table);

        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        bottomPanel.add(btnAdd);
        bottomPanel.add(btnEdit);
        bottomPanel.add(btnDelete);
        bottomPanel.add(btnRefresh);
        bottomPanel.add(btnClose);

        mainPanel.add(topPanel, BorderLayout.NORTH);
        mainPanel.add(scrollPane, BorderLayout.CENTER);
        mainPanel.add(bottomPanel, BorderLayout.SOUTH);

        setContentPane(mainPanel);
    }

    private void initEvents() {
        btnAdd.addActionListener(e -> doAdd());
        btnEdit.addActionListener(e -> doEdit());
        btnDelete.addActionListener(e -> doDelete());
        btnRefresh.addActionListener(e -> loadData());
        btnClose.addActionListener(e -> dispose());
    }

    private void loadData() {
        categories = categoryDAO.findAll();
        tableModel.setData(categories);
    }

    private void doAdd() {
        CategoryFormDialog dlg = new CategoryFormDialog(this, null);
        dlg.setVisible(true);
        
        if (dlg.isSaved()) {
            Category newCategory = dlg.getCategory();
            boolean success = categoryDAO.insert(newCategory);
            if (success) {
                auditService.logInsert(currentUser, "categories", newCategory.getId(), 
                    newCategory, "Tambah kategori: " + newCategory.getName());
                JOptionPane.showMessageDialog(this, "Kategori berhasil ditambahkan.");
                loadData();
            } else {
                JOptionPane.showMessageDialog(this, "Gagal menambahkan kategori.", 
                    "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void doEdit() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Pilih kategori terlebih dahulu.");
            return;
        }

        Category selected = categories.get(row);
        Category oldCategory = categoryDAO.findById(selected.getId());
        
        CategoryFormDialog dlg = new CategoryFormDialog(this, selected);
        dlg.setVisible(true);

        if (dlg.isSaved()) {
            Category updatedCategory = dlg.getCategory();
            boolean success = categoryDAO.update(updatedCategory);
            if (success) {
                auditService.logUpdate(currentUser, "categories", updatedCategory.getId(), 
                    oldCategory, updatedCategory, "Update kategori: " + updatedCategory.getName());
                JOptionPane.showMessageDialog(this, "Kategori berhasil diupdate.");
                loadData();
            } else {
                JOptionPane.showMessageDialog(this, "Gagal mengupdate kategori.", 
                    "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void doDelete() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Pilih kategori yang akan dihapus.");
            return;
        }

        Category selected = categories.get(row);
        int confirm = JOptionPane.showConfirmDialog(this,
                "Yakin ingin menghapus kategori: " + selected.getName() + "?\n" +
                "Perhatian: Produk dengan kategori ini mungkin akan terpengaruh.",
                "Konfirmasi Hapus",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE);

        if (confirm == JOptionPane.YES_OPTION) {
            boolean success = categoryDAO.delete(selected.getId());
            if (success) {
                auditService.logDelete(currentUser, "categories", selected.getId(), 
                    selected, "Hapus kategori: " + selected.getName());
                JOptionPane.showMessageDialog(this, "Kategori berhasil dihapus.");
                loadData();
            } else {
                JOptionPane.showMessageDialog(this, 
                    "Gagal menghapus kategori.\nKategori mungkin masih digunakan oleh produk.", 
                    "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private static class CategoryTableModel extends AbstractTableModel {
        private final String[] columns = {"ID", "Nama Kategori", "Deskripsi", "Status"};
        private List<Category> data = new ArrayList<>();

        public void setData(List<Category> categories) {
            this.data = categories != null ? categories : new ArrayList<>();
            fireTableDataChanged();
        }

        @Override
        public int getRowCount() {
            return data.size();
        }

        @Override
        public int getColumnCount() {
            return columns.length;
        }

        @Override
        public String getColumnName(int column) {
            return columns[column];
        }

        @Override
        public Object getValueAt(int rowIndex, int columnIndex) {
            Category c = data.get(rowIndex);
            return switch (columnIndex) {
                case 0 -> c.getId();
                case 1 -> c.getName();
                case 2 -> c.getDescription();
                case 3 -> c.isActive() ? "Aktif" : "Tidak Aktif";
                default -> null;
            };
        }
    }

    private static class CategoryFormDialog extends JDialog {
        private final JTextField txtName = new JTextField(25);
        private final JTextArea txtDescription = new JTextArea(4, 25);
        private final JCheckBox chkActive = new JCheckBox("Aktif");
        private final JButton btnSave = new JButton("Simpan");
        private final JButton btnCancel = new JButton("Batal");
        
        private Category category;
        private boolean saved = false;

        public CategoryFormDialog(Dialog parent, Category category) {
            super(parent, true);
            this.category = category;
            
            setTitle(category == null ? "Tambah Kategori" : "Edit Kategori");
            setSize(450, 300);
            setLocationRelativeTo(parent);
            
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

            int row = 0;

            gbc.gridx = 0;
            gbc.gridy = row;
            formPanel.add(new JLabel("Nama Kategori:"), gbc);
            gbc.gridx = 1;
            formPanel.add(txtName, gbc);

            row++;

            gbc.gridx = 0;
            gbc.gridy = row;
            gbc.anchor = GridBagConstraints.NORTHWEST;
            formPanel.add(new JLabel("Deskripsi:"), gbc);
            gbc.gridx = 1;
            JScrollPane scrollDesc = new JScrollPane(txtDescription);
            formPanel.add(scrollDesc, gbc);

            row++;

            gbc.gridx = 0;
            gbc.gridy = row;
            gbc.gridwidth = 2;
            gbc.anchor = GridBagConstraints.WEST;
            formPanel.add(chkActive, gbc);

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
            if (category != null) {
                txtName.setText(category.getName());
                txtDescription.setText(category.getDescription());
                chkActive.setSelected(category.isActive());
            } else {
                chkActive.setSelected(true);
            }
        }

        private void onSave() {
            String name = txtName.getText().trim();
            String description = txtDescription.getText().trim();
            boolean active = chkActive.isSelected();

            if (name.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Nama kategori tidak boleh kosong.");
                txtName.requestFocus();
                return;
            }

            if (category == null) {
                category = new Category();
            }
            
            category.setName(name);
            category.setDescription(description);
            category.setActive(active);

            saved = true;
            dispose();
        }

        public boolean isSaved() {
            return saved;
        }

        public Category getCategory() {
            return category;
        }
    }
}