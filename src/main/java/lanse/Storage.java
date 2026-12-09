package lanse;

import dev.dirs.ProjectDirectories;

public class Storage {

    public static final ProjectDirectories projectDirectories = ProjectDirectories.from("dev", "Lanse", "BlueScript");

    public static final String dataDir = projectDirectories.dataDir;

    public static void init(){
        //loading class because of the paths, this saves from lag somehow
    }
}
