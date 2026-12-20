package lanse.bluestone_os.components.views;

import lanse.bluescript.editor.AirportTerminal;
import lanse.bluestone_os.components.WindowComponent;

import javax.swing.*;
import java.awt.*;
import java.awt.event.KeyEvent;

public class AirportTerminalView extends AbstractView {

    private final AirportTerminal terminal;

    public AirportTerminalView(WindowComponent window) {
        this(new AirportTerminal(), window);
    }

    public AirportTerminalView(AirportTerminal terminal, WindowComponent window) {
        super(window);
        this.terminal = terminal;
    }

    public AirportTerminal getTerminal() {
        return terminal;
    }

    @Override
    public void draw(Graphics2D g2d, int width, int height) {
        JPanel panel = terminal.getTerminalPanel();

        if (panel == null) {
            return;
        }

        panel.setSize(width, height);

        layoutRecursively(panel);

        Graphics2D graphics = (Graphics2D) g2d.create();

        graphics.scale((double) width / panel.getWidth(), (double) height / panel.getHeight());

        panel.printAll(graphics);

        graphics.dispose();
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

    @Override
    public void onMouseWheel(int rotation, Point mouse) {
        //TODO: make extend ScrollableView or something so we don't have to manually do the scrollOffset logic again
    }
}