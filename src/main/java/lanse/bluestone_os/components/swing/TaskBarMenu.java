package lanse.bluestone_os.components.swing;

import lanse.bluestone_os.DesktopPanel;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ContainerAdapter;
import java.awt.event.ContainerEvent;
import java.awt.event.ContainerListener;

public class TaskBarMenu {
    private static final String TASKBAR_CLASS =
            "javax.swing.plaf.synth.SynthDesktopPaneUI$TaskBar";

    /** The TaskBar is package-private, but it is a plain JPanel child of the desktop. */
    public static JPanel findTaskBar(JDesktopPane desktop) {
        for (Component c : desktop.getComponents()) {
            if (c.getClass().getName().equals(TASKBAR_CLASS)) {
                return (JPanel) c;
            }
        }
        return null; // L&F is not Synth, or InternalFrame.useTaskBar is off
    }

    /**
     * Installs the menu. Run the returned Runnable BEFORE updateUI() or a L&F
     * change: the UI casts every TaskBar child to JDesktopIcon on uninstall.
     */
    public static Runnable install(DesktopPanel desktop, String text, JPopupMenu nativeMenu) {
        JPanel bar = findTaskBar(desktop);
        if (bar == null) {
            throw new IllegalStateException("No internal TaskBar on this desktop");
        }

        JButton button = new JButton(text);
        button.addActionListener(e -> nativeMenu.show(button, button.getX(), button.getY() - nativeMenu.getHeight()));
        button.setComponentPopupMenu(nativeMenu);

        LayoutManager oldLayout = bar.getLayout();
        bar.setLayout(new FlowLayout(FlowLayout.LEFT, 0, 0) {
            @Override
            public void layoutContainer(Container target) {
                Insets in = target.getInsets();
                int x = in.left;
                int h = target.getHeight() - in.top - in.bottom;
                int buttonW = button.getPreferredSize().width;
                button.setBounds(x, in.top, buttonW, h);
                x += buttonW;

                // Frame icons share what is left, shrinking to fit
                int count = 0, pref = 0;
                for (Component c : target.getComponents()) {
                    if (c != button && c.isVisible()) {
                        count++;
                        pref = Math.max(pref, c.getPreferredSize().width);
                    }
                }
                if (count == 0) return;
                int room = target.getWidth() - in.right - x;
                int w = Math.min(pref, Math.max(10, room / count));
                for (Component c : target.getComponents()) {
                    if (c != button && c.isVisible()) {
                        c.setBounds(x, in.top, w, h);
                        x += w;
                    }
                }
            }
        });

        // The TaskBar only resizes itself when its child count is 1, so do it here
        Runnable fit = () -> {
            int h = bar.getPreferredSize().height;
            bar.setBounds(0, desktop.getHeight() - h, desktop.getWidth(), h);
            bar.revalidate();
            bar.repaint();
        };
        ContainerListener refit = new ContainerAdapter() {
            @Override
            public void componentAdded(ContainerEvent e) {
                fit.run();
            }
        };

        bar.addContainerListener(refit);
        bar.add(button, 0);
//        bar.setComponentPopupMenu(menu); // right-click on empty bar space

        return () -> {
            bar.removeContainerListener(refit);
//            bar.setComponentPopupMenu(null);
            bar.remove(button);
            bar.setLayout(oldLayout);
        };
    }
}
