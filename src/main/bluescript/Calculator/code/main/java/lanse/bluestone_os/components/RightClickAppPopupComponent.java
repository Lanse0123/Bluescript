
package lanse.bluestone_os.components;

import lanse.bluestone_os.DesktopPanel;

import java.util.List;

import static lanse.bluestone_os.DesktopAppTypes.BUILT_IN;

public class RightClickAppPopupComponent extends PopupComponent {

    //TODO - add more options or something (also fix Duplicate, it is wrong)
    public RightClickAppPopupComponent(int width, int height, int centerX, int centerY, DesktopPanel parent) {
        super(width, height, centerX, centerY, "Right Click", parent, List.of(
                new PopupOption("Rename", () -> {}),
                new PopupOption("Delete", () -> {}),
                new PopupOption("Duplicate", () -> parent.addComponent(new DesktopComponent("Duplicate", false, centerX, centerY, BUILT_IN,null, parent)))
        ));
    }
}
