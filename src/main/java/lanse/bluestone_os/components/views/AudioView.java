package lanse.bluestone_os.components.views;

import lanse.bluestone_os.components.WindowComponent;

import javax.sound.sampled.Clip;
import java.awt.*;
import java.awt.event.KeyEvent;

public class AudioView extends AbstractView {
    private Clip clip;
    private static final int LINE_HEIGHT = 10;

    public AudioView(Clip clip, WindowComponent window) {
        super(window);
        this.clip = clip;
    }

    @Override
    public void draw(Graphics2D g2d, int x, int y, int width, int height) {
        double progress = (double) clip.getMicrosecondPosition() / clip.getMicrosecondLength();
        g2d.setColor(Color.WHITE);
        g2d.setStroke(new BasicStroke(LINE_HEIGHT));
        g2d.drawLine(x, y + height / 2, (int) (x + width * progress), y + height / 2);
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

    //TODO: on clicked: pause or resume as appropriate
}
