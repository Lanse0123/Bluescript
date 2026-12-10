
package lanse.bluescript.editor;

import javax.swing.text.BadLocationException;
import javax.swing.text.JTextComponent;
import javax.swing.text.LayeredHighlighter;
import javax.swing.text.View;
import java.awt.*;
import java.awt.geom.Path2D;

public class SquigglyUnderlinePainter extends LayeredHighlighter.LayerPainter {

    private final Color color;

    //TODO - should be a fun setting
    private boolean squiggleShapeIsNormal = true;

    public SquigglyUnderlinePainter(Color color) {
        this.color = color;
    }

    @Override
    public void paint(Graphics g, int p0, int p1, Shape bounds, JTextComponent component) {
        // We use the other one like the layered painting method instead of this
    }

    @Override
    public Shape paintLayer(Graphics g, int p0, int p1, Shape bounds, JTextComponent component, View view) {
        try {
            Rectangle allocation = bounds.getBounds();

            Rectangle r0 = component.modelToView2D(p0).getBounds();
            Rectangle r1 = component.modelToView2D(p1).getBounds();

            int y = r0.y + r0.height;
            int startX = r0.x;
            int endX = p0 == p1 ? startX : r1.x;

            Graphics2D g2d = (Graphics2D) g.create();
            g2d.setColor(color);
            g2d.setStroke(new BasicStroke(1.5f));

            if (squiggleShapeIsNormal) {
                int waveWidth = 4;

                for (int x = startX; x < endX; x += waveWidth) {
                    int nextX = Math.min(x + waveWidth, endX);
                    g2d.drawLine(x, y, x + 2, y - 2);
                    g2d.drawLine(x + 2, y - 2, nextX, y);
                }
            }
            else {
                int waveWidth = 14;
                int amplitude = 4;
                Path2D path = new Path2D.Float();
                path.moveTo(startX, y);
                for (int x = startX; x < endX; x += waveWidth) {
                    int nextX = Math.min(x + waveWidth, endX);
                    int middleX = x + (nextX - x) / 2;
                    path.curveTo(x + 3, y - amplitude, middleX - 3, y - amplitude, middleX, y);
                    path.lineTo(middleX + 2, y - amplitude * 2);
                    path.lineTo(middleX + 4, y);
                    path.curveTo(middleX + 6, y + amplitude, nextX - 3, y + amplitude, nextX, y);
                }

                g2d.draw(path);
            }

            g2d.dispose();

            return allocation;

        } catch (BadLocationException e) {
            return null;
        }
    }
}
