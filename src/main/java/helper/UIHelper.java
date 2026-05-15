package helper;

import com.formdev.flatlaf.FlatClientProperties;
import java.awt.*;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.*;

public class UIHelper {
    public static final Color PRIMARY_COLOR = new Color(0, 123, 255); // Xanh dương hiện đại
    public static final Color BG_COLOR = new Color(245, 247, 251);   // Xám nhạt cho Background chính
    public static final Color CARD_BG = Color.WHITE;                // Trắng cho thẻ (Cards)
    public static final Color BORDER_COLOR = new Color(230, 235, 245);

    // Tạo Panel dạng "Thẻ" (Card) với góc bo cong rõ rệt và viền tinh tế
    public static JPanel createCardPanel(String title) {
        return createCardPanel(title, null);
    }

    public static JPanel createCardPanel(String title, Icon icon) {
        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(CARD_BG);
        card.putClientProperty(FlatClientProperties.STYLE, "arc: 25");
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER_COLOR, 1, true),
            new EmptyBorder(20, 20, 20, 20)
        ));
        
        if (title != null && !title.isEmpty()) {
            JLabel lblTitle = new JLabel(title.toUpperCase());
            if (icon != null) {
                lblTitle.setIcon(icon);
                lblTitle.setIconTextGap(10);
            }
            lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 14));
            lblTitle.setForeground(new Color(100, 110, 130));
            lblTitle.setBorder(new EmptyBorder(0, 0, 15, 0));
            card.add(lblTitle, BorderLayout.NORTH);
        }
        return card;
    }

    // Thiết lập biểu tượng bên trong ô nhập liệu (Leading Icon) và placeholder
    public static void setupIconTextField(JTextField field, String icon, String placeholder) {
        field.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, placeholder);
        
        field.putClientProperty(FlatClientProperties.TEXT_FIELD_LEADING_ICON, new Icon() {
            @Override public void paintIcon(Component c, Graphics g, int x, int y) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 14));
                g2.drawString(icon, x, y + 17);
                g2.dispose();
            }
            @Override public int getIconWidth() { return 20; }
            @Override public int getIconHeight() { return 20; }
        });
        
        field.putClientProperty(FlatClientProperties.STYLE, "arc: 8; focusWidth: 2");
    }

    // Thiết lập biểu tượng bên trong ComboBox (dùng cho ComboBox có thể sửa được)
    public static void setupIconComboBox(JComboBox<?> cb, String emoji, String placeholder) {
        cb.setEditable(true);
        Component editor = cb.getEditor().getEditorComponent();
        if (editor instanceof JTextField) {
            JTextField field = (JTextField) editor;
            field.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, placeholder);
            field.putClientProperty(FlatClientProperties.TEXT_FIELD_LEADING_ICON, new Icon() {
                @Override public void paintIcon(Component c, Graphics g, int x, int y) {
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                    g2.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 14));
                    g2.drawString(emoji, x, y + 17);
                    g2.dispose();
                }
                @Override public int getIconWidth() { return 20; }
                @Override public int getIconHeight() { return 20; }
            });
        }
        cb.putClientProperty(FlatClientProperties.STYLE, "arc: 8; focusWidth: 2");
    }

    // Tạo button với thiết kế Modern Rounded (Pill Shape)
    public static JButton createButton(String text, String emoji, Color bg) {
        JButton btn = new JButton(text);
        btn.setIcon(createEmojiIcon(emoji, 16));
        btn.setIconTextGap(8);
        btn.setBackground(bg);
        btn.setForeground(Color.WHITE);
        btn.putClientProperty(FlatClientProperties.STYLE, "arc: 999; focusWidth: 0; borderWidth: 0");
        btn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setBorder(BorderFactory.createEmptyBorder(10, 25, 10, 25)); // Increased horizontal padding for pill shape
        return btn;
    }

    public static Icon createEmojiIcon(String emoji, int size) {
        return new Icon() {
            @Override
            public void paintIcon(Component c, Graphics g, int x, int y) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setFont(new Font("Segoe UI Emoji", Font.PLAIN, size));
                // Center conceptually
                g2.drawString(emoji, x, y + size - 2); 
                g2.dispose();
            }
            @Override public int getIconWidth() { return size + 4; }
            @Override public int getIconHeight() { return size + 4; }
        };
    }

    public static JButton btnThem()   { return createButton("TẠO MỚI",      "➕", new Color(40, 167, 69)); }
    public static JButton btnSua()    { return createButton("LƯU THAY ĐỔI", "💾", new Color(255, 193, 7)); }
    public static JButton btnXoa()    { return createButton("XÓA DỮ LIỆU",  "🗑️", new Color(220, 53, 69)); }
    public static JButton btnLamMoi() { return createButton("LÀM MỚI",      "🔄", new Color(108, 117, 125)); }

    // Căn chỉnh các cột trong JTable
    public static void alignColumns(JTable table, int alignment, int... cols) {
        DefaultTableCellRenderer renderer = new DefaultTableCellRenderer();
        renderer.setHorizontalAlignment(alignment);
        for (int col : cols) {
            if (col < table.getColumnCount())
                table.getColumnModel().getColumn(col).setCellRenderer(renderer);
        }
    }

    public static void centerColumns(JTable table, int... cols) { alignColumns(table, JLabel.CENTER, cols); }
    public static void rightAlignColumns(JTable table, int... cols) { alignColumns(table, JLabel.RIGHT, cols); }

    // Style JTable Gen 2 (Không đường kẻ dọc, highlight hover, tăng padding)
    public static void styleTable(JTable table) {
        table.setRowHeight(40); // Tăng thêm chiều cao để thoáng mắt
        table.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        table.setShowVerticalLines(false);
        table.setShowHorizontalLines(true);
        table.setGridColor(new Color(240, 240, 240));
        table.setSelectionBackground(new Color(232, 242, 255));
        table.setSelectionForeground(Color.BLACK);
        
        JTableHeader header = table.getTableHeader();
        header.setFont(new Font("Segoe UI", Font.BOLD, 13));
        header.setBackground(Color.WHITE);
        header.setForeground(new Color(120, 130, 150));
        
        DefaultTableCellRenderer headerRenderer = (DefaultTableCellRenderer) header.getDefaultRenderer();
        headerRenderer.setHorizontalAlignment(JLabel.CENTER);
        
        // Uppercase headers
        TableColumnModel model = table.getColumnModel();
        for (int i = 0; i < model.getColumnCount(); i++) {
            String title = model.getColumn(i).getHeaderValue().toString();
            model.getColumn(i).setHeaderValue(title.toUpperCase());
        }
    }

    // Cảnh báo thông minh Gen 2 (Dùng màu nền cực nhạt hoặc indicator)
    public static void applySmartAlerts(JTable table, int expiryCol, int stockCol) {
        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                
                String hanSD = table.getValueAt(row, expiryCol) != null ? table.getValueAt(row, expiryCol).toString() : "";
                int tonKho = 100;
                try {
                    Object tkObj = table.getValueAt(row, stockCol);
                    tonKho = Integer.parseInt(tkObj.toString());
                } catch (Exception e) {}

                if (!isSelected) {
                    c.setBackground(row % 2 == 0 ? Color.WHITE : BG_COLOR);
                    c.setForeground(Color.BLACK);
                }

                // Pale alerts
                if (!hanSD.isEmpty()) {
                    try {
                        LocalDate expiryDate = LocalDate.parse(hanSD);
                        long days = ChronoUnit.DAYS.between(LocalDate.now(), expiryDate);
                        if (days < 0 || days <= 10) {
                            if (!isSelected) c.setBackground(new Color(255, 240, 240)); // Pale Red
                        } else if (days <= 30) {
                            if (!isSelected) c.setBackground(new Color(255, 255, 230)); // Pale Yellow
                        }
                    } catch (Exception e) {}
                }

                if (column == stockCol && tonKho < 10) {
                    c.setForeground(Color.RED);
                    setFont(getFont().deriveFont(Font.BOLD));
                }
                return c;
            }
        });
    }

    public static JLabel errorLabel() {
        JLabel lbl = new JLabel(" ", JLabel.CENTER);
        lbl.setForeground(new Color(220, 53, 69));
        lbl.setFont(new Font("Segoe UI", Font.ITALIC, 13));
        return lbl;
    }

    public static JLabel createFormLabel(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lbl.setForeground(new Color(110, 120, 140));
        return lbl;
    }

    public static void styleScrollPane(JScrollPane sp) {
        sp.setBorder(null);
        sp.setOpaque(false);
        sp.getViewport().setOpaque(false);
        sp.getVerticalScrollBar().setUnitIncrement(16);
        sp.getHorizontalScrollBar().setUnitIncrement(16);
        sp.putClientProperty(FlatClientProperties.STYLE, "trackArc: 999; thumbArc: 999; trackInsets: 0,2,0,2; thumbInsets: 0,2,0,2");
    }
}
