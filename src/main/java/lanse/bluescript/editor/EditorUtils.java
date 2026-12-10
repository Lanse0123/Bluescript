package lanse.bluescript.editor;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class EditorUtils {

    protected static final Color BACKGROUND = new Color(43, 43, 43);
    protected static final Color PANEL = new Color(49, 51, 53);
    protected static final Color TOOLBAR = new Color(60, 63, 65);
    protected static final Color BORDER = new Color(70, 73, 75);
    protected static final Color TEXT = new Color(220, 220, 220);
    protected static final Color MUTED = new Color(150, 150, 150);

    public static JButton createButton(String text) {
        JButton button = new JButton(text);

        button.setForeground(TEXT);
        button.setBackground(TOOLBAR);
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(BORDER), new EmptyBorder(5, 10, 5, 10)));

        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        return button;
    }
}
