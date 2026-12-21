package lanse.bluescript.types.builtin;

import lanse.bluescript.BluescriptMethod;
import lanse.bluescript.types.BlueObject;
import lanse.bluescript.types.BuiltinClassManager;
import lanse.bluescript.types.builtin.numeric.BlueInt;

import javax.swing.*;
import java.awt.*;

public class Window extends BlueObject {
    private final JFrame parent;

    @BluescriptMethod
    public Window() {
        super(BuiltinClassManager.windowClass);
        //TODO: allow sending JInternalFrame instead?
        this.parent = new JFrame();

        parent.setVisible(true);
    }

    @BluescriptMethod
    public void setSize(BlueInt width, BlueInt height) {
        parent.setMinimumSize(new Dimension(width.javaIntValue(), height.javaIntValue()));
    }

    @BluescriptMethod
    public void add(JPanel panel) {
        parent.add(panel);
    }

    @Override
    public String toString() {
        return "";
    }
}
