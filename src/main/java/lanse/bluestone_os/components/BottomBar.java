
package lanse.bluestone_os.components;

import lanse.bluestone_os.DesktopPanel;

import java.awt.*;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

public class BottomBar {

    private final int HEIGHT = 32;
    private final int MENU_BUTTON_WIDTH = 85;

    private int lastScreenHeight;

    //                                                                                hmmmmmmm aaaaaaaaaaaaaaaaaaaaaa
    private static final DateTimeFormatter TIME_FORMAT = DateTimeFormatter.ofPattern("h:mm a");

    public void draw(Graphics2D g2d, int screenWidth, int screenHeight) {
        lastScreenHeight = screenHeight;

        Graphics2D g = (Graphics2D) g2d.create();

        int barY = screenHeight - HEIGHT;

        // Draw background
        g.setColor(new Color(35, 35, 42));
        g.fillRect(0, barY, screenWidth, HEIGHT);

        // Draw top border
        g.setColor(new Color(65, 65, 75));
        g.drawLine(0, barY, screenWidth, barY);

        // Draw menu button
        int buttonX = 6;
        int buttonY = barY + 3;
        int buttonHeight = HEIGHT - 6;

        g.setColor(new Color(65, 85, 120));
        g.fillRoundRect(buttonX, buttonY, MENU_BUTTON_WIDTH, buttonHeight, 6, 6);

        g.setColor(Color.WHITE);
        g.setFont(new Font("Arial", Font.BOLD, 13));

        String menuText = "Menu";
        FontMetrics fm = g.getFontMetrics();

        int textX = buttonX + (MENU_BUTTON_WIDTH - fm.stringWidth(menuText)) / 2;
        int textY = buttonY + (buttonHeight - fm.getHeight()) / 2 + fm.getAscent();

        g.drawString(menuText, textX, textY);

        String time = LocalTime.now().format(TIME_FORMAT);

        g.setFont(new Font("Arial", Font.PLAIN, 13));
        fm = g.getFontMetrics();

        int timeX = screenWidth - fm.stringWidth(time) - 14;
        int timeY = barY + (HEIGHT - fm.getHeight()) / 2 + fm.getAscent();

        g.setColor(Color.WHITE);
        g.drawString(time, timeX, timeY);

        g.dispose();
    }

    public void onClick(int x, int y, DesktopPanel parent) {
        int barY = lastScreenHeight - HEIGHT;

        // Check if the menu button was clicked
        if (x >= 6 && x <= 6 + MENU_BUTTON_WIDTH && y >= barY && y <= lastScreenHeight) {
            if (parent.doesntHaveMainMenuPopupAlready()) {
                parent.addComponent(new MainMenuPopupComponent(300, 300, x, y, parent));
            }
        }
    }

    public boolean overlapsPoint(int mouseY, int screenHeight) {
        return mouseY >= screenHeight - HEIGHT && mouseY <= screenHeight;
    }
}
