package lanse;

import dev.dirs.ProjectDirectories;

import java.nio.file.Path;

public class Storage {

    public static final ProjectDirectories projectDirectories = ProjectDirectories.from("dev", "Lanse", "BlueScript");

    public static final Path DATA_DIR = Path.of(projectDirectories.dataDir);

    public static final Path CONFIG_DIR = Path.of(projectDirectories.configDir);

    public static final Path DESKTOP_DIR = CONFIG_DIR.resolve("desktop");

    public static void init(){
        //loading class because of the paths, this saves from lag somehow
    }
}
