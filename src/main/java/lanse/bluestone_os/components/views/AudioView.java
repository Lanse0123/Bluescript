package lanse.bluestone_os.components.views;

import lanse.bluestone_os.components.WindowComponent;
import lanse.bluestone_os.sound.Audio;

import java.awt.*;
import java.awt.event.KeyEvent;

public class AudioView extends AbstractView {
    private final Audio playing;
    private static final int LINE_HEIGHT = 10;

    public AudioView(Audio playing, WindowComponent window) {
        super(window);
        //TODO: add handler when window closes so we can close the DataLine
        this.playing = playing;
    }

    @Override
    public void draw(Graphics2D g2d, int width, int height) {
        g2d.setColor(Color.WHITE);
        //noinspection SuspiciousNameCombination the stroke goes sideways, so its width is our height
        g2d.setStroke(new BasicStroke(LINE_HEIGHT));
        g2d.drawLine(0, height / 2, (int) (width * playing.percentComplete()), height / 2);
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

    //TODO: on clicked: pause or resume as appropriate
}
