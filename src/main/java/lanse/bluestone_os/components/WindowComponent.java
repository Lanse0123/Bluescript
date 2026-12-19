package lanse.bluestone_os.components;

import lanse.bluestone_os.BluestoneOS;
import lanse.bluestone_os.DesktopPanel;
import lanse.bluestone_os.components.views.AbstractView;

import java.awt.*;
import java.awt.event.KeyEvent;
import java.awt.event.MouseWheelEvent;

public class WindowComponent extends InteractableComponent {

    public static final int INSET = 5;
    public static final int FULL_INSET = 11;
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

    private static final int RESIZE_BORDER = 7;
    private static final int MIN_WINDOW_WIDTH = 220;
    private static final int MIN_WINDOW_HEIGHT = 140;

    private enum DragMode {
        NONE, MOVE, RESIZE, VIEW
    }

    private enum ResizeDirection {
        NONE, LEFT, RIGHT, TOP, BOTTOM, TOP_LEFT, TOP_RIGHT, BOTTOM_LEFT, BOTTOM_RIGHT
    }

    private DragMode dragMode = DragMode.NONE;
    private ResizeDirection resizeDirection = ResizeDirection.NONE;

    private int dragStartMouseX;
    private int dragStartMouseY;

    private int dragStartX;
    private int dragStartY;
    private int dragStartWidth;
    private int dragStartHeight;

    private WINDOW_BUTTON_TYPE hoveredButton = null;

    private enum WINDOW_BUTTON_TYPE {
        MINIMIZE, MAXIMIZE, CLOSE
    }

    private AbstractView view;

    public WindowComponent(int width, int height, int centerX, int centerY, String name, DesktopPanel parent) {
        super(width, height, centerX, centerY, name, parent);
    }

