package lanse.bluestone_os.components.views;

import lanse.bluescript.editor.AirportTerminal;

import javax.swing.*;
import java.awt.*;
import java.awt.event.KeyEvent;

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