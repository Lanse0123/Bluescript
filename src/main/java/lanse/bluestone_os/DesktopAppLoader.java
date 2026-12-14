package lanse.bluestone_os;

import lanse.bluestone_os.components.DesktopComponent;

public class DesktopAppLoader {

    public static void loadApps(DesktopPanel parent){
        parent.addComponent(new DesktopComponent("Trash", false, 10, 10, null));
        parent.addComponent(new DesktopComponent("Kernal", false, 10, 60, null));
        parent.addComponent(new DesktopComponent("BS Editor", false, 10, 110, null));
        parent.addComponent(new DesktopComponent("Tome", false, 10, 160, null));
        parent.addComponent(new DesktopComponent("Paint", false, 10, 210, null));
        parent.addComponent(new DesktopComponent("Task Overseer", false, 10, 260, null));
        parent.addComponent(new DesktopComponent("Bonknet", false, 10, 310, null));
        parent.addComponent(new DesktopComponent("Calculator", false, 10, 360, null));
        parent.addComponent(new DesktopComponent("Picture Tool", false, 10, 410, null));

        //TODO - load user apps

        //TODO - load all positions the apps were moved to by the user
    }
}
