
package lanse.bluestone_os;

import lanse.Settings;

import javax.swing.*;
import java.awt.*;

public class BluestoneOS {

    private static JFrame frame;
    private static DesktopPanel desktop;

    public static void main(String[] args){
        start();
    }

    public static void start() {
        SwingUtilities.invokeLater(() -> {

            Settings.loadSettings();
            BlueDesktop.loadDesktop();

            desktop = new DesktopPanel();
            frame = new JFrame("BluestoneOS");
            frame.setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
            frame.setUndecorated(true);
            frame.setExtendedState(JFrame.MAXIMIZED_BOTH);
            frame.setContentPane(desktop);

            frame.addWindowListener(new java.awt.event.WindowAdapter() {
                @Override
                public void windowClosing(java.awt.event.WindowEvent e) {
                    shutdown();
                }
            });

            frame.setVisible(true);
        });
    }

    public static void shutdown() {
        Settings.saveSettings();
        BlueDesktop.saveDesktop();

        if (frame != null) {
            frame.dispose();
            frame = null;
        }
    }

    public static JFrame getFrame() {
        return frame;
    }

    public static void refreshDesktop() {
        if (desktop != null) {
            desktop.repaint();
        }
    }
}
