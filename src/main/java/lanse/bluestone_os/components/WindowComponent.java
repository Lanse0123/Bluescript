package lanse.bluestone_os.components;

import lanse.bluestone_os.BluestoneOS;
import lanse.bluestone_os.DesktopPanel;
import lanse.bluestone_os.components.views.AbstractView;

import javax.swing.*;
import java.awt.*;
import java.awt.geom.RoundRectangle2D;

public class WindowComponent extends InteractableComponent {

    protected boolean isFullScreen = false;

    private static final int TITLEBAR_HEIGHT = 28;
    private static final int CORNER_RADIUS = 13;

    private static final Color TITLE_COLOR = new Color(220, 230, 245);
    private static final Color BUTTON_HOVER = new Color(70, 145, 255, 65);

    private static final int BUTTON_SIZE = 22;
    private static final int BUTTON_SPACING = 23;
    private static final int BUTTON_RIGHT_INSET = 7;
    private static final int BUTTON_TOP_INSET = 3;

    private boolean isMinimized = false;

    private int previousX;
    private int previousY;
    private int previousWidth;
    private int previousHeight;

    //TODO - use for other stuff maybe?
    private int lastMouseX;
    private int lastMouseY;

    private WINDOW_BUTTON_TYPE hoveredButton = null;

    private final JPanel contentPanel = new JPanel();
    private final JPanel rootPanel = new JPanel(new BorderLayout());

    private enum WINDOW_BUTTON_TYPE {
        MINIMIZE, MAXIMIZE, CLOSE
    }

    private AbstractView view;

    public WindowComponent(int width, int height, int centerX, int centerY, String name, DesktopPanel parent) {
        super(width, height, centerX, centerY, name, parent);

        contentPanel.setLayout(new BorderLayout());
        contentPanel.setBackground(new Color(30, 35, 45));

        rootPanel.setOpaque(false);
        rootPanel.add(contentPanel, BorderLayout.CENTER);

        parent.add(rootPanel);
        rootPanel.setVisible(true);
    }

    @Override
    public void onClick(boolean leftOrRightClick, int count, int mouseX, int mouseY) {
        if (!leftOrRightClick || isMinimized || isFullScreen) {
            return;
        }

        int buttonY = y + BUTTON_TOP_INSET;
        int closeX = x + width - BUTTON_SIZE - BUTTON_RIGHT_INSET;
        int maximizeX = closeX - BUTTON_SPACING;
        int minimizeX = maximizeX - BUTTON_SPACING;

        if (mouseY < buttonY || mouseY > buttonY + BUTTON_SIZE) {
            //TODO - handle clicking the normal window Component instead of the top bar
            return;
        }

        if (mouseX >= minimizeX && mouseX <= minimizeX + BUTTON_SIZE) {
            handleMinimize();
        } else if (mouseX >= maximizeX && mouseX <= maximizeX + BUTTON_SIZE) {
            handleMaximize(false);
        } else if (mouseX >= closeX && mouseX <= closeX + BUTTON_SIZE) {
            handleClose();
        }
    }

    @Override
    public void draw(Graphics2D g2d, int screenWidth, int screenHeight) {
        if (isMinimized) {
            return;
        }

        int buttonY = y + BUTTON_TOP_INSET;
        int closeX = x + width - BUTTON_SIZE - BUTTON_RIGHT_INSET;
        int maximizeX = closeX - BUTTON_SPACING;
        int minimizeX = maximizeX - BUTTON_SPACING;
        int inset = 5;
        int corner = 13;

        Graphics2D g = (Graphics2D) g2d.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);

        // Fullscreen windows don't have window decorations.
        if (isFullScreen) {
            drawContents(g);
            g.dispose();
            return;
        }

