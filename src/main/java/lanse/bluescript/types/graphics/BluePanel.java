package lanse.bluescript.types.graphics;

import lanse.bluescript.BluescriptMethod;
import lanse.bluescript.types.BlueObject;
import lanse.bluescript.types.primitives.BuiltinClassManager;
import lanse.bluescript.types.primitives.numbers.BlueInt;
import lanse.bluestone_os.components.views.BufferedView;

public class BluePanel extends BlueObject {

    //TODO - this is wrong
    private final BufferedView view;

    public BluePanel(BlueInt width, BlueInt height) {
        super(BuiltinClassManager.panelClass);
        this.view = new BufferedView(width.javaIntValue(), height.javaIntValue());
    }

    public BufferedView getView() {
        return view;
    }

    @BluescriptMethod
    public BlueGraphics getGraphics() {
        return new BlueGraphics(view.getGraphics());
    }

    @Override
    public String toString() {
        return "";
    }
}