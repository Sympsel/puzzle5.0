import com.formdev.flatlaf.FlatLightLaf;
import ui.LoginGUI;

public class Main {
    static {
        FlatLightLaf.setup();
    }
    public static void main(String[] args) {
        new LoginGUI();
    }
}
