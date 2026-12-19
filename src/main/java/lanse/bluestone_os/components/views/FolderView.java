package lanse.bluestone_os.components.views;

import lanse.bluestone_os.DesktopAppType;
import lanse.bluestone_os.components.DesktopComponent;
import lanse.bluestone_os.components.WindowComponent;

import java.awt.*;
import java.awt.event.KeyEvent;
import java.awt.image.BufferedImage;
import java.io.File;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.List;

public class FolderView extends AbstractView {
    private final List<Path> children;
    private int scrollOffset = 0;

    public FolderView(Path path, WindowComponent parent) {
        super(parent);
        children = Arrays.stream(path.toFile().listFiles()).map(File::toPath).toList();
    }

    @Override
    public void draw(Graphics2D g2d, int x, int y, int width, int height) {
        final int PADDING = 10;
        int curX = x + PADDING;
        int curY = y + PADDING - scrollOffset;
        for (Path child : children) {
            if (curY >= y) {
                DesktopAppType type = DesktopAppType.getType(child);
                BufferedImage icon = type.getIcon(child.getFileName().toString(), child);
                DesktopComponent.drawScaledImage(g2d, icon, curX, curY, DesktopComponent.ICON_SIZE, DesktopComponent.ICON_SIZE);
                //TODO: draw name
            }
            curX += DesktopComponent.ICON_SIZE + PADDING;
            if (curX + DesktopComponent.ICON_SIZE + PADDING >= x + width) {
                curX = x + PADDING;
                curY += DesktopComponent.ICON_SIZE + PADDING;
            }
            if (curY + DesktopComponent.ICON_SIZE >= y + height) {
                return;
            }
        }
    }

    @Override
    public void onClick(boolean leftOrRightClick, int count, int x, int y) {

    }

    @Override
    public void onKeyTyped(KeyEvent e) {

    }

    @Override
    public void onKeyPressed(KeyEvent e) {

    }

    @Override
    public void onKeyReleased(KeyEvent e) {

    }

    @Override
    public void onMousePressed(boolean leftOrRightClick, int x, int y) {

    }

    @Override
    public void onMouseReleased(boolean leftOrRightClick, int x, int y) {

    }

    @Override
    public void onMouseMoved(int x, int y) {

    }

    @Override
    public void onMouseDragged(int x, int y) {

    }

    @Override
    public void onMouseWheel(int rotation, int x, int y) {
        //TODO: calculate max scroll from number of lines
        scrollOffset = Math.clamp(scrollOffset + rotation, 0, 10000);
    }
}
