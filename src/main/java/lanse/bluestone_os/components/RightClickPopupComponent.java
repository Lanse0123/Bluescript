
package lanse.bluestone_os.components;

import lanse.Storage;
import lanse.bluestone_os.BluestoneOS;
import lanse.bluestone_os.DesktopPanel;
import lanse.bluestone_os.components.views.FolderView;

import java.util.List;

import static lanse.bluestone_os.DesktopAppType.BUILT_IN;

public class RightClickPopupComponent extends PopupComponent {

    //TODO - add more options or something
    public RightClickPopupComponent(int width, int height, int centerX, int centerY, DesktopPanel parent) {
        super(width, height, centerX, centerY, "Right Click", parent, List.of(
                new PopupOption("Open", () -> {
                    WindowComponent window = new WindowComponent(300, 300, centerX, centerY, "Desktop", parent);
                    FolderView view = new FolderView(Storage.DESKTOP_DIR, window);
                    window.setView(view);
                    parent.addComponent(window);
                }),
                new PopupOption("New Folder", () -> parent.addComponent(new DesktopComponent("New Folder", centerX, centerY, BUILT_IN, parent, null))),
                new PopupOption("New File", () -> parent.addComponent(new DesktopComponent("New File", centerX, centerY, BUILT_IN, parent, null))),
                new PopupOption("Shut Down", BluestoneOS::shutdown)
        ));
    }
}
