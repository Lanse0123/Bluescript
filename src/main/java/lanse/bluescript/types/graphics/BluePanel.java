package lanse.bluescript.types.graphics;

import lanse.bluescript.types.BlueObject;
import lanse.bluescript.types.primitives.BuiltinClassManager;

public class BluePanel extends BlueObject {

    //TODO - this is wrong
    private final javax.swing.JPanel panel;

    public BluePanel(javax.swing.JPanel panel) {
        super(BuiltinClassManager.getPanelClass());
        this.panel = panel;
    }

    public javax.swing.JPanel getJavaPanel() {
        return panel;
    }

    @Override
    public String toString() {
        return "";
    }
}