package lanse.bluestone_os.components;

import lanse.bluestone_os.DesktopAppTypes;
import lanse.bluestone_os.DesktopPanel;
import lanse.bluestone_os.utils.TextureKey;

import java.awt.*;
import java.awt.image.BufferedImage;

/** Written by Lanse
 * <br><br>
 * This is like an app or folder on a desktop that can be opened or dragged or stuff**/
public class DesktopComponent extends InteractableComponent {

    public boolean isFolder;
    public boolean isHighlighted = false;
    protected BufferedImage icon;
    protected Runnable action;
    public DesktopAppTypes type;

    /**
     * If action is null, it will try to run the default BlueScript action.
     **/
    public DesktopComponent(String name, boolean isFolder, int centerX, int centerY, DesktopAppTypes type, Runnable action, DesktopPanel parent) {
        super(30, 30, centerX, centerY, name, parent);
        this.isFolder = isFolder;
        this.type = type;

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

        if (!leftOrRightClick){
            parent.addComponent(new RightClickAppPopupComponent(300, 300, x, y, parent));
            return;
        }

        if (count >= 2 && count % 2 == 0) {
            isHighlighted = false;

            if (isFolder) {
                //TODO - open folder
            } else {
                if (action != null) {
                    action.run();
                } else {
                    Runnable runny = DesktopAppTypes.getAction(type, name);
                    if (runny != null){
                        runny.run();
                        return;
                    }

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

        //Overcomplex name drawing :p
        String name = this.name;
        Font originalFont = g2d.getFont();
        Font nameFont = originalFont.deriveFont(Font.PLAIN, 12f);
        g2d.setFont(nameFont);
        FontMetrics metrics = g2d.getFontMetrics();
        int textWidth = metrics.stringWidth(name);
        int textX = x + (width - textWidth) / 2;
        int textY = y + height + metrics.getHeight() + 4;
        g2d.setColor(new Color(0, 0, 0, 160));
        g2d.drawString(name, textX + 1, textY + 1);
        g2d.setColor(Color.WHITE);
        g2d.drawString(name, textX, textY);
        g2d.setFont(originalFont);
    }
}
