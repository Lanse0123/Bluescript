
package lanse.bluestone_os.components;

import lanse.bluestone_os.DesktopPanel;

import java.awt.*;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class BottomBar {

    private static final int HEIGHT = 32;
    private static final int MENU_BUTTON_WIDTH = 85;
    private static final int WINDOW_BUTTON_WIDTH = 150;
    private static final int WINDOW_BUTTON_GAP = 5;

    private int lastScreenHeight;
    private int lastScreenWidth;

    private final List<WindowComponent> windowComponentList = new ArrayList<>();

    //                                                                                hmmmmmmm aaaaaaaaaaaaaaaaaaaaaa
    private static final DateTimeFormatter TIME_FORMAT = DateTimeFormatter.ofPattern("h:mm a");

    public void draw(Graphics2D g2d, int screenWidth, int screenHeight) {
        lastScreenHeight = screenHeight;
        lastScreenWidth = screenWidth;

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

        drawWindowList(g, barY, timeX);

        g.dispose();
    }

    private void drawWindowList(Graphics2D g, int barY, int clockX) {
        int startX = MENU_BUTTON_WIDTH + 18;
        int availableWidth = clockX - startX - 12;

        if (availableWidth <= 0 || windowComponentList.isEmpty()) {
            return;
        }

        int count = windowComponentList.size();

        // Dynamically shrink buttons if there are many minimized windows.
        int buttonWidth = Math.min(WINDOW_BUTTON_WIDTH, (availableWidth - WINDOW_BUTTON_GAP * (count - 1)) / count);

        buttonWidth = Math.max(0, buttonWidth);

        if (buttonWidth < 45) {
            return;
        }

        int buttonY = barY + 3;
        int buttonHeight = HEIGHT - 6;

        Shape oldClip = g.getClip();
        g.clipRect(startX, buttonY, availableWidth, buttonHeight);

        for (int i = 0; i < count; i++) {
            WindowComponent window = windowComponentList.get(i);

            int x = startX + i * (buttonWidth + WINDOW_BUTTON_GAP);

            g.setColor(new Color(55, 70, 95));
            g.fillRoundRect(x, buttonY, buttonWidth, buttonHeight, 6, 6);
            g.setColor(new Color(85, 110, 150));
            g.drawRoundRect(x, buttonY, buttonWidth, buttonHeight, 6, 6);
            g.setColor(Color.WHITE);
            g.setFont(new Font("Arial", Font.PLAIN, 12));

            FontMetrics fm = g.getFontMetrics();
            String name = window.name;

            while (!name.isEmpty() && fm.stringWidth(name + "...") > buttonWidth - 12) {
                name = name.substring(0, name.length() - 1);
            }

            if (!name.equals(window.name)) {
                name += "...";
            }

            int textX = x + (buttonWidth - fm.stringWidth(name)) / 2;
            int textY = buttonY + (buttonHeight - fm.getHeight()) / 2 + fm.getAscent();

            g.drawString(name, textX, textY);
        }

        g.setClip(oldClip);
    }

    public void onClick(int x, int y, DesktopPanel parent) {
        int barY = lastScreenHeight - HEIGHT;

        // Check if the menu button was clicked
        if (x >= 6 && x <= 6 + MENU_BUTTON_WIDTH && y >= barY && y <= lastScreenHeight) {
            if (parent.doesntHaveMainMenuPopupAlready()) {
                parent.addComponent(new MainMenuPopupComponent(300, 300, x, y, parent));
            }

            return;
        }

        int startX = MENU_BUTTON_WIDTH + 18;

        String time = LocalTime.now().format(TIME_FORMAT);
        FontMetrics fm = parent.getFontMetrics(new Font("Arial", Font.PLAIN, 13));
        int clockX = lastScreenWidth - fm.stringWidth(time) - 14;

        int availableWidth = clockX - startX - 12;
        int count = windowComponentList.size();

        if (count == 0 || availableWidth <= 0) {
            return;
        }

        int buttonWidth = Math.min(WINDOW_BUTTON_WIDTH, (availableWidth - WINDOW_BUTTON_GAP * (count - 1)) / count);

        if (buttonWidth < 45) {
            return;
        }

        int buttonY = barY + 3;
        int buttonHeight = HEIGHT - 6;

        if (y < buttonY || y > buttonY + buttonHeight) {
            return;
        }

        for (int i = 0; i < count; i++) {
            int buttonX = startX + i * (buttonWidth + WINDOW_BUTTON_GAP);

            if (x >= buttonX && x <= buttonX + buttonWidth) {
                WindowComponent window = windowComponentList.get(i);
                window.restoreFromMinimize();
                removeWindow(window);
                return;
            }
        }
    }

    public boolean overlapsPoint(int mouseY, int screenHeight) {
        return mouseY >= screenHeight - HEIGHT && mouseY <= screenHeight;
    }

    public void addWindow(WindowComponent windowComponent) {
        if (!windowComponentList.contains(windowComponent)) {
            windowComponentList.add(windowComponent);
        }
    }

    public void removeWindow(WindowComponent windowComponent) {
        windowComponentList.remove(windowComponent);
    }
}
