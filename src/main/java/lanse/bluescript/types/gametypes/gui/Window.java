package lanse.bluescript.types.gametypes.gui;

import lanse.bluescript.types.BlueClass;
import lanse.bluescript.types.BlueObject;
import lanse.bluescript.types.primitives.numbers.I32;

import javax.swing.*;
import java.awt.*;

public class Window extends BlueObject {
    private final JPanel panel;
    private final JFrame parent;

    public Window(BlueClass clazz, JFrame parent) {
        super(clazz);
        this.parent = parent;

        panel = new JPanel();
        panel.setVisible(true);

        parent.add(panel);
        parent.setVisible(true);
    }

    public void setMinimumSize(I32 width, I32 height) {
        parent.setMinimumSize(new Dimension(width.javaIntValue(), height.javaIntValue()));
    }

    @Override
    public String toString() {
        return "";
    }
}
