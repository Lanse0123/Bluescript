package lanse.bluestone_os.components;

import java.awt.*;

public abstract class InteractableComponent {

    protected String name;
    //TODO - internal name?
    public int width;
    public int height;
    public int x;
    public int y;
    protected boolean isDragging = false;
    protected int xBeforeDrag;
    protected int yBeforeDrag;
    protected int dragOffsetX;
    protected int dragOffsetY;
    protected boolean isDraggable = true;

    public InteractableComponent(int width, int height, int x, int y, String name){
        this.name = name;
        this.width = width;
        this.height = height;
        this.x = x;
        this.y = y;
    }

    public abstract void onClick(boolean leftOrRightClick, int count);
    public abstract void draw (Graphics2D g2d, int screenWidth, int screenHeight);

    public void startDragging(int mouseX, int mouseY) {
        xBeforeDrag = x;
        yBeforeDrag = y;

        dragOffsetX = mouseX - x;
        dragOffsetY = mouseY - y;

        isDragging = true;
    }

    public void stopDragging() {
        isDragging = false;
    }

    public void onDrag(int mouseX, int mouseY) {
        if (!isDragging) {
            return;
        }

        x = mouseX - dragOffsetX;
        y = mouseY - dragOffsetY;
    }

    public boolean overlapsPoint(int mouseX, int mouseY) {
        return mouseX >= x && mouseX <= x + width && mouseY >= y && mouseY <= y + height;
    }

    public boolean isDraggable() {
        return isDraggable;
    }
}
