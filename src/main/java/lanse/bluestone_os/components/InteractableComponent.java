package lanse.bluestone_os.components;

import java.awt.*;

public abstract class InteractableComponent {

    protected String name;
    //TODO - internal name?
    protected int width;
    protected int height;
    protected int x;
    protected int y;
    protected boolean isDragging = false;
    protected int xBeforeDrag;
    protected int yBeforeDrag;

    public InteractableComponent(int width, int height, int x, int y, String name){
        this.name = name;
        this.width = width;
        this.height = height;
        this.x = x;
        this.y = y;
    }

    public abstract void onClick(boolean leftOrRightClick, int count);
    public abstract void onDrag(int mouseX, int mouseY);
    public abstract void draw (Graphics2D g2d, int screenWidth, int screenHeight);

    public void startDragging(){
        xBeforeDrag = x;
        yBeforeDrag = y;
    }

    public boolean overlapsPoint(int mouseX, int mouseY) {
        return mouseX >= x && mouseX <= x + width && mouseY >= y && mouseY <= y + height;
    }
}
