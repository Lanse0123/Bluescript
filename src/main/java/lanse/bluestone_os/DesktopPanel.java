package lanse.bluestone_os;

import lanse.bluestone_os.components.*;
import lanse.bluestone_os.utils.FPSCounter;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.List;

public class DesktopPanel extends JPanel implements MouseWheelListener, MouseListener, MouseMotionListener, KeyListener {

    //This is just GamePanel but renamed

    private BufferedImage backgroundImage;
    private final List<InteractableComponent> components = new ArrayList<>();
    private InteractableComponent mostRecentlyInteractedComponent = null;
    public int clickCount = 0;
    private final BottomBar bottomBar = new BottomBar();

    public DesktopPanel() {
        backgroundImage = BlueDesktop.getDesktopBackgroundImage();
        setBackground(Color.BLACK);
        DesktopAppLoader.loadApps(this);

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

    }

    @Override
    public void keyPressed(KeyEvent e) {

    }

    @Override
    public void keyReleased(KeyEvent e) {

    }

    @Override
    public void mouseClicked(MouseEvent e) {
        int x = e.getX();
        int y = e.getY();
        boolean leftOrRightClick = e.getButton() == MouseEvent.BUTTON1;

        if (bottomBar.overlapsPoint(y, getHeight())){
            bottomBar.onClick(x, y, this);
            return;
        }

        if (mostRecentlyInteractedComponent != null){
            if (mostRecentlyInteractedComponent.overlapsPoint(x, y)){
                clickCount++;
                mostRecentlyInteractedComponent.onClick(leftOrRightClick, clickCount);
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
            if (component.overlapsPoint(x, y)){
                clickCount++;
                component.onClick(leftOrRightClick, clickCount);
                mostRecentlyInteractedComponent = null;
                components.remove(component);
                return;
            }
        }

        for (InteractableComponent component : componentPopupList){
            components.remove(component);
        }

        for (InteractableComponent component : componentWindowList){
            if (component.overlapsPoint(x, y)){
                clickCount++;
                component.onClick(leftOrRightClick, clickCount);
                mostRecentlyInteractedComponent = component;
                return;
            }
        }

        for (InteractableComponent component : componentAppList){
            if (component.overlapsPoint(x, y)) {
                clickCount++;
                component.onClick(leftOrRightClick, clickCount);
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

    }

    @Override
    public void mouseReleased(MouseEvent e) {

    }

    @Override
    public void mouseEntered(MouseEvent e) {

    }

    @Override
    public void mouseExited(MouseEvent e) {

    }

    @Override
    public void mouseDragged(MouseEvent e) {

    }

    @Override
    public void mouseMoved(MouseEvent e) {
        for (InteractableComponent component : components) {
            if (component instanceof PopupComponent popup) {
                popup.onMouseMove(e.getX(), e.getY());
            }
        }
    }

    @Override
    public void mouseWheelMoved(MouseWheelEvent e) {

    }
}