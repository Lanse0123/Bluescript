
package lanse.bluestone_os.components;

import lanse.bluestone_os.DesktopPanel;

import java.awt.*;
import java.awt.event.KeyEvent;
import java.awt.image.BufferedImage;
import java.util.List;

public abstract class PopupComponent extends InteractableComponent {

    protected final List<PopupOption> optionList;

    private static final int OPTION_HEIGHT = 30;
    private static final int PADDING = 5;
    private static final int CORNER_RADIUS = 10;

    private int hoveredOption = -1;
    private int lastMouseY;

    private BufferedImage cachedFrame;
    private int cachedFrameWidth = -1;
    private int cachedFrameHeight = -1;

    public PopupComponent(int width, int height, int centerX, int centerY, String name, DesktopPanel parent, List<PopupOption> optionList) {
        super(width, height, centerX, centerY, name, parent);
        this.optionList = optionList;
        this.isDraggable = false;

        this.height = optionList.size() * OPTION_HEIGHT + PADDING * 2;
        x = Math.clamp(x, 0, Math.max(0, parent.getWidth() - width));
        y = Math.clamp(y, 0, Math.max(0, parent.getHeight() - height));
    }

    @Override
    public void onClick(boolean leftOrRightClick, int count, int x, int y) {
        if (!leftOrRightClick) {
            return;
        }

        int relativeY = lastMouseY - y - PADDING;
        int index = relativeY / OPTION_HEIGHT;

        if (index >= 0 && index < optionList.size()) {
            optionList.get(index).action().run();
        }
    }

    @Override
    public void onMouseMove(int mouseX, int mouseY) {
        lastMouseY = mouseY;

        int relativeY = mouseY - y - PADDING;
        int index = relativeY / OPTION_HEIGHT;

        if (overlapsPoint(mouseX, mouseY) && index >= 0 && index < optionList.size()) {
            hoveredOption = index;
        } else {
            hoveredOption = -1;
        }
    }

    @Override
    public void draw(Graphics2D g2d, int screenWidth, int screenHeight) {
        makeSuperCoolPopupFrameBorderBecauseWhyNotGoOverTheTopWithUselessStuff();

        Graphics2D g = (Graphics2D) g2d.create();
        g.drawImage(cachedFrame, x, y, null);
        g.setFont(new Font("Arial", Font.PLAIN, 13));
        FontMetrics fm = g.getFontMetrics();

        for (int i = 0; i < optionList.size(); i++) {
            int optionY = y + PADDING + i * OPTION_HEIGHT;

            if (hoveredOption == i) {
                g.setColor(new Color(70, 145, 255, 65));
                g.fillRoundRect(x + 7, optionY, width - 14, OPTION_HEIGHT, 7, 7);
            }

            g.setColor(hoveredOption == i ? new Color(220, 245, 255) : new Color(220, 230, 245));

            int textY = optionY + (OPTION_HEIGHT - fm.getHeight()) / 2 + fm.getAscent();

            g.drawString(optionList.get(i).name(), x + 16, textY);
        }

        g.dispose();
    }

    private void makeSuperCoolPopupFrameBorderBecauseWhyNotGoOverTheTopWithUselessStuff() {
        if (cachedFrame != null && cachedFrameWidth == width && cachedFrameHeight == height) {
            return;
        }

        cachedFrameWidth = width;
        cachedFrameHeight = height;

        cachedFrame = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);

        // Obfuscation via HELL
        final int corner = 13;
        final int inset = 5;
        Graphics2D g2d = cachedFrame.createGraphics();
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2d.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        g2d.setPaint(new GradientPaint(0, 0, new Color(24, 34, 53, 250), width, height, new Color(10, 16, 30, 250)));
        g2d.fillRoundRect(2, 2, width - 4, height - 4, CORNER_RADIUS, CORNER_RADIUS);
        g2d.setPaint(new GradientPaint(0, 0, new Color(100, 170, 255, 35), 0, height, new Color(30, 70, 130, 5)));
        g2d.fillRoundRect(3, 3, width - 6, height - 6, CORNER_RADIUS - 1, CORNER_RADIUS - 1);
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
        g2d.drawLine(inset, inset, inset + corner, inset);
        g2d.drawLine(inset, inset, inset, inset + corner);
        g2d.drawLine(width - inset - corner, inset, width - inset, inset);
        g2d.drawLine(width - inset, inset, width - inset, inset + corner);
        g2d.drawLine(inset, height - inset, inset + corner, height - inset);
        g2d.drawLine(inset, height - inset - corner, inset, height - inset);
        g2d.drawLine(width - inset - corner, height - inset, width - inset, height - inset);
        g2d.drawLine(width - inset, height - inset - corner, width - inset, height - inset);
        g2d.dispose();
    }

    @Override public void onKeyTyped(KeyEvent e) {}
    @Override public void onKeyPressed(KeyEvent e) {}
    @Override public void onKeyReleased(KeyEvent e) {}
}
