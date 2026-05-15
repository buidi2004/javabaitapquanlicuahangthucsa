package view;

import dao.HoaDonDAO;
import dao.SanPhamDAO;
import helper.FormatHelper;
import helper.UIHelper;
import java.awt.*;
import java.awt.dnd.*;
import java.awt.datatransfer.*;
import java.awt.event.*;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import model.ChiTietHoaDon;
import model.HoaDon;
import model.SanPham;

public class BanHangPanel extends JPanel {
    private SanPhamDAO sanPhamDAO;
    private HoaDonDAO hoaDonDAO;
    private List<ChiTietHoaDon> cart;
    private double totalAmount = 0;

    private JTextField txtSearch, txtMaHD, txtMaKH, txtNguoiLap, txtTienKhachDua;
    private JLabel lblTotal, lblTienThua, lblError;
    private JTable productTable, cartTable;
    private DefaultTableModel productModel, cartModel;
    private JButton btnAddToCart, btnRemoveFromCart, btnPay, btnRestoreDraft;
    private static List<ChiTietHoaDon> globalDraftCart = null;

    public BanHangPanel(String username) {
        sanPhamDAO = new SanPhamDAO();
        hoaDonDAO = new HoaDonDAO();
        cart = new ArrayList<>();
        initComponents(username);
        loadProducts();
    }

