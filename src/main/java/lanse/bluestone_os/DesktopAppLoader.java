package lanse.bluestone_os;

import lanse.bluestone_os.components.DesktopComponent;

import static lanse.bluestone_os.DesktopAppTypes.BUILT_IN;

public class DesktopAppLoader {

    //TODO - we should not allow the user to rename built in files that run java code
    public static void loadApps(DesktopPanel parent){
        if (BlueDesktop.loadDesktopApps(parent)) return;

        //TODO - open trash
        parent.addComponent(new DesktopComponent("Trash", false, 50, 10, BUILT_IN, null, parent));

        //TODO - should open a window that brings you to a Sentient Popcorn Kernel
        parent.addComponent(new DesktopComponent("Kernel", false, 50, 80, BUILT_IN, null, parent));

        //TODO - parent should be this desktopPanel
        parent.addComponent(new DesktopComponent("BS Editor", false, 50, 150, BUILT_IN,null, parent));

        //TODO - open Notepad but its like an old scroll / tome
        parent.addComponent(new DesktopComponent("Tome", false, 50, 220, BUILT_IN,null, parent));

        //TODO - idk
        parent.addComponent(new DesktopComponent("Paint", false, 50, 290, BUILT_IN,null, parent));

        //TODO - this will be similar to flame graph, but stronger. It will be able to end BlueScript Interpreters
        parent.addComponent(new DesktopComponent("Task Overseer", false, 50, 360, BUILT_IN,null, parent));

        //TODO - open bonknet
        parent.addComponent(new DesktopComponent("Bonknet", false, 50, 430, BUILT_IN,null, parent));

        //TODO - make this in BlueScript
        parent.addComponent(new DesktopComponent("Calculator", false, 50, 500, BUILT_IN,null, parent));

        //TODO - Copy Snipping tool
        parent.addComponent(new DesktopComponent("Picture Tool", false, 50, 570, BUILT_IN,null, parent));

        //TODO - make games in blueScript
        parent.addComponent(new DesktopComponent("Classic Games", true, 50, 630, BUILT_IN,null, parent));

        //TODO - load user apps

        //TODO - load all positions the apps were moved to by the user
    }
}
