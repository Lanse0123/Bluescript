package lanse.bluestone_os.components;

import lanse.bluestone_os.DesktopAppType;
import lanse.bluestone_os.DesktopPanel;

import java.awt.*;
import java.awt.event.KeyEvent;
import java.awt.image.BufferedImage;
import java.nio.file.Path;

/** Written by Lanse
 * <br><br>
 * This is like an app or folder on a desktop that can be opened or dragged or stuff**/
public class DesktopComponent extends InteractableComponent {

    public static final int ICON_SIZE = 30;
    public boolean isHighlighted = false;
    protected BufferedImage icon;
    public DesktopAppType type;

    //DesktopComponent is kinda like a pointer to an address that it can run. We sure hope the pointer address is null,
    //because that might get us a Null Pointer problem :p
    public Path address;

    public DesktopComponent(String name, int centerX, int centerY, DesktopAppType type, DesktopPanel parent, Path address) {
        super(ICON_SIZE, ICON_SIZE, centerX, centerY, name, parent);
        this.type = type;
        this.address = address;

        this.icon = type.getIcon(name, address);
    }

    @Override
    public void onClick(boolean leftOrRightClick, int count, int x, int y) {
        isHighlighted = true;

        if (!leftOrRightClick){
            parent.addComponent(new RightClickAppPopupComponent(300, 300, x, y, parent));
            return;
        }

        if (count >= 2 && count % 2 == 0) {
            isHighlighted = false;

            DesktopAppType.getAction(this);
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

        drawScaledImage(g2d, icon, x, y, width, height);

        //Overcomplex name drawing :p
        //TODO: refactor this out so FolderView can use it as well (or just make the DesktopPanel a background FolderView)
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

    public static void drawScaledImage(Graphics2D g2d, BufferedImage icon, int x, int y, int maxWidth, int maxHeight) {
        int scale = (int) (Math.sqrt(icon.getWidth() * icon.getWidth() + icon.getHeight() * icon.getHeight()) / Math.sqrt(maxWidth * maxWidth + maxHeight * maxHeight));
        int width = icon.getWidth() / scale;
        int height = icon.getHeight() / scale;
        g2d.drawImage(icon, x + (maxWidth - width) / 2, y + (maxHeight - height) / 2, width, height, null);
    }

    public Path getTargetPath() {
        return address;
    }

    @Override
    public void onMouseMove(int mouseX, int mouseY) {
        //TODO - maybe the icons can look at the mouse location or something?
    }

    @Override public void onKeyTyped(KeyEvent e) {}
    @Override public void onKeyPressed(KeyEvent e) {}
    @Override public void onKeyReleased(KeyEvent e) {}
}
