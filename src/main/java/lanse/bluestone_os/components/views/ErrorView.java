package lanse.bluestone_os.components.views;

import lanse.bluestone_os.components.WindowComponent;
import lanse.bluestone_os.utils.gui.FormattedLine;
import lanse.bluestone_os.utils.gui.TextRenderer;

import java.awt.*;
import java.awt.event.KeyEvent;
import java.util.stream.Stream;

public class ErrorView extends AbstractView {
    public static final FormattedLine.FormatSetting HEADER_STYLE = new FormattedLine.FormatSetting(24, Font.BOLD, Color.RED);
    public static final FormattedLine.FormatSetting BODY_STYLE = new FormattedLine.FormatSetting(14, Font.BOLD, Color.RED);
    TextRenderer text;
    int prevWidth = 0;

    public ErrorView(Throwable error, WindowComponent parent) {
        super(parent);
        error.getSuppressed();
        FormattedLine header = new FormattedLine(error.getLocalizedMessage(), HEADER_STYLE, true);
        Stream<FormattedLine> causes = getCauses(error).map(cause -> new FormattedLine(cause.getLocalizedMessage(), BODY_STYLE, true));
        //TODO: handle actual tree of suppressed exceptions
        this.text = new TextRenderer(Stream.concat(Stream.of(header), causes), 5);
        text.setTextColor(Color.RED);
    }

    private static Stream<Throwable> getCauses(Throwable e) {
        if (e != null && e.getCause() != null) {
            return Stream.concat(Stream.of(e.getCause()), getCauses(e.getCause()));
        }
        else {
            return Stream.empty();
        }
    }

    @Override
    public void draw(Graphics2D g2d, int width, int height) {
        if (prevWidth != width) {
            text.size(g2d, width);
            prevWidth = width;
        }
        text.draw(g2d, 0, 0, height);
    }

    @Override
    public void onClick(boolean leftOrRightClick, int count, Point mouse) {

    }

    @Override
    public void onKeyTyped(KeyEvent e) {}

    @Override
    public void onKeyPressed(KeyEvent e) {}

    @Override
    public void onKeyReleased(KeyEvent e) {}
}
