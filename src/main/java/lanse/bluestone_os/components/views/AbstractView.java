package lanse.bluestone_os.components.views;

import java.awt.*;

public abstract class AbstractView {
    public abstract void draw(Graphics2D g2d, int x, int y, int width, int height);

    protected void layoutRecursively(Container container) {
        container.doLayout();

        for (Component component : container.getComponents()) {
            if (component instanceof Container child) {
                layoutRecursively(child);
            }
        }
    }
}
