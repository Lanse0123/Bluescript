package lanse.bluestone_os;

import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;

public class DesktopPanel extends JPanel {

    private BufferedImage backgroundImage;

    public DesktopPanel() {
        backgroundImage = BlueDesktop.getDesktopBackgroundImage();
        setBackground(Color.BLACK);
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        if (backgroundImage != null) {
            g.drawImage(backgroundImage, 0, 0, getWidth(), getHeight(), null);
        }
    }
}