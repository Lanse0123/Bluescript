package lanse.bluestone_os.components.views;

import java.awt.Graphics2D;

public abstract class AbstractView {
    public abstract void draw(Graphics2D g2d, int x, int y, int width, int height);
}
