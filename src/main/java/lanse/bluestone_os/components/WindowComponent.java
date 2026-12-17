package lanse.bluestone_os.components;

import lanse.bluestone_os.BluestoneOS;
import lanse.bluestone_os.DesktopPanel;
import lanse.bluestone_os.utils.TextureKey;

import java.awt.*;

public class WindowComponent extends InteractableComponent {

    protected boolean isFullScreen = false;
    private static final int TITLEBAR_HEIGHT = 28;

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
        g2d.drawImage(TextureKey.getTexture("images/assets/coconut.jpg"), x, y + TITLEBAR_HEIGHT, width, height - TITLEBAR_HEIGHT, null);
    }

    protected void handleClose() {
        BluestoneOS.getDesktopPanel().removeComponent(this);
    }
}
