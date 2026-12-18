package lanse.bluestone_os.components.views;

import java.awt.*;
import java.awt.image.BufferedImage;

public class BufferedView extends AbstractView {
    private BufferedImage image;

    public BufferedView(int width, int height) {
        image = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
    }

    public Graphics2D getGraphics() {
        return image.createGraphics();
    }

    @Override
    public void draw(Graphics2D g2d, int x, int y, int width, int height) {
        g2d.drawImage(image, x, y, width, height, null);
    }
}
