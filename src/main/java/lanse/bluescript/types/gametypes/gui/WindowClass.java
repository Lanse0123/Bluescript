package lanse.bluescript.types.gametypes.gui;

import lanse.bluescript.editor.UnlocatedBlueScriptException;
import lanse.bluescript.types.BlueClass;
import lanse.bluescript.types.BlueObject;

import javax.swing.*;
import java.util.List;

public class WindowClass extends BlueClass {
    public WindowClass() {
        super("Window", Window.class);
    }

    @Override
    public BlueObject newInstance(List<BlueObject> arguments, BlueClass subclass) throws UnlocatedBlueScriptException {
        //TODO: allow sending JInternalFrame instead?
        return new Window(this, new JFrame());
    }
}
