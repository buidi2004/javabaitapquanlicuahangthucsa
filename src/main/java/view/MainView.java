package view;

import java.awt.*;
import javax.swing.*;
import model.TaiKhoan;

public class MainView extends JFrame {
    private TaiKhoan currentUser;
    private JTabbedPane tabbedPane;

    private int lastSelectedIndex = 0;
    private BanHangPanel banHangPanel;

    public MainView(TaiKhoan user) {
        this.currentUser = user;
        initComponents();
    }

    private void initComponents() {
        setTitle("HỆ THỐNG QUẢN LÝ VẬT TƯ NÔNG NGHIỆP - [ " + currentUser.getTenDangNhap().toUpperCase() + " ]");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1200, 800);
        setLocationRelativeTo(null);

        // Menu Bar Gen 2
        JMenuBar mb = new JMenuBar();
        mb.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));
        
        JMenu mSystem = new JMenu(" HỆ THỐNG ");
        mSystem.setIcon(new ImageIcon(new ImageIcon(getClass().getResource("/icons/notification.png")).getImage().getScaledInstance(16, 16, Image.SCALE_SMOOTH)));
        mSystem.setFont(new Font("Segoe UI", Font.BOLD, 12));

        JMenuItem miLogout = new JMenuItem(" Đăng xuất ");
        miLogout.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        miLogout.setIcon(new ImageIcon(new ImageIcon(getClass().getResource("/icons/ic_customers.png")).getImage().getScaledInstance(16, 16, Image.SCALE_SMOOTH)));

        JMenuItem miExit = new JMenuItem(" Thoát chương trình ");
        miExit.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        
        mSystem.add(miLogout);
        mSystem.addSeparator();
        mSystem.add(miExit);
        mb.add(mSystem);
        setJMenuBar(mb);

        tabbedPane = new JTabbedPane();
        tabbedPane.putClientProperty("JTabbedPane.tabHeight", 50); // Increased height for image icons
        tabbedPane.setFont(new Font("Segoe UI", Font.BOLD, 13));
        
        // Helper to load and scale icons
        java.util.function.Function<String, ImageIcon> loadIcon = (path) -> {
            try {
                ImageIcon original = new ImageIcon(getClass().getResource("/icons/" + path));
                Image scaled = original.getImage().getScaledInstance(24, 24, Image.SCALE_SMOOTH);
                return new ImageIcon(scaled);
            } catch (Exception e) { return null; }
        };

        ImageIcon iconSP = loadIcon.apply("ic_products.png");
        ImageIcon iconKH = loadIcon.apply("ic_customers.png");
        ImageIcon iconNCC = loadIcon.apply("ic_suppliers.png"); 
        ImageIcon iconBH = loadIcon.apply("ic_sales.png");
        ImageIcon iconTK = loadIcon.apply("ic_stats.png");

        // Add Modules as Tabs with Icons
        tabbedPane.addTab(" SẢN PHẨM",     iconSP,  new SanPhamPanel(), "Quản lý kho hàng & vật tư");
        tabbedPane.addTab(" KHÁCH HÀNG",   iconKH,  new KhachHangPanel(), "Danh sách khách hàng");
        tabbedPane.addTab(" NHÀ CUNG CẤP", iconNCC, new NhaCungCapPanel(), "Đối tác cung ứng");
        banHangPanel = new BanHangPanel(currentUser.getTenDangNhap());
        tabbedPane.addTab(" BÁN HÀNG",     iconBH,  banHangPanel, "Giao diện quầy thu ngân");

        // Authorization: Chi Admin duoc xem Thong Ke
        if (currentUser.getVaiTro().equals("Admin")) {
            ThongKePanel thongKePanel = new ThongKePanel();
            tabbedPane.addTab(" THỐNG KÊ", iconTK, thongKePanel, "Xem báo cáo doanh số");
            
            // Auto reload statistics when selecting the tab
            tabbedPane.addChangeListener(e -> {
                if (tabbedPane.getSelectedComponent() == thongKePanel) {
                    thongKePanel.loadData();
                }
            });
        }

        add(tabbedPane, BorderLayout.CENTER);

        // NAVIGATION GUARD & DRAFT LOGIC
        tabbedPane.addChangeListener(e -> {
            int currentIndex = tabbedPane.getSelectedIndex();
            if (lastSelectedIndex == 3 && currentIndex != 3) { // Leaving Sales Tab
                if (banHangPanel.hasItems()) {
                    String[] options = {"Lưu nháp", "Hủy bỏ", "Ở lại"};
                    int choice = JOptionPane.showOptionDialog(this, 
                        "Giỏ hàng đang có sản phẩm. Bạn muốn làm gì?", 
                        "Thông báo rời trang", 
                        JOptionPane.YES_NO_CANCEL_OPTION, 
                        JOptionPane.QUESTION_MESSAGE, 
                        null, options, options[0]);

                    if (choice == 0) { // Lưu nháp
                        BanHangPanel.saveGlobalDraft(banHangPanel.getCartData());
                        banHangPanel.clearCart();
                        lastSelectedIndex = currentIndex;
                    } else if (choice == 1) { // Hủy bỏ
                        banHangPanel.clearCart();
                        lastSelectedIndex = currentIndex;
                    } else { // Ở lại
                        SwingUtilities.invokeLater(() -> tabbedPane.setSelectedIndex(3));
                    }
                } else {
                    lastSelectedIndex = currentIndex;
                }
            } else {
                lastSelectedIndex = currentIndex;
            }
        });


        // Status bar Gen 2
        JPanel statusPanel = new JPanel(new GridLayout(1, 2));
        statusPanel.setBackground(helper.UIHelper.BG_COLOR);
        statusPanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(1, 0, 0, 0, helper.UIHelper.BORDER_COLOR),
            BorderFactory.createEmptyBorder(8, 15, 8, 15)
        ));
        
        JLabel lblUser = new JLabel(" 👤 Đang đăng nhập: " + currentUser.getTenDangNhap());
        lblUser.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblUser.setForeground(new Color(100, 110, 130));
        
        JLabel lblRole = new JLabel(" 🔑 Vai trò: " + currentUser.getVaiTro() + " ", JLabel.RIGHT);
        lblRole.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblRole.setForeground(helper.UIHelper.PRIMARY_COLOR);
        
        statusPanel.add(lblUser);
        statusPanel.add(lblRole);
        add(statusPanel, BorderLayout.SOUTH);

        // Events
        miLogout.addActionListener(e -> {
            this.dispose();
            new LoginView().setVisible(true);
        });

        miExit.addActionListener(e -> System.exit(0));
    }
}
