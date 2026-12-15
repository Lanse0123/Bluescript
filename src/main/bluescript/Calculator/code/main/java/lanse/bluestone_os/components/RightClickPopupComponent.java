
package lanse.bluestone_os.components;

import lanse.bluestone_os.BluestoneOS;
import lanse.bluestone_os.DesktopPanel;

import java.util.List;

import static lanse.bluestone_os.DesktopAppTypes.BUILT_IN;

public class RightClickPopupComponent extends PopupComponent {

    //TODO - add more options or something
    public RightClickPopupComponent(int width, int height, int centerX, int centerY, DesktopPanel parent) {
        super(width, height, centerX, centerY, "Right Click", parent, List.of(
                new PopupOption("New Folder", () -> parent.addComponent(new DesktopComponent("New Folder", true, centerX, centerY, BUILT_IN,null, parent))),
                new PopupOption("New File", () -> parent.addComponent(new DesktopComponent("New File", false, centerX, centerY, BUILT_IN,null, parent))),
                new PopupOption("Shut Down", BluestoneOS::shutdown)
        ));
    }
}
