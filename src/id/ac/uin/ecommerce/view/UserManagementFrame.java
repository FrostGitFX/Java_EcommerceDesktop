package id.ac.uin.ecommerce.view;

import id.ac.uin.ecommerce.dao.UserDAO;
import id.ac.uin.ecommerce.model.User;
import id.ac.uin.ecommerce.util.FormatUtil;
import javax.swing.*;
import javax.swing.table.AbstractTableModel;
import java.awt.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class UserManagementFrame extends JDialog {
    private final UserDAO userDAO = new UserDAO();
    private final JTable table;
    private final UserTableModel tableModel;
    private final JButton btnAdd = new JButton("Tambah User");
    private final JButton btnEdit = new JButton("Edit User");
    private final JButton btnResetPassword = new JButton("Reset Password");
    private final JButton btnToggleActive = new JButton("Aktif/Nonaktif");
    private final JButton btnDelete = new JButton("Hapus");
    private final JButton btnRefresh = new JButton("Refresh");
    private final JButton btnClose = new JButton("Tutup");
    private List<User> users = new ArrayList<>();

    public UserManagementFrame(Frame parent) {
        super(parent, "Manajemen User", true);
        setSize(1000, 500);
        setLocationRelativeTo(parent);
        
        tableModel = new UserTableModel();
        table = new JTable(tableModel);
        
        initUI();
        initEvents();
        loadData();
    }

    private void initUI() {
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Title
        JLabel lblTitle = new JLabel("Manajemen User Sistem");
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 18));
        
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.add(lblTitle, BorderLayout.WEST);

        // Info Panel
        JLabel lblInfo = new JLabel("Hanya ADMIN yang dapat mengakses halaman ini");
        lblInfo.setFont(new Font("Segoe UI", Font.ITALIC, 12));
        lblInfo.setForeground(Color.GRAY);
        topPanel.add(lblInfo, BorderLayout.SOUTH);

        // Table
        JScrollPane scrollPane = new JScrollPane(table);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        // Buttons
        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        bottomPanel.add(btnAdd);
        bottomPanel.add(btnEdit);
        bottomPanel.add(btnResetPassword);
        bottomPanel.add(btnToggleActive);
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
        btnResetPassword.addActionListener(e -> doResetPassword());
        btnToggleActive.addActionListener(e -> doToggleActive());
        btnDelete.addActionListener(e -> doDelete());
        btnRefresh.addActionListener(e -> loadData());
        btnClose.addActionListener(e -> dispose());
    }

    private void loadData() {
        users = userDAO.findAll();
        tableModel.setData(users);
    }

    private void doAdd() {
        UserFormDialog dlg = new UserFormDialog(this, null);
        dlg.setVisible(true);
        
        if (dlg.isSaved()) {
            try {
                boolean success = userDAO.insert(dlg.getUser());
                if (success) {
                    JOptionPane.showMessageDialog(this, 
                        "User berhasil ditambahkan!", 
                        "Sukses", 
                        JOptionPane.INFORMATION_MESSAGE);
                    loadData();
                } else {
                    JOptionPane.showMessageDialog(this, 
                        "Gagal menambahkan user.", 
                        "Error", 
                        JOptionPane.ERROR_MESSAGE);
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, 
                    "Error: " + ex.getMessage(), 
                    "Error", 
                    JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void doEdit() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, 
                "Pilih user yang akan diedit.", 
                "Peringatan", 
                JOptionPane.WARNING_MESSAGE);
            return;
        }

        User selected = users.get(row);
        UserFormDialog dlg = new UserFormDialog(this, selected);
        dlg.setVisible(true);

        if (dlg.isSaved()) {
            try {
                boolean success = userDAO.update(dlg.getUser());
                if (success) {
                    JOptionPane.showMessageDialog(this, 
                        "User berhasil diupdate!", 
                        "Sukses", 
                        JOptionPane.INFORMATION_MESSAGE);
                    loadData();
                } else {
                    JOptionPane.showMessageDialog(this, 
                        "Gagal mengupdate user.", 
                        "Error", 
                        JOptionPane.ERROR_MESSAGE);
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, 
                    "Error: " + ex.getMessage(), 
                    "Error", 
                    JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void doResetPassword() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, 
                "Pilih user yang akan direset passwordnya.", 
                "Peringatan", 
                JOptionPane.WARNING_MESSAGE);
            return;
        }

        User selected = users.get(row);
        
        String newPassword = JOptionPane.showInputDialog(this,
                "Masukkan password baru untuk " + selected.getUsername() + ":",
                "Reset Password",
                JOptionPane.QUESTION_MESSAGE);
        
        if (newPassword == null || newPassword.trim().isEmpty()) {
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this,
                "Yakin ingin reset password user: " + selected.getUsername() + "?",
                "Konfirmasi Reset Password",
                JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {
            try {
                boolean success = userDAO.resetPassword(selected.getId(), newPassword.trim());
                if (success) {
                    JOptionPane.showMessageDialog(this, 
                        "Password berhasil direset!", 
                        "Sukses", 
                        JOptionPane.INFORMATION_MESSAGE);
                } else {
                    JOptionPane.showMessageDialog(this, 
                        "Gagal reset password.", 
                        "Error", 
                        JOptionPane.ERROR_MESSAGE);
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, 
                    "Error: " + ex.getMessage(), 
                    "Error", 
                    JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void doToggleActive() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, 
                "Pilih user yang akan diubah statusnya.", 
                "Peringatan", 
                JOptionPane.WARNING_MESSAGE);
            return;
        }

        User selected = users.get(row);
        String action = selected.isActive() ? "menonaktifkan" : "mengaktifkan";
        
        int confirm = JOptionPane.showConfirmDialog(this,
                "Yakin ingin " + action + " user: " + selected.getUsername() + "?",
                "Konfirmasi",
                JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {
            try {
                boolean success = userDAO.toggleActive(selected.getId());
                if (success) {
                    JOptionPane.showMessageDialog(this, 
                        "Status user berhasil diubah!", 
                        "Sukses", 
                        JOptionPane.INFORMATION_MESSAGE);
                    loadData();
                } else {
                    JOptionPane.showMessageDialog(this, 
                        "Gagal mengubah status user.", 
                        "Error", 
                        JOptionPane.ERROR_MESSAGE);
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, 
                    "Error: " + ex.getMessage(), 
                    "Error", 
                    JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void doDelete() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, 
                "Pilih user yang akan dihapus.", 
                "Peringatan", 
                JOptionPane.WARNING_MESSAGE);
            return;
        }

        User selected = users.get(row);
        
        int confirm = JOptionPane.showConfirmDialog(this,
                "Yakin ingin menghapus user: " + selected.getUsername() + "?\n" +
                "User akan dinonaktifkan (soft delete).",
                "Konfirmasi Hapus",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE);

        if (confirm == JOptionPane.YES_OPTION) {
            try {
                boolean success = userDAO.delete(selected.getId());
                if (success) {
                    JOptionPane.showMessageDialog(this, 
                        "User berhasil dihapus (dinonaktifkan)!", 
                        "Sukses", 
                        JOptionPane.INFORMATION_MESSAGE);
                    loadData();
                } else {
                    JOptionPane.showMessageDialog(this, 
                        "Gagal menghapus user.", 
                        "Error", 
                        JOptionPane.ERROR_MESSAGE);
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, 
                    "Error: " + ex.getMessage(), 
                    "Error", 
                    JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    // Table Model
    private static class UserTableModel extends AbstractTableModel {
        private final String[] columns = {
            "ID", "Username", "Nama Lengkap", "Role", "Status", "Last Login", "Dibuat"
        };
        private List<User> data = new ArrayList<>();

        public void setData(List<User> users) {
            this.data = users != null ? users : new ArrayList<>();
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
            User u = data.get(rowIndex);
            return switch (columnIndex) {
                case 0 -> u.getId();
                case 1 -> u.getUsername();
                case 2 -> u.getFullName();
                case 3 -> u.getRole();
                case 4 -> u.isActive() ? "Aktif" : "Tidak Aktif";
                case 5 -> formatDateTime(u.getLastLogin());
                case 6 -> formatDateTime(u.getCreatedAt());
                default -> null;
            };
        }
        
        private String formatDateTime(LocalDateTime dt) {
            if (dt == null) return "-";
            return FormatUtil.formatDateTime(dt);
        }
    }

    // Form Dialog
    private static class UserFormDialog extends JDialog {
        private final JTextField txtUsername = new JTextField(20);
        private final JPasswordField txtPassword = new JPasswordField(20);
        private final JTextField txtFullName = new JTextField(30);
        private final JComboBox<String> cbRole = new JComboBox<>(new String[]{"ADMIN", "CASHIER", "STAFF"});
        private final JCheckBox chkActive = new JCheckBox("Aktif");
        private final JButton btnSave = new JButton("Simpan");
        private final JButton btnCancel = new JButton("Batal");
        
        private User user;
        private boolean saved = false;
        private boolean isEdit = false;

        public UserFormDialog(Dialog parent, User user) {
            super(parent, true);
            this.user = user;
            this.isEdit = (user != null);
            
            setTitle(isEdit ? "Edit User" : "Tambah User");
            setSize(500, 350);
            setLocationRelativeTo(parent);
            
            initUI();
            initEvents();
            loadData();
        }

        private void initUI() {
            JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
            mainPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

            // Form Panel
            JPanel formPanel = new JPanel(new GridBagLayout());
            GridBagConstraints gbc = new GridBagConstraints();
            gbc.insets = new Insets(5, 5, 5, 5);
            gbc.anchor = GridBagConstraints.WEST;
            gbc.fill = GridBagConstraints.HORIZONTAL;

            int row = 0;

            // Username
            gbc.gridx = 0;
            gbc.gridy = row;
            gbc.weightx = 0.3;
            formPanel.add(new JLabel("Username:"), gbc);
            gbc.gridx = 1;
            gbc.weightx = 0.7;
            formPanel.add(txtUsername, gbc);

            row++;

            // Password
            gbc.gridx = 0;
            gbc.gridy = row;
            gbc.weightx = 0.3;
            JLabel lblPassword = new JLabel("Password:");
            formPanel.add(lblPassword, gbc);
            gbc.gridx = 1;
            gbc.weightx = 0.7;
            formPanel.add(txtPassword, gbc);
            
            // Jika edit, password optional
            if (isEdit) {
                lblPassword.setText("Password: (kosongkan jika tidak diubah)");
            }

            row++;

            // Full Name
            gbc.gridx = 0;
            gbc.gridy = row;
            gbc.weightx = 0.3;
            formPanel.add(new JLabel("Nama Lengkap:"), gbc);
            gbc.gridx = 1;
            gbc.weightx = 0.7;
            formPanel.add(txtFullName, gbc);

            row++;

            // Role
            gbc.gridx = 0;
            gbc.gridy = row;
            gbc.weightx = 0.3;
            formPanel.add(new JLabel("Role:"), gbc);
            gbc.gridx = 1;
            gbc.weightx = 0.7;
            formPanel.add(cbRole, gbc);

            row++;

            // Active
            gbc.gridx = 0;
            gbc.gridy = row;
            gbc.gridwidth = 2;
            formPanel.add(chkActive, gbc);

            // Info Panel
            JPanel infoPanel = new JPanel(new BorderLayout());
            infoPanel.setBorder(BorderFactory.createTitledBorder("Informasi"));
            JTextArea txtInfo = new JTextArea(
                "• Username minimal 3 karakter, hanya huruf, angka, dan underscore\n" +
                "• Password minimal 6 karakter\n" +
                "• Nama lengkap minimal 3 karakter\n" +
                "• Role: ADMIN (full akses), CASHIER (kasir), STAFF (staf biasa)"
            );
            txtInfo.setEditable(false);
            txtInfo.setBackground(infoPanel.getBackground());
            txtInfo.setFont(new Font("Segoe UI", Font.PLAIN, 11));
            infoPanel.add(txtInfo, BorderLayout.CENTER);

            // Button Panel
            JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
            buttonPanel.add(btnSave);
            buttonPanel.add(btnCancel);

            mainPanel.add(formPanel, BorderLayout.NORTH);
            mainPanel.add(infoPanel, BorderLayout.CENTER);
            mainPanel.add(buttonPanel, BorderLayout.SOUTH);

            setContentPane(mainPanel);
        }

        private void initEvents() {
            btnSave.addActionListener(e -> onSave());
            btnCancel.addActionListener(e -> dispose());
        }

        private void loadData() {
            if (user != null) {
                txtUsername.setText(user.getUsername());
                txtFullName.setText(user.getFullName());
                cbRole.setSelectedItem(user.getRole());
                chkActive.setSelected(user.isActive());
                // Password kosong saat edit
                txtPassword.setText("");
            } else {
                chkActive.setSelected(true); // default aktif
            }
        }

        private void onSave() {
            String username = txtUsername.getText().trim();
            String password = new String(txtPassword.getPassword()).trim();
            String fullName = txtFullName.getText().trim();
            String role = (String) cbRole.getSelectedItem();
            boolean active = chkActive.isSelected();

            // Buat atau update user
            if (user == null) {
                user = new User();
            }
            
            user.setUsername(username);
            user.setFullName(fullName);
            user.setRole(role);
            user.setActive(active);
            
            // Set password
            if (!isEdit) {
                // Mode tambah: password wajib
                if (password.isEmpty()) {
                    JOptionPane.showMessageDialog(this, 
                        "Password tidak boleh kosong.", 
                        "Validasi", 
                        JOptionPane.WARNING_MESSAGE);
                    txtPassword.requestFocus();
                    return;
                }
                user.setPassword(password);
            } else {
                // Mode edit: password optional
                if (!password.isEmpty()) {
                    user.setPassword(password);
                }
            }

            // Validasi
            try {
                user.validateUsername();
                user.validateFullName();
                user.validateRole();
                
                if (!isEdit || !password.isEmpty()) {
                    user.validatePassword();
                }
                
                saved = true;
                dispose();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, 
                    "Error validasi: " + ex.getMessage(), 
                    "Validasi", 
                    JOptionPane.WARNING_MESSAGE);
            }
        }

        public boolean isSaved() {
            return saved;
        }

        public User getUser() {
            return user;
        }
    }
}