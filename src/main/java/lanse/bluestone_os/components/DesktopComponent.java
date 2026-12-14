package lanse.bluestone_os.components;

import lanse.bluestone_os.utils.TextureKey;

import java.awt.*;
import java.awt.image.BufferedImage;

/** Written by Lanse
 * <br><br>
 * This is like an app or folder on a desktop that can be opened or dragged or stuff**/
public class DesktopComponent extends InteractableComponent {

    protected boolean isFolder;
    public boolean isHighlighted = false;
    protected BufferedImage icon;
    protected Runnable action;

    /** If action is null, it will try to run the default BlueScript action. **/
    public DesktopComponent(String name, boolean isFolder, int centerX, int centerY, Runnable action) {
        super(30, 30, centerX, centerY, name);
        this.isFolder = isFolder;

        if (isFolder) {
            this.icon = TextureKey.getTexture("images/assets/folder.png");
        } else {
            //TODO - icon should be something else
            this.icon = TextureKey.getTexture("missing.png");
        }

        this.action = action;
    }

    @Override
    public void onClick(boolean leftOrRightClick, int count) {
        isHighlighted = true;

        if (count >= 2 && count % 2 == 0) {
            isHighlighted = false;

            if (isFolder) {
                //TODO - open folder
            } else {
                if (action != null) {
                    action.run();
                }
                else {
                    //TODO - run file
                    // If it's internal name ends in bs, have the BlueScript interpreter run that file where the base is
                    // somewhere in %appdata% for the bluestoneOS
                    // Otherwise if it is a picture, open the picture in a new WindowComponent
                    // Otherwise figure it out idk
                }
            }
        }
    }

    @Override
    public void onDrag(int mouseX, int mouseY) {
        //TODO - drag it to mouse position
    }

    @Override
    public void draw(Graphics2D g2d, int screenWidth, int screenHeight) {

        if (isHighlighted) {
            final int padding = 5;
            g2d.setColor(new Color(100, 150, 255, 90));
            g2d.fillRoundRect(x - padding, y - padding, width + padding * 2, height + padding * 2, 12, 12);
            g2d.setColor(new Color(130, 180, 255));
            g2d.setStroke(new BasicStroke(2));
            g2d.drawRoundRect(x - padding, y - padding, width + padding * 2, height + padding * 2, 12, 12);
        }

        g2d.drawImage(icon, x, y, width, height, null);
    }
}
