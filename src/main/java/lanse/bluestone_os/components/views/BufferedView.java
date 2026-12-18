package lanse.bluestone_os.components.views;

import java.awt.*;
import java.awt.event.KeyEvent;
import java.awt.image.BufferedImage;

public class BufferedView extends AbstractView {
    private BufferedImage image;

    public BufferedView(int width, int height) {
        super(null);
        image = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
    }

    public Graphics2D getGraphics() {
        return image.createGraphics();
    }

    @Override
    public void draw(Graphics2D g2d, int x, int y, int width, int height) {
        g2d.drawImage(image, x, y, width, height, null);
    }

    @Override
    public void onClick(boolean leftOrRightClick, int count, int x, int y) {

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

    @Override
    public void onMousePressed(boolean leftOrRightClick, int x, int y) {

    }

    @Override
    public void onMouseReleased(boolean leftOrRightClick, int x, int y) {

    }

    @Override
    public void onMouseMoved(int x, int y) {

    }

    @Override
    public void onMouseDragged(int x, int y) {

    }

    @Override
    public void onMouseWheel(int rotation, int x, int y) {

    }
}
