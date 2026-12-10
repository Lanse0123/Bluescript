package lanse.bluestone_os.components;

import java.awt.*;

public class WindowComponent extends InteractableComponent {

    protected boolean isFullScreen = false;

    public WindowComponent(int width, int height, int centerX, int centerY, String name) {
        super(width, height, centerX, centerY, name);
    }

    @Override
    public void onClick(boolean leftOrRightClick, int count) {

    }

    @Override
    public void onDrag(int mouseX, int mouseY) {

    }

    @Override
    public void draw(Graphics2D g2d, int screenWidth, int screenHeight) {
        if (!isFullScreen){
            //TODO - draw window top
        }

        //TODO - draw the stuff on the window
    }
}
