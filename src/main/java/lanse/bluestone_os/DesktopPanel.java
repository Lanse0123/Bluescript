package lanse.bluestone_os;

import lanse.Storage;
import lanse.bluestone_os.components.*;
import lanse.bluestone_os.utils.FPSCounter;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.logging.Logger;
import java.util.stream.Stream;

import static java.util.logging.Level.WARNING;

public class DesktopPanel extends JPanel implements MouseWheelListener, MouseListener, MouseMotionListener, KeyListener {

    //This is just GamePanel but renamed

    private BufferedImage backgroundImage;
    private final List<InteractableComponent> components = new ArrayList<>();
    public InteractableComponent mostRecentlyInteractedComponent = null;
    public int clickCount = 0;
    private final BottomBar bottomBar = new BottomBar();
    private InteractableComponent draggingComponent = null;

    public DesktopPanel() {
        backgroundImage = DesktopStorage.getDesktopBackgroundImage();
        setBackground(Color.BLACK);
        DefaultDesktopAppLoader.loadApps(this);
        updateDesktop();

        //TODO - make reloadable
        new Timer(1000 / FPSCounter.FRAMES_PER_SECCOND, _ -> repaint()).start();

        addMouseWheelListener(this);
        addMouseListener(this);
        addMouseMotionListener(this);
        addKeyListener(this);
        setFocusTraversalKeysEnabled(false); //bizarre fix for TAB for chat for command for hint autocomplete

        setFocusable(true);
        requestFocus();
        requestFocusInWindow();
    }

    public void addComponent(InteractableComponent component){
        components.add(component);
    }

    public void removeComponent(InteractableComponent component){
        components.remove(component);
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        if (backgroundImage != null) {
            g.drawImage(backgroundImage, 0, 0, getWidth(), getHeight(), null);
        }

        Graphics2D g2d = (Graphics2D) g;
        int screenWidth = getWidth();
        int screenHeight = getHeight();

        for (InteractableComponent component : components){
            component.draw(g2d, screenWidth, screenHeight);
        }

        bottomBar.draw(g2d, screenWidth, screenHeight);
    }

    @Override
    public void keyTyped(KeyEvent e) {
        if (mostRecentlyInteractedComponent != null){
            mostRecentlyInteractedComponent.onKeyTyped(e);
        }
    }

    @Override
    public void keyPressed(KeyEvent e) {
        if (mostRecentlyInteractedComponent != null){
            mostRecentlyInteractedComponent.onKeyPressed(e);
        }
    }

    @Override
    public void keyReleased(KeyEvent e) {
        if (mostRecentlyInteractedComponent != null){
            mostRecentlyInteractedComponent.onKeyReleased(e);
        }
    }

    @Override
    public void mouseClicked(MouseEvent e) {
        int x = e.getX();
        int y = e.getY();
        Point mouse = e.getPoint();
        boolean leftOrRightClick = e.getButton() == MouseEvent.BUTTON1;

        if (bottomBar.overlapsPoint(y, getHeight())){
            bottomBar.onClick(x, y, this);
            return;
        }

        if (mostRecentlyInteractedComponent != null){
            if (mostRecentlyInteractedComponent.overlapsPoint(mouse)){
                clickCount++;
                mostRecentlyInteractedComponent.onClick(leftOrRightClick, clickCount, mouse);
                return;
            }
            else {
                if (mostRecentlyInteractedComponent instanceof DesktopComponent desktopComponent){
                    desktopComponent.isHighlighted = false;
                }
                mostRecentlyInteractedComponent = null;
            }
        }

        clickCount = 0;
        List<InteractableComponent> componentWindowList = new ArrayList<>();
        List<InteractableComponent> componentAppList = new ArrayList<>();
        List<InteractableComponent> componentPopupList = new ArrayList<>();

        for (InteractableComponent component : components){
            if (component instanceof WindowComponent){
                componentWindowList.add(component);
            } else if (component instanceof DesktopComponent) {
                componentAppList.add(component);
            } else if (component instanceof PopupComponent){
                componentPopupList.add(component);
            }
        }

        for (InteractableComponent component : componentPopupList){
            if (component.overlapsPoint(mouse)){
                clickCount++;
                component.onClick(leftOrRightClick, clickCount, mouse);
                mostRecentlyInteractedComponent = null;
                components.remove(component);
                return;
            }
        }

        for (InteractableComponent component : componentPopupList){
            components.remove(component);
        }

        for (InteractableComponent component : componentWindowList){
            if (component.overlapsPoint(mouse)){
                clickCount++;
                component.onClick(leftOrRightClick, clickCount, mouse);

                //In the event the window got deleted from it's own click handling, it should not become the most recently clicked
                // because otherwise that will make it like a ghost that blocks everyone else, especially if it was full screen
                if (components.contains(component)) {
                    mostRecentlyInteractedComponent = component;
                }

                return;
            }
        }

        for (InteractableComponent component : componentAppList){
            if (component.overlapsPoint(mouse)) {
                clickCount++;
                component.onClick(leftOrRightClick, clickCount, mouse);
                mostRecentlyInteractedComponent = component;
                return;
            }
        }

        if (!leftOrRightClick){
            components.add(new RightClickPopupComponent(300, 300, x, y, this));
        }
    }

