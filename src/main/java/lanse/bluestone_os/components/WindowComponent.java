package lanse.bluestone_os.components;

import lanse.bluestone_os.BluestoneOS;
import lanse.bluestone_os.DesktopPanel;
import lanse.bluestone_os.components.views.AbstractView;

import java.awt.*;

public class WindowComponent extends InteractableComponent {

    protected boolean isFullScreen = false;
    private static final int TITLEBAR_HEIGHT = 28;
    private AbstractView view;

    public WindowComponent(int width, int height, int centerX, int centerY, String name, DesktopPanel parent) {
        super(width, height, centerX, centerY, name, parent);
    }

    @Override
    public void onClick(boolean leftOrRightClick, int count) {
        //TODO: only when clicking the x button
        handleClose();
    }

    @Override
    public void draw(Graphics2D g2d, int screenWidth, int screenHeight) {
        if (!isFullScreen){
            //TODO - draw window top
            g2d.setColor(Color.WHITE);
            g2d.fillRect(x, y, width, TITLEBAR_HEIGHT);
            g2d.setColor(Color.BLACK);
            String fakeButtons = "_ ⌷ ×";
            int buttonsWidth = g2d.getFontMetrics().stringWidth(fakeButtons);
            int buttonsHeight = g2d.getFontMetrics().getHeight();
            g2d.drawString(fakeButtons, x + width - buttonsWidth, y + buttonsHeight);
        }

        //TODO - draw the stuff on the window
        if (view != null) {
            view.draw(g2d, x, y + TITLEBAR_HEIGHT, width, height - TITLEBAR_HEIGHT);
        }
        else {
            g2d.fillRect(x, y + TITLEBAR_HEIGHT, width, height - TITLEBAR_HEIGHT);
        }
    }

    public void setView(AbstractView view) {
        this.view = view;
    }

    protected void handleClose() {
        BluestoneOS.getDesktopPanel().removeComponent(this);
    }
}