        // Obfuscation via HELL
        g.setColor(new Color(0, 0, 0, 90));
        g.fillRoundRect(x + 3, y + 5, width - 1, height - 1, CORNER_RADIUS + 4, CORNER_RADIUS + 4);
        g.setPaint(new GradientPaint(x, y, new Color(24, 34, 53, 250), x + width, y + height, new Color(10, 16, 30, 250)));
        g.fillRoundRect(x + 2, y + 2, width - 4, height - 4, CORNER_RADIUS, CORNER_RADIUS);
        g.setPaint(new GradientPaint(x, y, new Color(100, 170, 255, 35), x, y + height, new Color(30, 70, 130, 5)));
        g.fillRoundRect(x + 3, y + 3, width - 6, height - 6, CORNER_RADIUS - 1, CORNER_RADIUS - 1);
        drawContents(g);
        Shape oldClip = g.getClip();
        g.clip(new RoundRectangle2D.Float(x + 2, y + 2, width - 4, TITLEBAR_HEIGHT + 5, CORNER_RADIUS, CORNER_RADIUS));
        g.setPaint(new GradientPaint(x, y, new Color(50, 85, 130, 150), x, y + TITLEBAR_HEIGHT, new Color(20, 40, 70, 90)));
        g.fillRect(x + 2, y + 2, width - 4, TITLEBAR_HEIGHT + 5);
        g.setClip(oldClip);
        g.setColor(new Color(80, 150, 220, 100));
        g.drawLine(x + 8, y + TITLEBAR_HEIGHT, x + width - 8, y + TITLEBAR_HEIGHT);
        g.setFont(new Font("Arial", Font.BOLD, 13));
        g.setColor(TITLE_COLOR);
        FontMetrics fm = g.getFontMetrics();
        int titleY = y + (TITLEBAR_HEIGHT - fm.getHeight()) / 2 + fm.getAscent();
        g.drawString(name, x + 12, titleY);
        drawWindowButton(g, minimizeX, buttonY, WINDOW_BUTTON_TYPE.MINIMIZE);
        drawWindowButton(g, maximizeX, buttonY, WINDOW_BUTTON_TYPE.MAXIMIZE);
        drawWindowButton(g, closeX, buttonY, WINDOW_BUTTON_TYPE.CLOSE);
        g.setColor(new Color(40, 130, 255, 35));
        g.setStroke(new BasicStroke(5));
        g.drawRoundRect(x + 3, y + 3, width - 6, height - 6, CORNER_RADIUS, CORNER_RADIUS);
        g.setColor(new Color(65, 115, 175, 220));
        g.setStroke(new BasicStroke(1.5f));
        g.drawRoundRect(x + 2, y + 2, width - 4, height - 4, CORNER_RADIUS, CORNER_RADIUS);
        g.setColor(new Color(130, 190, 255, 90));
        g.setStroke(new BasicStroke(1));
        g.drawRoundRect(x + 5, y + 5, width - 10, height - 10, CORNER_RADIUS - 3, CORNER_RADIUS - 3);
        g.setColor(new Color(80, 200, 255, 230));
        g.setStroke(new BasicStroke(2));
        g.drawLine(x + inset, y + inset, x + inset + corner, y + inset);
        g.drawLine(x + inset, y + inset, x + inset, y + inset + corner);
        g.drawLine(x + width - inset - corner, y + inset, x + width - inset, y + inset);
        g.drawLine(x + width - inset, y + inset, x + width - inset, y + inset + corner);
        g.drawLine(x + inset, y + height - inset, x + inset + corner, y + height - inset);
        g.drawLine(x + inset, y + height - inset - corner, x + inset, y + height - inset);
        g.drawLine(x + width - inset - corner, y + height - inset, x + width - inset, y + height - inset);
        g.drawLine(x + width - inset, y + height - inset - corner, x + width - inset, y + height - inset);
        g.dispose();
    }

    private void drawContents(Graphics2D g) {
        int contentY = isFullScreen ? y : y + TITLEBAR_HEIGHT;
        int contentHeight = isFullScreen ? height : height - TITLEBAR_HEIGHT;

        if (contentHeight <= 0) {
            return;
        }

        if (view != null) {
            view.draw(g, x, contentY, width, contentHeight);
        }
        else {
            g.fillRect(x, contentY, width, contentHeight);
        }
    }

    private void drawWindowButton(Graphics2D g, int bx, int by, WINDOW_BUTTON_TYPE buttonType) {
        int size = BUTTON_SIZE;

        g.setColor(hoveredButton == buttonType ? BUTTON_HOVER : new Color(70, 145, 255, 20));
        g.fillRoundRect(bx, by, size, size, 6, 6);
        g.setColor(hoveredButton == buttonType ? Color.WHITE : new Color(190, 220, 255, 220));
        g.setStroke(new BasicStroke(1.5f));

        int cx = bx + size / 2;
        int cy = by + size / 2;

        switch (buttonType) {
            case MINIMIZE -> g.drawLine(cx - 4, cy + 3, cx + 4, cy + 3);

            case MAXIMIZE -> g.drawRect(cx - 4, cy - 4, 8, 8);

            case CLOSE -> {
                g.drawLine(cx - 4, cy - 4, cx + 4, cy + 4);
                g.drawLine(cx + 4, cy - 4, cx - 4, cy + 4);
            }
        }
    }

    public void handleMinimize() {
        if (isMinimized) {
            return;
        }

        isMinimized = true;
        previousX = x;
        previousY = y;
        previousWidth = width;
        previousHeight = height;
        x = 10000000;
        y = 10000000;

        BluestoneOS.getDesktopPanel().getBottomBar().addWindow(this);
    }

    public void restoreFromMinimize() {
        if (!isMinimized) {
            return;
        }

        isMinimized = false;
        x = previousX;
        y = previousY;
        width = previousWidth;
        height = previousHeight;

        BluestoneOS.getDesktopPanel().getBottomBar().removeWindow(this);
    }

    //TODO - somehow if you maximize this and x out of it, your mouse breaks
    public void handleMaximize(boolean shouldFullScreen) {
        if (isFullScreen || (width == parent.getWidth() && height == parent.getHeight())) {
            x = previousX;
            y = previousY;
            width = previousWidth;
            height = previousHeight;
            isFullScreen = false;
        } else {
            previousX = x;
            previousY = y;
            previousWidth = width;
            previousHeight = height;
            x = 0;
            y = 0;
            width = parent.getWidth();
            height = parent.getHeight();
            isFullScreen = shouldFullScreen;
        }
    }

    public void handleClose() {
        BluestoneOS.getDesktopPanel().removeComponent(this);
    }

    public void onMouseMove(int mouseX, int mouseY) {
        lastMouseX = mouseX;
        lastMouseY = mouseY;

        hoveredButton = null;

        if (isMinimized || isFullScreen) {
            return;
        }

        int buttonY = y + BUTTON_TOP_INSET;
        int closeX = x + width - BUTTON_SIZE - BUTTON_RIGHT_INSET;
        int maximizeX = closeX - BUTTON_SPACING;
        int minimizeX = maximizeX - BUTTON_SPACING;

        if (mouseY < buttonY || mouseY > buttonY + BUTTON_SIZE) {
            return;
        }

        if (mouseX >= minimizeX && mouseX <= minimizeX + BUTTON_SIZE) {
            hoveredButton = WINDOW_BUTTON_TYPE.MINIMIZE;
        } else if (mouseX >= maximizeX && mouseX <= maximizeX + BUTTON_SIZE) {
            hoveredButton = WINDOW_BUTTON_TYPE.MAXIMIZE;
        } else if (mouseX >= closeX && mouseX <= closeX + BUTTON_SIZE) {
            hoveredButton = WINDOW_BUTTON_TYPE.CLOSE;
        }
    }

    public void setView(AbstractView view) {
        this.view = view;
    }

    public JPanel getContentPanel() {
        return contentPanel;
    }

    public void addComponent(Component component) {
        contentPanel.add(component);
        contentPanel.revalidate();
        contentPanel.repaint();
    }

    public void removeComponent(Component component) {
        contentPanel.remove(component);
        contentPanel.revalidate();
        contentPanel.repaint();
    }

    public void setLayout(LayoutManager layout) {
        contentPanel.setLayout(layout);
    }

    private void updateContentBounds() {
        if (isMinimized) {
            rootPanel.setVisible(false);
            return;
        }

        rootPanel.setVisible(true);
        int contentY = isFullScreen ? y : y + TITLEBAR_HEIGHT;
        int contentHeight = isFullScreen ? height : height - TITLEBAR_HEIGHT;
        rootPanel.setBounds(x + 2, contentY + 2, width - 4, Math.max(0, contentHeight - 4));
        rootPanel.setComponentZOrder(contentPanel, 0);
    }

    @Override
    public void onDrag(int mouseX, int mouseY) {
        super.onDrag(mouseX, mouseY);
        updateContentBounds();
    }
}