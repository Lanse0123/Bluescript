package lanse.bluestone_os.components.views;

import lanse.bluescript.Main;
import lanse.bluescript.editor.BlueScriptEditor; // Adjust package if necessary.
import lanse.bluestone_os.BluestoneOS;
import lanse.bluestone_os.components.WindowComponent;

import javax.swing.*;
import java.awt.*;
import java.awt.event.InputEvent;
import java.awt.event.KeyEvent;
import java.awt.event.MouseEvent;
import java.util.Optional;

public class EditorView extends AbstractView {

    private final BlueScriptEditor editor;

    private Component pressedComponent;
    private Component keyboardTarget;

    public EditorView(WindowComponent window) {
        super(window);
        editor = Main.blueScriptEditor;

        editor.openEditor(BluestoneOS.getDesktopPanel(), Optional.of(Main.interpreter.getProgramPath(Main.scriptID)), false);
    }

    public BlueScriptEditor getEditor() {
        return editor;
    }

    @Override
    public void draw(Graphics2D g2d, int x, int y, int width, int height) {
        JPanel panel = editor.getEditorPanel();

        if (panel == null) {
            return;
        }

        Graphics2D graphics = (Graphics2D) g2d.create();

        try {
            graphics.translate(x, y);
            graphics.clipRect(0, 0, width, height);

            panel.setSize(width, height);
            layoutRecursively(panel);

            panel.printAll(graphics);
        } finally {
            graphics.dispose();
        }
    }

    @Override
    public void onClick(boolean leftOrRightClick, int count, int x, int y) {
        JPanel panel = editor.getEditorPanel();

        if (panel == null) {
            return;
        }

        int button = leftOrRightClick ? MouseEvent.BUTTON1 : MouseEvent.BUTTON3;

        SwingUtilities.invokeLater(() -> {
            Component target = SwingUtilities.getDeepestComponentAt(panel, x, y);

            if (target == null) {
                return;
            }

            pressedComponent = target;
            Component focusTarget = target;
            while (focusTarget != null && !focusTarget.isFocusable()) {
                focusTarget = focusTarget.getParent();
            }

            if (focusTarget != null) {
                keyboardTarget = focusTarget;
                focusTarget.requestFocusInWindow();
            }

            dispatchMouseEvent(target, MouseEvent.MOUSE_PRESSED, x, y, count, button);
            dispatchMouseEvent(target, MouseEvent.MOUSE_RELEASED, x, y, count, button);
            dispatchMouseEvent(target, MouseEvent.MOUSE_CLICKED, x, y, count, button);

            pressedComponent = null;
        });
    }

    @Override
    public void onKeyTyped(KeyEvent e) {
        dispatchKeyEvent(e);
    }

    @Override
    public void onKeyPressed(KeyEvent e) {
        dispatchKeyEvent(e);
    }

    @Override
    public void onKeyReleased(KeyEvent e) {
        dispatchKeyEvent(e);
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

    private void dispatchMouseEvent(Component target, int eventID, int x, int y, int clickCount, int button) {
        JPanel panel = editor.getEditorPanel();

        if (panel == null || target == null) {
            return;
        }

        Point point = SwingUtilities.convertPoint(panel, x, y, target);

        int modifiers = 0;
        if (eventID == MouseEvent.MOUSE_PRESSED) {
            modifiers |= button == MouseEvent.BUTTON1 ? InputEvent.BUTTON1_DOWN_MASK : InputEvent.BUTTON3_DOWN_MASK;
        }

        MouseEvent event = new MouseEvent(target, eventID, System.currentTimeMillis(), modifiers, point.x, point.y, clickCount, false, button);

        target.dispatchEvent(event);
    }

    private void dispatchKeyEvent(KeyEvent e) {
        if (keyboardTarget == null) {
            return;
        }

        SwingUtilities.invokeLater(() -> {
            KeyEvent event = new KeyEvent(keyboardTarget, e.getID(), e.getWhen(), e.getModifiersEx(), e.getKeyCode(), e.getKeyChar(), e.getKeyLocation());
            keyboardTarget.dispatchEvent(event);
        });
    }
}