    private void initComponents(String username) {
        setLayout(new BorderLayout(15, 15));
        setBackground(UIHelper.BG_COLOR);
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        // West: Product Selection Card
        ImageIcon iconSP = new ImageIcon(getClass().getResource("/icons/ic_products.png"));
        iconSP = new ImageIcon(iconSP.getImage().getScaledInstance(20, 20, Image.SCALE_SMOOTH));
        JPanel westCard = UIHelper.createCardPanel(" CHỌN SẢN PHẨM ", iconSP);
        westCard.setPreferredSize(new Dimension(500, 0));

        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        searchPanel.setOpaque(false);
        txtSearch = new JTextField(18);
        UIHelper.setupIconTextField(txtSearch, "🔍", "Tìm sản phẩm...");
        searchPanel.add(txtSearch);
        westCard.add(searchPanel, BorderLayout.NORTH);

        productModel = new DefaultTableModel(new Object[]{"Mã SP", "Tên SP", "Giá Bán", "Tồn Kho"}, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        productTable = new JTable(productModel);
        UIHelper.styleTable(productTable);
        UIHelper.rightAlignColumns(productTable, 2, 3);
        productTable.getColumnModel().getColumn(1).setPreferredWidth(200);
        westCard.add(new JScrollPane(productTable), BorderLayout.CENTER);

        btnAddToCart = UIHelper.createButton("THÊM VÀO ĐƠN >>", "🛒", UIHelper.PRIMARY_COLOR);
        btnAddToCart.setFont(new Font("Segoe UI", Font.BOLD, 15));
        westCard.add(btnAddToCart, BorderLayout.SOUTH);

        add(westCard, BorderLayout.WEST);

        // Center: Cart Card
        ImageIcon iconBH = new ImageIcon(getClass().getResource("/icons/ic_sales.png"));
        iconBH = new ImageIcon(iconBH.getImage().getScaledInstance(20, 20, Image.SCALE_SMOOTH));
        JPanel centerCard = UIHelper.createCardPanel(" GIỎ HÀNG ", iconBH);
        
        cartModel = new DefaultTableModel(new Object[]{"Mã SP", "Tên SP", "Số Lượng", "Đơn Giá", "Thành Tiền"}, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        cartTable = new JTable(cartModel);
        UIHelper.styleTable(cartTable);
        UIHelper.rightAlignColumns(cartTable, 2, 3, 4);
        JScrollPane scrollCart = new JScrollPane(cartTable);
        UIHelper.styleScrollPane(scrollCart);
        centerCard.add(scrollCart, BorderLayout.CENTER);

        // Payment info in a column at the bottom or right
        JPanel rightPanel = new JPanel(new BorderLayout(15, 15));
        rightPanel.setOpaque(false);
        rightPanel.setPreferredSize(new Dimension(450, 0));

        // Info Card
        JPanel infoCard = UIHelper.createCardPanel(" THÔNG TIN HÓA ĐƠN ", iconBH);
        JPanel infoContent = new JPanel(new GridBagLayout());
        infoContent.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(5, 5, 5, 5);

        gbc.gridx = 0; gbc.gridy = 0; 
        gbc.insets = new Insets(10, 5, 1, 5);
        infoContent.add(UIHelper.createFormLabel("Mã HĐ:"), gbc);
        txtMaHD = new JTextField(15);
        txtMaHD.setEditable(false);
        txtMaHD.setText(generateMaHD());
        UIHelper.setupIconTextField(txtMaHD, "🆔", "HD...");
        gbc.gridx = 1; gbc.insets = new Insets(1, 5, 8, 5);
        infoContent.add(txtMaHD, gbc);

        gbc.gridx = 0; gbc.gridy = 1; 
        gbc.insets = new Insets(10, 5, 1, 5);
        infoContent.add(UIHelper.createFormLabel("Mã KH:"), gbc);
        txtMaKH = new JTextField(10); 
        UIHelper.setupIconTextField(txtMaKH, "👤", "KH...");
        gbc.gridx = 1; gbc.insets = new Insets(1, 5, 8, 5);
        infoContent.add(txtMaKH, gbc);

        gbc.gridx = 0; gbc.gridy = 2; 
        gbc.insets = new Insets(10, 5, 1, 5);
        infoContent.add(UIHelper.createFormLabel("Người lập:"), gbc);
        txtNguoiLap = new JTextField(username); txtNguoiLap.setEditable(false);
        UIHelper.setupIconTextField(txtNguoiLap, "✍️", "");
        gbc.gridx = 1; gbc.insets = new Insets(1, 5, 8, 5);
        infoContent.add(txtNguoiLap, gbc);

        infoCard.add(infoContent, BorderLayout.CENTER);
        rightPanel.add(infoCard, BorderLayout.NORTH);

        // Checkout Card
        JPanel payCard = UIHelper.createCardPanel(" THANH TOÁN ", iconBH);
        JPanel payContent = new JPanel(new GridBagLayout());
        payContent.setOpaque(false);
        gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(8, 5, 8, 5);

        gbc.gridx = 0; gbc.gridy = 0; 
        gbc.insets = new Insets(10, 5, 1, 5);
        payContent.add(UIHelper.createFormLabel("Khách đưa:"), gbc);
        txtTienKhachDua = new JTextField(10);
        UIHelper.setupIconTextField(txtTienKhachDua, "💵", "0");
        txtTienKhachDua.setFont(new Font("Segoe UI", Font.BOLD, 15));
        gbc.gridx = 1; gbc.insets = new Insets(1, 5, 8, 5);
        payContent.add(txtTienKhachDua, gbc);

        gbc.gridx = 0; gbc.gridy = 1; 
        gbc.insets = new Insets(10, 5, 1, 5);
        payContent.add(UIHelper.createFormLabel("Tiền thừa:"), gbc);
        lblTienThua = new JLabel("0 VNĐ");
        lblTienThua.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lblTienThua.setForeground(new Color(40, 167, 69));
        gbc.gridx = 1; gbc.insets = new Insets(1, 5, 8, 5);
        payContent.add(lblTienThua, gbc);

        lblTotal = new JLabel("TỔNG TIỀN: 0 VNĐ");
        lblTotal.setFont(new Font("Segoe UI", Font.BOLD, 24));
        lblTotal.setForeground(UIHelper.PRIMARY_COLOR);
        lblTotal.setHorizontalAlignment(SwingConstants.CENTER);
        gbc.gridx = 0; gbc.gridy = 2; gbc.gridwidth = 2;
        gbc.insets = new Insets(20, 5, 20, 5);
        payContent.add(lblTotal, gbc);

        btnPay = UIHelper.createButton("HOÀN TẤT & IN BILL", "🏦", new Color(40, 167, 69));
        btnPay.setFont(new Font("Segoe UI", Font.BOLD, 18));
        gbc.gridy = 3; payContent.add(btnPay, gbc);

        btnRestoreDraft = UIHelper.createButton("KHÔI PHỤC BẢN NHÁP", "📋", new Color(108, 117, 125));
        btnRestoreDraft.setVisible(globalDraftCart != null);
        gbc.gridy = 4; payContent.add(btnRestoreDraft, gbc);

        btnRemoveFromCart = UIHelper.createButton("LOẠI BỎ SẢN PHẨM", "❌", new Color(220, 53, 69));
        gbc.gridy = 5; gbc.insets = new Insets(10, 5, 5, 5);
        payContent.add(btnRemoveFromCart, gbc);

        lblError = UIHelper.errorLabel();
        gbc.gridy = 6; payContent.add(lblError, gbc);

        payCard.add(payContent, BorderLayout.CENTER);
        rightPanel.add(payCard, BorderLayout.CENTER);

        add(centerCard, BorderLayout.CENTER);
        add(rightPanel, BorderLayout.EAST);

        // Events
        txtSearch.addKeyListener(new KeyAdapter() {
            @Override
            public void keyReleased(KeyEvent e) {
                searchProduct();
            }
        });

        btnAddToCart.addActionListener(e -> {
            int row = productTable.getSelectedRow();
            if (row != -1) addToCart(productTable.getValueAt(row, 0).toString());
            else lblError.setText("Vui lòng chọn sản phẩm!");
        });
        btnRemoveFromCart.addActionListener(e -> removeFromCart());
        btnPay.addActionListener(e -> handlePayment());
        btnRestoreDraft.addActionListener(e -> restoreDraft());
        
        productTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        cartTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        // NATIVE DRAG AND DROP RESOLUTION (AWT-Level)
        DragSource dragSource = DragSource.getDefaultDragSource();
        dragSource.createDefaultDragGestureRecognizer(productTable, DnDConstants.ACTION_COPY, dge -> {
            int row = productTable.rowAtPoint(dge.getDragOrigin());
            if (row != -1) {
                productTable.setRowSelectionInterval(row, row);
                String productId = productTable.getValueAt(row, 0).toString();
                Transferable transferable = new StringSelection(productId);
                dge.startDrag(DragSource.DefaultCopyDrop, transferable);
            }
        });

        DropTargetListener dropListener = new DropTargetAdapter() {
            @Override
            public void dragEnter(DropTargetDragEvent dtde) {
                centerCard.setBorder(BorderFactory.createLineBorder(UIHelper.PRIMARY_COLOR, 2));
            }
            @Override
            public void dragExit(DropTargetEvent dte) {
                centerCard.setBorder(null);
            }
            @Override
            public void drop(DropTargetDropEvent dtde) {
                centerCard.setBorder(null);
                try {
                    dtde.acceptDrop(DnDConstants.ACTION_COPY);
                    String productId = (String) dtde.getTransferable().getTransferData(DataFlavor.stringFlavor);
                    if (productId != null) {
                        String finalId = productId.trim();
                        SwingUtilities.invokeLater(() -> addToCart(finalId));
                        dtde.dropComplete(true);
                    } else {
                        dtde.rejectDrop();
                    }
                } catch (Exception e) {
                    dtde.rejectDrop();
                }
            }
        };
        new DropTarget(cartTable, DnDConstants.ACTION_COPY, dropListener);
        new DropTarget(scrollCart, DnDConstants.ACTION_COPY, dropListener);

        txtTienKhachDua.addKeyListener(new java.awt.event.KeyAdapter() {
            @Override
            public void keyReleased(KeyEvent e) {
                calculateChange();
            }
        });
    }

    private void calculateChange() {
        try {
            String input = txtTienKhachDua.getText().trim();
            if (input.isEmpty()) {
                lblTienThua.setText("0 VNĐ");
                return;
            }
            double cash = Double.parseDouble(input);
            double change = cash - totalAmount;
            lblTienThua.setText(FormatHelper.formatCurrency(change));
            if (change < 0) lblTienThua.setForeground(Color.RED);
            else lblTienThua.setForeground(new Color(0, 100, 0));
        } catch (NumberFormatException e) {
            lblTienThua.setText("Lỗi số!");
            lblTienThua.setForeground(Color.RED);
        }
    }

    private void loadProducts() {
        renderProductTable(sanPhamDAO.getAll());
    }

    private void searchProduct() {
        renderProductTable(sanPhamDAO.search(txtSearch.getText().trim()));
    }

    private void renderProductTable(List<SanPham> list) {
        productModel.setRowCount(0);
        for (SanPham sp : list) {
            productModel.addRow(new Object[]{sp.getMaSP(), sp.getTenSP(), sp.getGiaBan(), sp.getSoLuongTon()});
        }
    }

    private void addToCart(String id) {
        if (id == null || id.isEmpty()) return;

        // ROOT-CAUSE FIX: Fetch directly from DAO instead of scraping the table
        SanPham sp = sanPhamDAO.getById(id.trim());
        if (sp == null) {
            // Fallback for case sensitivity or unsaved items
            for (int i = 0; i < productTable.getRowCount(); i++) {
                if (productTable.getValueAt(i, 0).toString().equalsIgnoreCase(id.trim())) {
                    sp = new SanPham(
                        productTable.getValueAt(i, 0).toString(),
                        productTable.getValueAt(i, 1).toString(),
                        "", "", 0,
                        Double.parseDouble(productTable.getValueAt(i, 2).toString()),
                        Integer.parseInt(productTable.getValueAt(i, 3).toString()),
                        "", ""
                    );
                    break;
                }
            }
        }

        if (sp == null) return;

        String name = sp.getTenSP();
        double price = sp.getGiaBan();
        int stock = sp.getSoLuongTon();

        if (stock <= 0) { lblError.setText("Sản phẩm '" + name + "' đã hết hàng!"); return; }
 
        Window parent = SwingUtilities.getWindowAncestor(this);
        String inputQty = JOptionPane.showInputDialog(parent, "Nhập số lượng cho " + name + " (Tồn kho: " + stock + "):", "1");
        if (inputQty == null || inputQty.trim().isEmpty()) return;

        try {
            int qty = Integer.parseInt(inputQty.trim());
            if (qty <= 0) { lblError.setText("So luong phai lon hon 0!"); return; }

            // Tính tổng đã có trong giỏ cho sản phẩm này
            int inCart = cart.stream().filter(c -> c.getMaSP().equals(id)).mapToInt(ChiTietHoaDon::getSoLuong).sum();
            if (qty + inCart > stock) {
                lblError.setText("Khong du hang! Ton kho: " + stock + ", Da co trong gio: " + inCart);
                return;
            }

            // Nếu đã có trong giỏ thì cộng thêm
            boolean found = false;
            for (ChiTietHoaDon ct : cart) {
                if (ct.getMaSP().equals(id)) {
                    ct.setSoLuong(ct.getSoLuong() + qty);
                    ct.setThanhTien(ct.getDonGia() * ct.getSoLuong());
                    found = true; break;
                }
            }
            if (!found) cart.add(new ChiTietHoaDon(txtMaHD.getText(), id, sp.getTenSP(), qty, price, qty * price));

            lblError.setText("");
            updateCartTable();
        } catch (NumberFormatException e) {
            lblError.setText("So luong khong hop le!");
        }
    }

    private void removeFromCart() {
        int row = cartTable.getSelectedRow();
        if (row != -1) {
            cart.remove(row);
            updateCartTable();
        }
    }

    private void updateCartTable() {
        cartModel.setRowCount(0);
        totalAmount = 0;
        for (ChiTietHoaDon ct : cart) {
            cartModel.addRow(new Object[]{
                ct.getMaSP(), 
                ct.getTenSP(),
                ct.getSoLuong(),
                FormatHelper.formatCurrency(ct.getDonGia()),
                FormatHelper.formatCurrency(ct.getThanhTien())
            });
            totalAmount += ct.getThanhTien();
        }
        lblTotal.setText("TỔNG TIỀN: " + FormatHelper.formatCurrency(totalAmount));
        calculateChange();
        cartTable.revalidate();
        cartTable.repaint();
    }

    private void handlePayment() {
        if (cart.isEmpty()) {
            lblError.setText("Gio hang dang trong! Them san pham truoc.");
            return;
        }
        if (txtMaHD.getText().trim().isEmpty()) {
            lblError.setText("Vui long nhap Ma HD!");
            return;
        }
        lblError.setText("");

        HoaDon hd = new HoaDon(txtMaHD.getText().trim(), FormatHelper.getCurrentDateTime(), totalAmount, txtMaKH.getText().trim(), txtNguoiLap.getText());
        
        // Luu DB
        if (hoaDonDAO.createHoaDon(hd, cart)) {
            int printChoice = JOptionPane.showConfirmDialog(this, 
                "THANH TOÁN THÀNH CÔNG!\nBạn có muốn in hóa đơn không?", "In hóa đơn", JOptionPane.YES_NO_OPTION);
            
            if (printChoice == JOptionPane.YES_OPTION) {
                helper.FileHelper.printInvoiceHTML(hd, cart); 
            }

            cart.clear();
            updateCartTable();
            txtMaHD.setText(generateMaHD());
            lblError.setText("Thanh toán thành công!");
            lblError.setForeground(new Color(40, 167, 69));
            loadProducts(); // Refresh stock
        } else {
            lblError.setText("Lỗi lưu hoá đơn! Kiểm tra Mã HĐ có thể đã tồn tại.");
            lblError.setForeground(Color.RED);
        }
    }

    private String generateMaHD() {
        return "HD-" + new java.text.SimpleDateFormat("yyyyMMdd-HHmmss").format(new java.util.Date());
    }

    public boolean hasItems() { return !cart.isEmpty(); }
    public List<ChiTietHoaDon> getCartData() { return new ArrayList<>(cart); }
    public void clearCart() { 
        cart.clear(); 
        updateCartTable(); 
    }
    public void setCartData(List<ChiTietHoaDon> data) {
        this.cart = new ArrayList<>(data);
        updateCartTable();
    }

    public static void saveGlobalDraft(List<ChiTietHoaDon> draft) {
        globalDraftCart = draft;
    }

    private void restoreDraft() {
        if (globalDraftCart != null) {
            setCartData(globalDraftCart);
            globalDraftCart = null;
            btnRestoreDraft.setVisible(false);
            lblError.setText("Đã khôi phục bản nháp!");
            lblError.setForeground(new Color(0, 100, 0));
        }
    }
}