    @Override
    public void onClick(boolean leftOrRightClick, int count, int mouseX, int mouseY) {
        if (isMinimized) {
            return;
        }

        if (leftOrRightClick && !isFullScreen) {
            int buttonY = y + BUTTON_TOP_INSET;
            int closeX = x + width - BUTTON_SIZE - BUTTON_RIGHT_INSET;
            int maximizeX = closeX - BUTTON_SPACING;
            int minimizeX = maximizeX - BUTTON_SPACING;

            if (mouseY >= buttonY && mouseY <= buttonY + BUTTON_SIZE) {
                if (mouseX >= minimizeX && mouseX <= minimizeX + BUTTON_SIZE) {
                    handleMinimize();
                    return;
                }

                if (mouseX >= maximizeX && mouseX <= maximizeX + BUTTON_SIZE) {
                    handleMaximize(false);
                    return;
                }

                if (mouseX >= closeX && mouseX <= closeX + BUTTON_SIZE) {
                    handleClose();
                    return;
                }
            }
        }

        int contentY = isFullScreen ? y : y + TITLEBAR_HEIGHT;

        if (view != null && mouseX >= x && mouseX <= x + width && mouseY >= contentY && mouseY <= y + height) {
            int relativeMouseX = mouseX - x;
            int relativeMouseY = mouseY - contentY;

            view.onClick(leftOrRightClick, count, relativeMouseX, relativeMouseY);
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
//        Shape oldClip = g.getClip();
//        g.clip(new RoundRectangle2D.Float(x + 2, y + 2, width - 4, TITLEBAR_HEIGHT + 5, CORNER_RADIUS, CORNER_RADIUS));
        g.setPaint(new GradientPaint(x, y, new Color(50, 85, 130, 150), x, y + TITLEBAR_HEIGHT, new Color(20, 40, 70, 90)));
        g.fillRect(x + 2, y + 2, width - 4, TITLEBAR_HEIGHT + 5);
//        g.setClip(oldClip);
        g.setColor(new Color(80, 150, 220, 100));
        g.drawLine(x + FULL_INSET, y + TITLEBAR_HEIGHT, x + width - FULL_INSET, y + TITLEBAR_HEIGHT);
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
        g.drawLine(x + INSET, y + INSET, x + INSET + corner, y + INSET);
        g.drawLine(x + INSET, y + INSET, x + INSET, y + INSET + corner);
        g.drawLine(x + width - INSET - corner, y + INSET, x + width - INSET, y + INSET);
        g.drawLine(x + width - INSET, y + INSET, x + width - INSET, y + INSET + corner);
        g.drawLine(x + INSET, y + height - INSET, x + INSET + corner, y + height - INSET);
        g.drawLine(x + INSET, y + height - INSET - corner, x + INSET, y + height - INSET);
        g.drawLine(x + width - INSET - corner, y + height - INSET, x + width - INSET, y + height - INSET);
        g.drawLine(x + width - INSET, y + height - INSET - corner, x + width - INSET, y + height - INSET);
        g.dispose();
    }

    private void drawContents(Graphics2D g) {
        int contentY = isFullScreen ? y : y + TITLEBAR_HEIGHT + INSET;
        int contentHeight = isFullScreen ? height : height - TITLEBAR_HEIGHT - INSET;
        int contentX = isFullScreen ? x : x + FULL_INSET;
        int contentWidth = isFullScreen ? width : width - 2 * FULL_INSET;

        if (contentHeight <= 0 || contentWidth <= 0) {
            return;
        }

        if (view != null) {
            //TODO: translate and clip so contentX and contentY don't need to be passed, and we can't accidentally draw outside the window
            view.draw(g, contentX, contentY, contentWidth, contentHeight);
        }
        else {
            g.fillRect(contentX, contentY, contentWidth, contentHeight);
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
        BluestoneOS.getDesktopPanel().mostRecentlyInteractedComponent = null;
    }

    public void onMouseMove(int mouseX, int mouseY) {
        int contentX = x;
        int contentY = isFullScreen ? y : y + TITLEBAR_HEIGHT;

        int relativeMouseX = mouseX - contentX;
        int relativeMouseY = mouseY - contentY;

        view.onMouseMoved(relativeMouseX, relativeMouseY);

        lastMouseX = relativeMouseX;
        lastMouseY = relativeMouseY;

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

    public void onMouseWheel(MouseWheelEvent e) {
        view.onMouseWheel(e.getWheelRotation(), e.getX(), e.getY());
    }

    @Override
    public void onKeyTyped(KeyEvent e) {
        view.onKeyTyped(e);
    }

    @Override
    public void onKeyPressed(KeyEvent e) {
        view.onKeyPressed(e);
    }

    @Override
    public void onKeyReleased(KeyEvent e) {
        view.onKeyReleased(e);
    }

    public void setView(AbstractView view) {
        this.view = view;
    }

    @Override
    public void onDrag(int mouseX, int mouseY) {
        if (!isDragging) {
            return;
        }

        int dx = mouseX - dragStartMouseX;
        int dy = mouseY - dragStartMouseY;

        switch (dragMode) {
            case MOVE -> {
                x = dragStartX + dx;
                y = dragStartY + dy;
            }

            case RESIZE -> resizeWindow(dx, dy);

            case VIEW -> {
                if (view != null) {
                    view.onMouseDragged(mouseX, mouseY);
                }
            }

            case NONE -> {}
        }
    }

    @Override
    public void startDragging(int mouseX, int mouseY) {
        if (isMinimized) {
            return;
        }

        super.startDragging(mouseX, mouseY);

        dragStartMouseX = mouseX;
        dragStartMouseY = mouseY;

        dragStartX = x;
        dragStartY = y;
        dragStartWidth = width;
        dragStartHeight = height;

        resizeDirection = getResizeDirection(mouseX, mouseY);

        if (resizeDirection != ResizeDirection.NONE) {
            dragMode = DragMode.RESIZE;
            return;
        }

        if (!isFullScreen && mouseY >= y && mouseY <= y + TITLEBAR_HEIGHT) {
            int closeX = x + width - BUTTON_SIZE - BUTTON_RIGHT_INSET;
            int maximizeX = closeX - BUTTON_SPACING;
            int minimizeX = maximizeX - BUTTON_SPACING;

            //Dont scroll right, its nothing much lol
            boolean overButton = mouseY >= y + BUTTON_TOP_INSET && mouseY <= y + BUTTON_TOP_INSET + BUTTON_SIZE && ((mouseX >= minimizeX && mouseX <= minimizeX + BUTTON_SIZE) || (mouseX >= maximizeX && mouseX <= maximizeX + BUTTON_SIZE) || (mouseX >= closeX && mouseX <= closeX + BUTTON_SIZE));

            dragMode = overButton ? DragMode.NONE : DragMode.MOVE;
            if (overButton) {
                isDragging = false;
            }

            return;
        }

        int contentY = isFullScreen ? y : y + TITLEBAR_HEIGHT;

        if (mouseX >= x && mouseX <= x + width && mouseY >= contentY && mouseY <= y + height) {
            dragMode = DragMode.VIEW;
        } else {
            dragMode = DragMode.NONE;
            isDragging = false;
        }
    }

    @Override
    public void stopDragging() {
        super.stopDragging();

        dragMode = DragMode.NONE;
        resizeDirection = ResizeDirection.NONE;
    }

    private ResizeDirection getResizeDirection(int mouseX, int mouseY) {
        if (isFullScreen || isMinimized) {
            return ResizeDirection.NONE;
        }

        boolean left = mouseX >= x && mouseX <= x + RESIZE_BORDER;
        boolean right = mouseX <= x + width && mouseX >= x + width - RESIZE_BORDER;
        boolean top = mouseY >= y && mouseY <= y + RESIZE_BORDER;
        boolean bottom = mouseY <= y + height && mouseY >= y + height - RESIZE_BORDER;

        if (top && left) return ResizeDirection.TOP_LEFT;
        if (top && right) return ResizeDirection.TOP_RIGHT;
        if (bottom && left) return ResizeDirection.BOTTOM_LEFT;
        if (bottom && right) return ResizeDirection.BOTTOM_RIGHT;

        if (left) return ResizeDirection.LEFT;
        if (right) return ResizeDirection.RIGHT;
        if (top) return ResizeDirection.TOP;
        if (bottom) return ResizeDirection.BOTTOM;

        return ResizeDirection.NONE;
    }

    //I severely underestimated how hard it is to resize a window
    private void resizeWindow(int dx, int dy) {
        int newX = dragStartX;
        int newY = dragStartY;
        int newWidth = dragStartWidth;
        int newHeight = dragStartHeight;

        switch (resizeDirection) {
            case LEFT -> {
                newWidth = dragStartWidth - dx;
                newX = dragStartX + dx;
            }

            case RIGHT -> newWidth = dragStartWidth + dx;

            case TOP -> {
                newHeight = dragStartHeight - dy;
                newY = dragStartY + dy;
            }

            case BOTTOM -> newHeight = dragStartHeight + dy;

            case TOP_LEFT -> {
                newWidth = dragStartWidth - dx;
                newX = dragStartX + dx;
                newHeight = dragStartHeight - dy;
                newY = dragStartY + dy;
            }

            case TOP_RIGHT -> {
                newWidth = dragStartWidth + dx;
                newHeight = dragStartHeight - dy;
                newY = dragStartY + dy;
            }

            case BOTTOM_LEFT -> {
                newWidth = dragStartWidth - dx;
                newX = dragStartX + dx;
                newHeight = dragStartHeight + dy;
            }

            case BOTTOM_RIGHT -> {
                newWidth = dragStartWidth + dx;
                newHeight = dragStartHeight + dy;
            }

            default -> {
                return;
            }
        }

        // Keep the opposite edge anchored when reaching minimum dimensions.
        if (newWidth < MIN_WINDOW_WIDTH) {
            if (resizeDirection == ResizeDirection.LEFT || resizeDirection == ResizeDirection.TOP_LEFT || resizeDirection == ResizeDirection.BOTTOM_LEFT) {
                newX = dragStartX + dragStartWidth - MIN_WINDOW_WIDTH;
            }
            newWidth = MIN_WINDOW_WIDTH;
        }

        if (newHeight < MIN_WINDOW_HEIGHT) {
            if (resizeDirection == ResizeDirection.TOP || resizeDirection == ResizeDirection.TOP_LEFT || resizeDirection == ResizeDirection.TOP_RIGHT) {
                newY = dragStartY + dragStartHeight - MIN_WINDOW_HEIGHT;
            }
            newHeight = MIN_WINDOW_HEIGHT;
        }

        x = newX;
        y = newY;
        width = newWidth;
        height = newHeight;
    }
}