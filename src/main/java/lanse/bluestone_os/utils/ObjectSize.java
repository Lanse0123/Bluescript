package lanse.bluestone_os.utils;

import org.openjdk.jol.info.GraphLayout;

public class ObjectSize {

    //TODO - this is probably wrong and should be removed
    public static String of(Object object){
        long bytes = GraphLayout.parseInstance(object).totalSize();
        if (bytes < 1024) return bytes + " B";
        if (bytes < 1024 * 1024) return String.format("%.2f KB", bytes / 1024.0);
        return String.format("%.2f MB", bytes / (1024.0 * 1024.0));
    }
}
