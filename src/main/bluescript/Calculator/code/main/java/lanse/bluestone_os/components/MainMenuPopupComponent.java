
package lanse.bluestone_os.components;

import lanse.bluestone_os.BluestoneOS;
import lanse.bluestone_os.DesktopPanel;

import java.util.List;

public class MainMenuPopupComponent extends PopupComponent {

    //TODO - add more options or something
    public MainMenuPopupComponent(int width, int height, int centerX, int centerY, DesktopPanel parent) {
        super(width, height, centerX, centerY, "Main Menu", parent, List.of(
                new PopupOption("Shut Down", BluestoneOS::shutdown)
        ));
    }
}
