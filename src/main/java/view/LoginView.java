package view;

import dao.TaiKhoanDAO;
import helper.UIHelper;
import java.awt.*;
import java.awt.event.*;
import javax.swing.*;
import model.TaiKhoan;

public class LoginView extends JFrame {
    private JTextField txtUsername;
    private JPasswordField txtPassword;
    private JButton btnLogin;
    private TaiKhoanDAO taiKhoanDAO;

    public LoginView() {
        taiKhoanDAO = new TaiKhoanDAO();
        initComponents();
    }

    private void initComponents() {
        setTitle("ĐĂNG NHẬP HỆ THỐNG");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(450, 350);
        setLocationRelativeTo(null);
        setResizable(false);
        getContentPane().setBackground(UIHelper.BG_COLOR);

        JPanel card = UIHelper.createCardPanel(" CHÀO MỪNG QUAY LẠI ");
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(10, 10, 10, 10);

        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2;
        JLabel lblTitle = new JLabel("HỆ THỐNG QUẢN LÝ", JLabel.CENTER);
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 22));
        lblTitle.setForeground(UIHelper.PRIMARY_COLOR);
        panel.add(lblTitle, gbc);

        gbc.gridwidth = 1;
        gbc.gridy = 1; gbc.gridx = 0;
        JLabel lblUser = new JLabel("Tên đăng nhập:");
        lblUser.setFont(new Font("Segoe UI", Font.BOLD, 12));
        panel.add(lblUser, gbc);
        
        txtUsername = new JTextField(18);
        UIHelper.setupIconTextField(txtUsername, "👤", "Username...");
        gbc.gridy = 2;
        panel.add(txtUsername, gbc);

        gbc.gridy = 3;
        JLabel lblPass = new JLabel("Mật khẩu:");
        lblPass.setFont(new Font("Segoe UI", Font.BOLD, 12));
        panel.add(lblPass, gbc);

        txtPassword = new JPasswordField(18);
        UIHelper.setupIconTextField(txtPassword, "🔑", "Password...");
        gbc.gridy = 4;
        panel.add(txtPassword, gbc);

        btnLogin = UIHelper.createButton("ĐĂNG NHẬP", "🚀", UIHelper.PRIMARY_COLOR);
        btnLogin.setFont(new Font("Segoe UI", Font.BOLD, 16));
        gbc.gridy = 5; gbc.gridwidth = 2;
        gbc.insets = new Insets(25, 10, 10, 10);
        panel.add(btnLogin, gbc);

        card.add(panel, BorderLayout.CENTER);
        add(card);

        // Event
        btnLogin.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                handleLogin();
            }
        });

        // Enter key to login
        txtPassword.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if(e.getKeyCode() == KeyEvent.VK_ENTER) {
                    handleLogin();
                }
            }
        });
    }

    private void handleLogin() {
        String user = txtUsername.getText().trim();
        String pass = new String(txtPassword.getPassword());

        if (user.isEmpty() || pass.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Vui long nhap day du thong tin!");
            return;
        }

        TaiKhoan tk = taiKhoanDAO.checkLogin(user, pass);
        if (tk != null) {
            // Dang nhap thanh cong
            this.dispose();
            new MainView(tk).setVisible(true);
        } else {
            JOptionPane.showMessageDialog(this, "Sai ten dang nhap hoac mat khau!", "Loi", JOptionPane.ERROR_MESSAGE);
        }
    }
}
