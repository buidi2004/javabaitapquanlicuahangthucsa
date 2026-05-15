import com.formdev.flatlaf.FlatLightLaf;
import javax.swing.SwingUtilities;
import view.LoginView;

public class Main {
    public static void main(String[] args) {
        FlatLightLaf.setup();
        // Global styling for Gen 2 UI - Universal Bo Cong
        javax.swing.UIManager.put("Button.arc", 999);       // Nút bấm cong tròn hẳn
        javax.swing.UIManager.put("Component.arc", 25);     // Khung panel bo cong 25px
        javax.swing.UIManager.put("TextComponent.arc", 22); // Ô nhập liệu bo cong 22px
        javax.swing.UIManager.put("TabbedPane.tabArc", 20); // Tab bo cong 20px
        javax.swing.UIManager.put("ScrollPane.arc", 25);     // Khung cuộn bo cong 25px
        javax.swing.UIManager.put("ScrollBar.trackArc", 999); 
        javax.swing.UIManager.put("ScrollBar.thumbArc", 999); 
        
        // Final Bo Cong sweep
        javax.swing.UIManager.put("PopupMenu.borderCornerRadius", 15);
        javax.swing.UIManager.put("MenuBar.arc", 15);
        javax.swing.UIManager.put("ToolTip.arc", 15);
        javax.swing.UIManager.put("Table.selectionArc", 12); // Round table selection
        
        SwingUtilities.invokeLater(() -> new LoginView().setVisible(true));
    }
}
