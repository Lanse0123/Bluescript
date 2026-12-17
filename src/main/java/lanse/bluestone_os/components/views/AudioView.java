package lanse.bluestone_os.components.views;

import javax.sound.sampled.Clip;
import java.awt.*;

public class AudioView extends AbstractView {
    private Clip clip;
    private static final int LINE_HEIGHT = 10;

    public AudioView(Clip clip) {
        this.clip = clip;
    }

    @Override
    public void draw(Graphics2D g2d, int x, int y, int width, int height) {
        double progress = (double) clip.getMicrosecondPosition() / clip.getMicrosecondLength();
        g2d.setColor(Color.WHITE);
        g2d.setStroke(new BasicStroke(LINE_HEIGHT));
        g2d.drawLine(x, y + height / 2, (int) (x + width * progress), y + height / 2);
    }

    //TODO: on clicked: pause or resume as appropriate
}
