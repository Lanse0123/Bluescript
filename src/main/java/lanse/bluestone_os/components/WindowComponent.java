package lanse.bluestone_os.components;

import javax.swing.*;
import java.awt.*;

public class WindowComponent extends JInternalFrame {

    protected boolean isFullScreen = false;

    public WindowComponent(int width, int height, int centerX, int centerY, String name) {
        super(name, true, true, true);
        setIconifiable(true);
        setMinimumSize(new Dimension(width, height));
        setLocation(centerX - width / 2, centerY - height / 2);
        setVisible(true);
    }
}
