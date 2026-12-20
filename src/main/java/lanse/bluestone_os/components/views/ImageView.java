package lanse.bluestone_os.components.views;

import lanse.bluestone_os.components.WindowComponent;

import java.awt.*;
import java.awt.event.KeyEvent;
import java.awt.image.BufferedImage;

public class ImageView extends AbstractView {
    private final BufferedImage image;

    public ImageView(BufferedImage image, WindowComponent window) {
        super(window);
        this.image = image;
    }

    @Override
    public void draw(Graphics2D g2d, int width, int height) {
        g2d.drawImage(image, 0, 0, width, height, null);
    }

    @Override
    public void onClick(boolean leftOrRightClick, int count, Point mouse) {

    }

    @Override
    public void onKeyTyped(KeyEvent e) {

    }

    @Override
    public void onKeyPressed(KeyEvent e) {

    }

    @Override
    public void onKeyReleased(KeyEvent e) {

    }

}
