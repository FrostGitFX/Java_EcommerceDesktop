package id.ac.uin.ecommerce.view;

import id.ac.uin.ecommerce.model.User;
import id.ac.uin.ecommerce.service.AuthService;
import javax.swing.*;
import java.awt.*;

public class LoginFrame extends JFrame {
    // Warna tema toko modern
    private static final Color PRIMARY_COLOR = new Color(41, 128, 185);
    private static final Color SECONDARY_COLOR = new Color(52, 152, 219);
    private static final Color ACCENT_COLOR = new Color(46, 204, 113);
    private static final Color BACKGROUND_COLOR = new Color(236, 240, 241);
    private static final Color CARD_COLOR = Color.WHITE;
    
    private final JTextField txtUsername = new JTextField(20);
    private final JPasswordField txtPassword = new JPasswordField(20);
    private final JButton btnLogin = new JButton("LOGIN");
    private final JButton btnCancel = new JButton("KELUAR");
    private final AuthService authService = new AuthService();

    public LoginFrame() {
        setTitle("Login - ImpianSaja Store");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(500, 600);
        setLocationRelativeTo(null);
        setResizable(false);
        getContentPane().setBackground(BACKGROUND_COLOR);
        initUI();
        initEvents();
    }

    private void initUI() {
        setLayout(new BorderLayout());

        // ===== HEADER PANEL =====
        JPanel headerPanel = new JPanel();
        headerPanel.setBackground(PRIMARY_COLOR);
        headerPanel.setPreferredSize(new Dimension(0, 180));
        headerPanel.setLayout(new GridBagLayout());

        JPanel headerContent = new JPanel(new GridLayout(3, 1, 0, 10));
        headerContent.setBackground(PRIMARY_COLOR);

        JLabel lblTitle = new JLabel("IMPIANSAJA - STORE", SwingConstants.CENTER);
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 24));
        lblTitle.setForeground(Color.WHITE);

        JLabel lblSubtitle = new JLabel("Sistem Manajemen Toko", SwingConstants.CENTER);
        lblSubtitle.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        lblSubtitle.setForeground(new Color(236, 240, 241));

        headerContent.add(lblTitle);
        headerContent.add(lblSubtitle);

        headerPanel.add(headerContent);

        // ===== LOGIN FORM PANEL =====
        JPanel formPanel = new JPanel();
        formPanel.setBackground(BACKGROUND_COLOR);
        formPanel.setBorder(BorderFactory.createEmptyBorder(30, 40, 30, 40));
        formPanel.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 0, 10, 0);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Card Panel
        JPanel cardPanel = new JPanel();
        cardPanel.setBackground(CARD_COLOR);
        cardPanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(189, 195, 199), 1),
            BorderFactory.createEmptyBorder(30, 30, 30, 30)
        ));
        cardPanel.setLayout(new GridBagLayout());
        GridBagConstraints cardGbc = new GridBagConstraints();
        cardGbc.insets = new Insets(10, 0, 10, 0);
        cardGbc.fill = GridBagConstraints.HORIZONTAL;
        cardGbc.gridx = 0;

        // Login Header
        cardGbc.gridy = 0;
        JLabel lblLoginHeader = new JLabel("SILAKAN LOGIN", SwingConstants.CENTER);
        lblLoginHeader.setFont(new Font("Segoe UI", Font.BOLD, 18));
        lblLoginHeader.setForeground(PRIMARY_COLOR);
        cardPanel.add(lblLoginHeader, cardGbc);

        // Username Label
        cardGbc.gridy = 1;
        cardGbc.anchor = GridBagConstraints.WEST;
        JLabel lblUsername = new JLabel("Username:");
        lblUsername.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblUsername.setForeground(new Color(52, 73, 94));
        cardPanel.add(lblUsername, cardGbc);

        // Username Field
        cardGbc.gridy = 2;
        styleTextField(txtUsername);
        cardPanel.add(txtUsername, cardGbc);

        // Password Label
        cardGbc.gridy = 3;
        JLabel lblPassword = new JLabel("Password:");
        lblPassword.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblPassword.setForeground(new Color(52, 73, 94));
        cardPanel.add(lblPassword, cardGbc);

        // Password Field
        cardGbc.gridy = 4;
        styleTextField(txtPassword);
        cardPanel.add(txtPassword, cardGbc);

        // Button Panel
        cardGbc.gridy = 5;
        cardGbc.insets = new Insets(20, 0, 0, 0);
        JPanel buttonPanel = new JPanel(new GridLayout(1, 2, 10, 0));
        buttonPanel.setBackground(CARD_COLOR);

        styleButton(btnLogin, ACCENT_COLOR, true);
        styleButton(btnCancel, new Color(231, 76, 60), false);

        buttonPanel.add(btnLogin);
        buttonPanel.add(btnCancel);
        cardPanel.add(buttonPanel, cardGbc);

        gbc.gridx = 0;
        gbc.gridy = 0;
        formPanel.add(cardPanel, gbc);

        // ===== FOOTER =====
        JPanel footerPanel = new JPanel();
        footerPanel.setBackground(BACKGROUND_COLOR);
        footerPanel.setBorder(BorderFactory.createEmptyBorder(5, 0, 10, 0));

        JLabel lblFooter = new JLabel("© 2025 IMPIANSAJA - STORE v1.0.0", SwingConstants.CENTER);
        lblFooter.setFont(new Font("Segoe UI", Font.ITALIC, 11));
        lblFooter.setForeground(new Color(127, 140, 141));
        footerPanel.add(lblFooter);

        // ===== ASSEMBLY =====
        add(headerPanel, BorderLayout.NORTH);
        add(formPanel, BorderLayout.CENTER);
        
        JPanel bottomPanel = new JPanel(new BorderLayout());
        bottomPanel.setBackground(BACKGROUND_COLOR);
        bottomPanel.add(footerPanel, BorderLayout.SOUTH);
        add(bottomPanel, BorderLayout.SOUTH);
    }

    private void styleTextField(JTextField field) {
        field.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        field.setPreferredSize(new Dimension(0, 40));
        field.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(189, 195, 199), 2),
            BorderFactory.createEmptyBorder(5, 15, 5, 15)
        ));
        
        // Focus effect
        field.addFocusListener(new java.awt.event.FocusAdapter() {
            public void focusGained(java.awt.event.FocusEvent evt) {
                field.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(PRIMARY_COLOR, 2),
                    BorderFactory.createEmptyBorder(5, 15, 5, 15)
                ));
            }
            public void focusLost(java.awt.event.FocusEvent evt) {
                field.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(new Color(189, 195, 199), 2),
                    BorderFactory.createEmptyBorder(5, 15, 5, 15)
                ));
            }
        });
    }

    private void styleButton(JButton btn, Color bgColor, boolean isPrimary) {
        btn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btn.setBackground(bgColor);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setPreferredSize(new Dimension(0, 45));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        // Hover effect
        btn.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                btn.setBackground(bgColor.brighter());
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                btn.setBackground(bgColor);
            }
        });
    }

    private void initEvents() {
        btnLogin.addActionListener(e -> doLogin());
        btnCancel.addActionListener(e -> {
            int confirm = JOptionPane.showConfirmDialog(
                this,
                "Yakin ingin keluar?",
                "Konfirmasi",
                JOptionPane.YES_NO_OPTION
            );
            if (confirm == JOptionPane.YES_OPTION) {
                System.exit(0);
            }
        });
        
        getRootPane().setDefaultButton(btnLogin);
    }

    private void doLogin() {
        String username = txtUsername.getText().trim();
        String password = new String(txtPassword.getPassword());
        
        if (username.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this, 
                "Username dan password tidak boleh kosong.", 
                "⚠️ Validasi",
                JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        // Show loading
        btnLogin.setEnabled(false);
        btnLogin.setText("⏳ Memproses...");
        
        // Simulate processing (in real app, this would be async)
        SwingUtilities.invokeLater(() -> {
            User user = authService.login(username, password);
            
            btnLogin.setEnabled(true);
            btnLogin.setText("🔐 LOGIN");
            
            if (user == null) {
                JOptionPane.showMessageDialog(this, 
                    "Username atau password salah.\nSilakan coba lagi.", 
                    "❌ Login Gagal",
                    JOptionPane.ERROR_MESSAGE);
                txtPassword.setText("");
                txtPassword.requestFocus();
                return;
            }
            
            JOptionPane.showMessageDialog(this, 
                "Selamat datang, " + user.getFullName() + "!\n" +
                "Role: " + user.getRole(), 
                "✅ Login Berhasil",
                JOptionPane.INFORMATION_MESSAGE);
            
            MainFrame main = new MainFrame(user);
            main.setVisible(true);
            dispose();
        });
    }
}