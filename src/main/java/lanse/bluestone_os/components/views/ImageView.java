package lanse.bluestone_os.components.views;

import java.awt.Graphics2D;
import java.awt.image.BufferedImage;

public class ImageView extends AbstractView {
    private final BufferedImage image;
    public ImageView(BufferedImage image) {
        this.image = image;
    }

    @Override
    public void draw(Graphics2D g2d, int x, int y, int width, int height) {
        g2d.drawImage(image, x, y, width, height, null);
    }
}
