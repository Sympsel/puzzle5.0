import com.formdev.flatlaf.FlatLightLaf;
import entity.MainJFrame;
import info.Record;
import info.User;
import org.junit.Test;
import ui.GameGUI;
import ui.ImageView;
import ui.LoginGUI;
import ui.RegisterGUI;
import util.UserManager;

import javax.swing.*;
import java.util.Scanner;

public class Main {
    static {
        FlatLightLaf.setup();
    }
    public static void main(String[] args) {
        new LoginGUI();
    }
}
