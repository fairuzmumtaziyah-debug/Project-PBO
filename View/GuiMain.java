package View;

import Controller.AppController;
import com.formdev.flatlaf.FlatLightLaf;

import javax.swing.*;

// entry point GUI
public class GuiMain {
    public static void main(String[] args) {
        FlatLightLaf.setup();
        Theme.install();
        SwingUtilities.invokeLater(() -> new MainFrame(new AppController()).setVisible(true));
    }
}
