package view;

import dao.NhaCungCapDAO;
import helper.UIHelper;
import java.awt.*;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import model.NhaCungCap;

public class NhaCungCapPanel extends JPanel {
    private NhaCungCapDAO nhaCungCapDAO;
    private JTable table;
    private DefaultTableModel tableModel;
    private JTextField txtMaNCC, txtTenNCC, txtDiaChi, txtSDT;
    private JButton btnAdd, btnUpdate, btnDelete, btnClear;
    private JLabel lblError;

    public NhaCungCapPanel() {
        nhaCungCapDAO = new NhaCungCapDAO();
        initComponents();
        loadData();
    }

    private void initComponents() {
        setLayout(new BorderLayout(15, 15));
        setBackground(UIHelper.BG_COLOR);
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        // Table Card
        ImageIcon iconNCC = new ImageIcon(getClass().getResource("/icons/ic_suppliers.png"));
        iconNCC = new ImageIcon(iconNCC.getImage().getScaledInstance(20, 20, Image.SCALE_SMOOTH));
        JPanel tableCard = UIHelper.createCardPanel(" DANH SÁCH NHÀ CUNG CẤP ", iconNCC);
        
        // Search bar
        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        searchPanel.setOpaque(false);
        JTextField txtSearch = new JTextField(20);
        UIHelper.setupIconTextField(txtSearch, "🔍", "Tìm kiếm nhà cung cấp...");
        searchPanel.add(txtSearch);
        tableCard.add(searchPanel, BorderLayout.NORTH);

        tableModel = new DefaultTableModel(new Object[]{"Mã NCC", "Tên NCC", "Địa Chỉ", "SĐT"}, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        table = new JTable(tableModel);
        UIHelper.styleTable(table);
        UIHelper.rightAlignColumns(table, 3); // SDT
        tableCard.add(new JScrollPane(table), BorderLayout.CENTER);
        add(tableCard, BorderLayout.CENTER);

        // Form Card
        JPanel formCard = UIHelper.createCardPanel(" CHI TIẾT NHÀ CUNG CẤP ", iconNCC);
        formCard.setPreferredSize(new Dimension(450, 0));

        JPanel formContent = new JPanel(new GridBagLayout());
        formContent.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(10, 5, 10, 5);

        String[] labels = {"Mã NCC", "Tên nhà cung cấp", "Địa chỉ", "Số điện thoại"};
        JTextField[] fields = { txtMaNCC = new JTextField(), txtTenNCC = new JTextField(), txtDiaChi = new JTextField(), txtSDT = new JTextField() };
        String[] icons = {"🆔", "🏢", "🏠", "📞"};
        String[] placeholders = {"NCC001", "Cty TNHH...", "Địa chỉ...", "090..."};

        for (int i = 0; i < labels.length; i++) {
            gbc.gridx = 0; gbc.gridy = i*2;
            gbc.insets = new Insets(12, 10, 2, 10);
            JLabel lbl = UIHelper.createFormLabel(labels[i]);
            formContent.add(lbl, gbc);
            
            gbc.gridy = i*2 + 1;
            gbc.insets = new Insets(2, 10, 2, 10);
            fields[i].setPreferredSize(new Dimension(-1, 35));
            UIHelper.setupIconTextField(fields[i], icons[i], placeholders[i]);
            formContent.add(fields[i], gbc);
        }

        // Buttons
        JPanel btnPanel = new JPanel(new GridLayout(2, 2, 10, 10));
        btnPanel.setOpaque(false);
        btnAdd = UIHelper.btnThem(); btnUpdate = UIHelper.btnSua();
        btnDelete = UIHelper.btnXoa(); btnClear = UIHelper.btnLamMoi();
        btnPanel.add(btnAdd); btnPanel.add(btnUpdate); btnPanel.add(btnDelete); btnPanel.add(btnClear);

        gbc.gridy = labels.length * 2; gbc.insets = new Insets(25, 5, 10, 5);
        formContent.add(btnPanel, gbc);

        lblError = UIHelper.errorLabel();
        gbc.gridy = labels.length * 2 + 1;
        formContent.add(lblError, gbc);

        // Vertical spacer
        gbc.gridy = labels.length * 2 + 2;
        gbc.weighty = 1.0;
        formContent.add(Box.createVerticalGlue(), gbc);

        JScrollPane scrollForm = new JScrollPane(formContent);
        UIHelper.styleScrollPane(scrollForm);
        
        formCard.add(scrollForm, BorderLayout.CENTER);
        add(formCard, BorderLayout.EAST);

        // Simple search
        txtSearch.addKeyListener(new java.awt.event.KeyAdapter() {
            @Override
            public void keyReleased(java.awt.event.KeyEvent e) {
                String key = txtSearch.getText().trim().toLowerCase();
                tableModel.setRowCount(0);
                for (NhaCungCap ncc : nhaCungCapDAO.getAll()) {
                    if (ncc.getMaNCC().toLowerCase().contains(key) || ncc.getTenNCC().toLowerCase().contains(key)) {
                        tableModel.addRow(new Object[]{ncc.getMaNCC(), ncc.getTenNCC(), ncc.getDiaChi(), ncc.getSoDienThoai()});
                    }
                }
            }
        });

        btnAdd.addActionListener(e -> {
            String err = validateInput();
            if (err != null) { showError(err); return; }
            if (nhaCungCapDAO.insert(new NhaCungCap(txtMaNCC.getText().trim(), txtTenNCC.getText().trim(), txtDiaChi.getText().trim(), txtSDT.getText().trim()))) {
                loadData(); clearError();
            } else {
                showError("Loi them! Ma NCC co the da ton tai.");
            }
        });

        btnUpdate.addActionListener(e -> {
            String err = validateInput();
            if (err != null) { showError(err); return; }
            if (nhaCungCapDAO.update(new NhaCungCap(txtMaNCC.getText().trim(), txtTenNCC.getText().trim(), txtDiaChi.getText().trim(), txtSDT.getText().trim()))) {
                loadData(); clearError();
            } else {
                showError("Loi sua! Kiem tra lai Ma NCC.");
            }
        });

        btnDelete.addActionListener(e -> {
            if (txtMaNCC.getText().trim().isEmpty()) { showError("Vui long chon nha cung cap can xoa!"); return; }
            if (nhaCungCapDAO.delete(txtMaNCC.getText().trim())) {
                loadData(); clearForm(); clearError();
            } else {
                showError("Loi xoa! NCC nay co the dang duoc san pham su dung.");
            }
        });

        btnClear.addActionListener(e -> { clearForm(); clearError(); });

        table.getSelectionModel().addListSelectionListener(e -> {
            int row = table.getSelectedRow();
            if (row != -1) {
                txtMaNCC.setText(table.getValueAt(row, 0).toString());
                txtTenNCC.setText(table.getValueAt(row, 1).toString());
                txtDiaChi.setText(table.getValueAt(row, 2) != null ? table.getValueAt(row, 2).toString() : "");
                txtSDT.setText(table.getValueAt(row, 3) != null ? table.getValueAt(row, 3).toString() : "");
                clearError();
            }
        });
    }

    private String validateInput() {
        if (txtMaNCC.getText().trim().isEmpty())  return "Vui long nhap Ma NCC!";
        if (txtTenNCC.getText().trim().isEmpty()) return "Vui long nhap Ten NCC!";
        return null;
    }

    private void showError(String msg) { lblError.setText(msg); }
    private void clearError() { lblError.setText(""); }
    private void clearForm() { txtMaNCC.setText(""); txtTenNCC.setText(""); txtDiaChi.setText(""); txtSDT.setText(""); }

    private void loadData() {
        tableModel.setRowCount(0);
        for (NhaCungCap ncc : nhaCungCapDAO.getAll())
            tableModel.addRow(new Object[]{ncc.getMaNCC(), ncc.getTenNCC(), ncc.getDiaChi(), ncc.getSoDienThoai()});
    }
}
