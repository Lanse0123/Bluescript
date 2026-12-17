package lanse.bluescript.types.graphics;

import lanse.bluescript.BluescriptMethod;
import lanse.bluescript.types.BlueObject;
import lanse.bluescript.types.primitives.BuiltinClassManager;
import lanse.bluescript.types.primitives.numbers.BlueInt;
import lanse.bluescript.types.primitives.string.BlueString;
import lanse.bluestone_os.BluestoneOS;
import lanse.bluestone_os.components.WindowComponent;

public class BlueWindow extends BlueObject {

    private final WindowComponent window;

    public BlueWindow() {
        super(BuiltinClassManager.getWindowClass());
        this.window = new WindowComponent(300, 300, 300, 300, "New Window", BluestoneOS.getDesktopPanel());
        BluestoneOS.getDesktopPanel().addComponent(this.window);
    }

//    public BlueWindow(WindowComponent window) {
//        super(BuiltinClassManager.getWindowClass());
//        this.window = window;
//    }

    @BluescriptMethod
    public void setTitle(BlueString title) {
        window.name = title.toString();
    }

    @BluescriptMethod
    public void setSize(BlueInt width, BlueInt height) {
        window.width = width.javaIntValue();
        window.height = height.javaIntValue();
    }

    @BluescriptMethod
    public void setPosition(BlueInt x, BlueInt y) {
        window.x = x.javaIntValue();
        window.y = y.javaIntValue();
    }

    @BluescriptMethod
    public void maximize() {
        window.handleMaximize(false);
    }

    @BluescriptMethod
    public void minimize() {
        window.handleMinimize();
    }

    @BluescriptMethod
    public void close() {
        window.handleClose();
    }

//    @BluescriptMethod
//    public BluePanel getPanel() {
//        return new BluePanel(window.getContentPanel());
//    }


    @Override
    public String toString() {
        return "";
    }
}