package lanse.bluestone_os.components.views;

import lanse.bluestone_os.components.WindowComponent;

import java.awt.*;
import java.awt.event.KeyEvent;

public abstract class AbstractView {

    protected final WindowComponent parent;

    protected AbstractView(WindowComponent parent) {
        this.parent = parent;
    }

    public abstract void draw(Graphics2D g2d, int width, int height);
    public abstract void onClick(boolean leftOrRightClick, int count, Point mouse);
    public abstract void onKeyTyped(KeyEvent e);
    public abstract void onKeyPressed(KeyEvent e);
    public abstract void onKeyReleased(KeyEvent e);
    //TODO: how can we call these separately from onMouseDragged, if at all?
    public void onMousePressed(boolean leftOrRightClick, int x, int y) {}
    public void onMouseReleased(boolean leftOrRightClick, int x, int y) {}
    public void onMouseMoved(Point mouse) {}
    public void onMouseDragged(Point mouse) {}
    //Finish (x, y) -> Point refactor
    public void onMouseWheel(int rotation, Point mouse) {}

    protected void layoutRecursively(Container container) {
        container.doLayout();

        for (Component component : container.getComponents()) {
            if (component instanceof Container child) {
                layoutRecursively(child);
            }
        }
    }
}
