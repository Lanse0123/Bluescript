package lanse.bluestone_os.components.views;

import lanse.bluestone_os.components.WindowComponent;

import java.awt.*;
import java.awt.event.KeyEvent;

public abstract class AbstractView {

    protected final WindowComponent parent;

    protected AbstractView(WindowComponent parent) {
        this.parent = parent;
    }

    public abstract void draw(Graphics2D g2d, int x, int y, int width, int height);
    public abstract void onClick(boolean leftOrRightClick, int count, int x, int y);
    public abstract void onKeyTyped(KeyEvent e);
    public abstract void onKeyPressed(KeyEvent e);
    public abstract void onKeyReleased(KeyEvent e);
    public abstract void onMousePressed(boolean leftOrRightClick, int x, int y);
    public abstract void onMouseReleased(boolean leftOrRightClick, int x, int y);
    public abstract void onMouseMoved(int x, int y);
    public abstract void onMouseDragged(int x, int y);
    public abstract void onMouseWheel(int rotation, int x, int y);

    protected void layoutRecursively(Container container) {
        container.doLayout();

        for (Component component : container.getComponents()) {
            if (component instanceof Container child) {
                layoutRecursively(child);
            }
        }
    }
}
