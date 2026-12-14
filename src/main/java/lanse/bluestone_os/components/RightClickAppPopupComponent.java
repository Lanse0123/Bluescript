
package lanse.bluestone_os.components;

import lanse.bluestone_os.DesktopPanel;

import java.util.List;

public class RightClickAppPopupComponent extends PopupComponent {

    //TODO - add more options or something (also fix Duplicate, it is wrong)
    public RightClickAppPopupComponent(int width, int height, int centerX, int centerY, DesktopPanel parent) {
        super(width, height, centerX, centerY, "Right Click", parent, List.of(
                new PopupOption("New Folder", () -> parent.addComponent(new DesktopComponent("Rename", true, centerX, centerY, null, parent))),
                new PopupOption("New File", () -> parent.addComponent(new DesktopComponent("Delete", false, centerX, centerY, null, parent))),
                new PopupOption("Duplicate", () -> parent.addComponent(new DesktopComponent("Duplicate", false, centerX, centerY, null, parent)))
        ));
    }
}
