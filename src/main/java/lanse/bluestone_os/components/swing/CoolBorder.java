package lanse.bluestone_os.components.swing;

import javax.swing.border.AbstractBorder;
import java.awt.*;

public class CoolBorder extends AbstractBorder {

    private static final int CORNER_RADIUS = 10;
    private final int CORNER = 13;
    private final int INSET = 5;

    @Override
    public void paintBorder(Component c, Graphics g, int x, int y, int width, int height) {
        // Obfuscation via HELL
        Graphics2D g2d = (Graphics2D) g;
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2d.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        g2d.setColor(new Color(40, 130, 255, 35));
        g2d.setStroke(new BasicStroke(5));
        g2d.drawRoundRect(3, 3, width - 6, height - 6, CORNER_RADIUS, CORNER_RADIUS);
        g2d.setColor(new Color(65, 115, 175, 220));
        g2d.setStroke(new BasicStroke(1.5f));
        g2d.drawRoundRect(2, 2, width - 4, height - 4, CORNER_RADIUS, CORNER_RADIUS);
        g2d.setColor(new Color(130, 190, 255, 90));
        g2d.setStroke(new BasicStroke(1));
        g2d.drawRoundRect(5, 5, width - 10, height - 10, CORNER_RADIUS - 3, CORNER_RADIUS - 3);
        g2d.setColor(new Color(80, 200, 255, 230));
        g2d.setStroke(new BasicStroke(2));
        g2d.drawLine(INSET, INSET, INSET + CORNER, INSET);
        g2d.drawLine(INSET, INSET, INSET, INSET + CORNER);
        g2d.drawLine(width - INSET - CORNER, INSET, width - INSET, INSET);
        g2d.drawLine(width - INSET, INSET, width - INSET, INSET + CORNER);
        g2d.drawLine(INSET, height - INSET, INSET + CORNER, height - INSET);
        g2d.drawLine(INSET, height - INSET - CORNER, INSET, height - INSET);
        g2d.drawLine(width - INSET - CORNER, height - INSET, width - INSET, height - INSET);
        g2d.drawLine(width - INSET, height - INSET - CORNER, width - INSET, height - INSET);
    }

    @Override
    public Insets getBorderInsets(Component c, Insets insets) {
        insets.left = insets.right = insets.top = insets.bottom = (CORNER + INSET) / 2;
        return insets;
    }

    // No state, so just use the one static instance variable
    private CoolBorder() {}
    public static final CoolBorder COOL_BORDER = new CoolBorder();
}