    @Override
    public void mousePressed(MouseEvent e) {
        if (e.getButton() != MouseEvent.BUTTON1) {
            return;
        }

        int x = e.getX();
        int y = e.getY();
        Point mouse = e.getPoint();

        if (bottomBar.overlapsPoint(y, getHeight())) {
            return;
        }

        for (int i = components.size() - 1; i >= 0; i--) {
            InteractableComponent component = components.get(i);

            if (!component.isDraggable()) continue;

            if (component.overlapsPoint(mouse)) {
                draggingComponent = component;
                //TODO - this code DOES RUN
                draggingComponent.startDragging(x, y, mouse);
                return;
            }
        }
    }

    @Override
    public void mouseReleased(MouseEvent e) {
        if (draggingComponent != null) {
            draggingComponent.stopDragging();
            draggingComponent = null;
        }
    }

    @Override
    public void mouseEntered(MouseEvent e) {

    }

    @Override
    public void mouseExited(MouseEvent e) {

    }

    @Override
    public void mouseDragged(MouseEvent e) {
        if (draggingComponent == null) {
            return;
        }

        draggingComponent.onDrag(e.getPoint());
        draggingComponent.x = Math.clamp(draggingComponent.x, 0, Math.max(0, getWidth() - draggingComponent.width));
        draggingComponent.y = Math.clamp(draggingComponent.y, 0, Math.max(0, getHeight() - draggingComponent.height));
        repaint();
    }

    @Override
    public void mouseMoved(MouseEvent e) {
        for (InteractableComponent component : components) {
            component.onMouseMove(e.getX(), e.getY());
        }
    }

    @Override
    public void mouseWheelMoved(MouseWheelEvent e) {
        if (mostRecentlyInteractedComponent instanceof WindowComponent window) {
            if (window.overlapsPoint(e.getX(), e.getY())) {
                window.onMouseWheel(e);
            }
        }
    }

    public boolean doesntHaveMainMenuPopupAlready() {
        for (InteractableComponent component : components){
            if (component instanceof MainMenuPopupComponent){
                return false;
            }
        }

        return true;
    }

    public List<InteractableComponent> getComps() {
        return components;
    }

    public void updateDesktop() {
        Map<Path, Point> positions = getDesktopComponentPositions();

        List<DesktopComponent> componentList = new ArrayList<>();

        for (InteractableComponent component : getComps()){
            if (component instanceof DesktopComponent desktopComponent){
                componentList.add(desktopComponent)
;            }
        }

        try (Stream<Path> paths = Files.list(Storage.DESKTOP_DIR)) {
            for (Path path : paths.toList()) {
                String name = path.getFileName().toString();

                boolean shouldSkip = false;
                for (DesktopComponent component : componentList){
                    if (component.address != null) {
                        if (component.address.getFileName().toString().equals(name)) {
                            shouldSkip = true;
                            break;
                        }
                    }
                }

                if (shouldSkip){
                    continue;
                }

                Point position = positions.getOrDefault(path.getFileName(), getNextAvailablePosition(positions));

                DesktopAppType type = DesktopAppType.getType(path);

                DesktopComponent component = new DesktopComponent(name, position.x, position.y, type, null, path);

                addComponent(component);
            }

        } catch (IOException e) {
            Logger.getGlobal().log(WARNING, "Failed to update desktop", e);
        }
    }

    private Map<Path, Point> getDesktopComponentPositions() {
        Map<Path, Point> locationMap = new HashMap<>();

        for (InteractableComponent interactableComponent : components){
            if (interactableComponent instanceof DesktopComponent component){
                locationMap.put(component.address, new Point(component.x, component.y));
            }
        }

        return locationMap;
    }

    private Point getNextAvailablePosition(Map<Path, Point> positions) {
        final int CENTER_X = 400;
        final int CENTER_Y = 400;
        final int SEARCH_RADIUS = 200;
        final int STEP = 50;

        //TODO - something wrong about this... Make it find a valid spot near the middle better

        if (positions.isEmpty()) {
            return new Point(CENTER_X, CENTER_Y);
        }

        Point bestPosition = null;
        double bestScore = Double.NEGATIVE_INFINITY;

        for (int x = CENTER_X - SEARCH_RADIUS; x <= CENTER_X + SEARCH_RADIUS; x += STEP) {
            for (int y = CENTER_Y - SEARCH_RADIUS; y <= CENTER_Y + SEARCH_RADIUS; y += STEP) {
                Point candidate = new Point(x, y);

                double closestDistance = Double.MAX_VALUE;

                for (Point existing : positions.values()) {
                    if (existing == null) {
                        continue;
                    }

                    double distance = candidate.distance(existing);
                    closestDistance = Math.min(closestDistance, distance);
                }

                double centerDistance = candidate.distance(CENTER_X, CENTER_Y);
                double score = closestDistance - centerDistance * 0.35;

                if (score > bestScore) {
                    bestScore = score;
                    bestPosition = candidate;
                }
            }
        }

        return bestPosition;
    }

    public BottomBar getBottomBar(){
        return bottomBar;
    }
}