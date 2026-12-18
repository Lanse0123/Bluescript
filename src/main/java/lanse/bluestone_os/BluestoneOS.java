
package lanse.bluestone_os;

import lanse.Settings;

import javax.swing.*;

public class BluestoneOS {

    private static JFrame frame;
    private static DesktopPanel desktop;

    public static void start() {
        try {
            UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
            //Just in-case, we really do not want this
            UIManager.put("InternalFrame.useTaskBar", false);
        } catch (ClassNotFoundException | InstantiationException | IllegalAccessException |
                 UnsupportedLookAndFeelException e) {
            throw new RuntimeException(e);
        }

        SwingUtilities.invokeLater(() -> {

            Settings.loadSettings();
            DesktopStorage.loadDesktop();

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

    //Yes I know its annoying this doesn't actually stop the Java, but it's not supposed to. If you are running this from
    //Bonk Universe, then when you shut down, it brings you back to game.
    public static void shutdown() {
        Settings.saveSettings();
        DesktopStorage.saveDesktop(desktop);

        if (frame != null) {
            frame.dispose();
            frame = null;
        }
    }

    public static JFrame getFrame() {
        return frame;
    }

    public static DesktopPanel getDesktopPanel(){
        return desktop;
    }

    public static void refreshDesktop() {
        if (desktop != null) {
            desktop.repaint();
        }
    }
}
