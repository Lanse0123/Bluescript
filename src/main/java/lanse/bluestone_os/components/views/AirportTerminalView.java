package lanse.bluestone_os.components.views;

import lanse.bluescript.editor.AirportTerminal;

import javax.swing.*;
import java.awt.*;

public class AirportTerminalView extends AbstractView {

    private final AirportTerminal terminal;

    public AirportTerminalView() {
        this(new AirportTerminal());
    }

    public AirportTerminalView(AirportTerminal terminal) {
        this.terminal = terminal;
    }

    public AirportTerminal getTerminal() {
        return terminal;
    }

    @Override
    public void draw(Graphics2D g2d, int x, int y, int width, int height) {
        JPanel panel = terminal.getTerminalPanel();

        if (panel == null) {
            return;
        }

        panel.setSize(width, height);

        layoutRecursively(panel);

        Graphics2D graphics = (Graphics2D) g2d.create();

        graphics.translate(x, y);
        graphics.scale((double) width / panel.getWidth(), (double) height / panel.getHeight());

        panel.printAll(graphics);

        graphics.dispose();
    }

    private void layoutRecursively(Container container) {
        container.doLayout();

        for (Component component : container.getComponents()) {
            if (component instanceof Container child) {
                layoutRecursively(child);
            }
        }
    }
}