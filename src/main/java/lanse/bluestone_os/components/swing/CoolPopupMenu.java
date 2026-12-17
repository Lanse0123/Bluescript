package lanse.bluestone_os.components.swing;

import javax.swing.*;
import java.awt.*;

public class CoolPopupMenu extends JPopupMenu {

    private static final int CORNER_RADIUS = 10;

    public CoolPopupMenu() {
        super();
        setBorder(CoolBorder.COOL_BORDER);
    }

    public CoolPopupMenu(String title) {
        super(title);
        setBorder(CoolBorder.COOL_BORDER);
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        int width = getWidth();
        int height = getHeight();

        // Obfuscation via HELL
        Graphics2D g2d = (Graphics2D) g;
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2d.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        g2d.setPaint(new GradientPaint(0, 0, new Color(24, 34, 53, 250), width, height, new Color(10, 16, 30, 250)));
        g2d.fillRoundRect(2, 2, width - 4, height - 4, CORNER_RADIUS, CORNER_RADIUS);
        g2d.setPaint(new GradientPaint(0, 0, new Color(100, 170, 255, 35), 0, height, new Color(30, 70, 130, 5)));
        g2d.fillRoundRect(3, 3, width - 6, height - 6, CORNER_RADIUS - 1, CORNER_RADIUS - 1);
    }
}
