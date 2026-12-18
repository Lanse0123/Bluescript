package lanse.bluestone_os.components.views;

import lanse.bluescript.Main;
import lanse.bluescript.editor.BlueScriptEditor; // Adjust package if necessary.
import lanse.bluestone_os.BluestoneOS;

import javax.swing.*;
import java.awt.*;
import java.util.Optional;

public class EditorView extends AbstractView {

    private final BlueScriptEditor editor;

    public EditorView() {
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
}