package lanse.bluestone_os.components;

import lanse.bluestone_os.DesktopPanel;

import java.awt.*;
import java.awt.event.KeyEvent;

public abstract class InteractableComponent {

    public String name;
    //TODO - internal name?
    public int width;
    public int height;
    public int x;
    public int y;
    protected boolean isDragging = false;
    protected Point posBeforeDrag;
    protected int dragOffsetX;
    protected int dragOffsetY;
    protected boolean isDraggable = true;
    protected final DesktopPanel parent;

    public InteractableComponent(int width, int height, int x, int y, String name, DesktopPanel parent){
        this.name = name;
        this.width = width;
        this.height = height;
        this.x = x;
        this.y = y;
        this.parent = parent;
    }

    public abstract void onClick(boolean leftOrRightClick, int count, Point mouse);
    public abstract void draw (Graphics2D g2d, int screenWidth, int screenHeight);
    public abstract void onMouseMove(int mouseX, int mouseY);
    public abstract void onKeyTyped(KeyEvent e);
    public abstract void onKeyPressed(KeyEvent e);
    public abstract void onKeyReleased(KeyEvent e);

    public void startDragging(int mouseX, int mouseY, Point mouse) {
        posBeforeDrag = mouse;

        dragOffsetX = mouseX - x;
        dragOffsetY = mouseY - y;

        isDragging = true;
    }

    public void stopDragging() {
        isDragging = false;

        if (this instanceof DesktopComponent){
            //TODO - if it overlaps with the trash component, move it to the trash
        }
    }

    public void onDrag(Point mouse) {
        if (!isDragging) {
            return;
        }

        x = mouse.x - dragOffsetX;
        y = mouse.y - dragOffsetY;
    }

    public boolean overlapsPoint(int mouseX, int mouseY) {
        return mouseX >= x && mouseX <= x + width && mouseY >= y && mouseY <= y + height;
    }

    public boolean overlapsPoint(Point mouse) {
        return mouse.x >= x && mouse.x <= x + width && mouse.y >= y && mouse.y <= y + height;
    }

    public boolean isDraggable() {
        return isDraggable;
    }
}
