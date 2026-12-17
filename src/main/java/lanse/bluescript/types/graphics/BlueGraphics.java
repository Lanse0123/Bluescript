package lanse.bluescript.types.graphics;

import lanse.bluescript.BluescriptMethod;
import lanse.bluescript.types.BlueObject;
import lanse.bluescript.types.primitives.BuiltinClassManager;

import java.awt.*;
import java.awt.geom.*;

public class BlueGraphics extends BlueObject {

    private final Graphics2D graphics;

    public BlueGraphics(Graphics2D graphics) {
        super(BuiltinClassManager.getGraphicsClass());
        this.graphics = graphics;
    }

    @BluescriptMethod
    public void setColor(int red, int green, int blue) {
        graphics.setColor(new Color(red, green, blue));
    }

    @BluescriptMethod
    public void setAlpha(int alpha) {
        Color current = graphics.getColor();
        graphics.setColor(new Color(current.getRed(), current.getGreen(), current.getBlue(), alpha));
    }

    @BluescriptMethod
    public void drawLine(int x1, int y1, int x2, int y2) {
        graphics.drawLine(x1, y1, x2, y2);
    }

    @BluescriptMethod
    public void drawRectangle(int x, int y, int width, int height) {
        graphics.drawRect(x, y, width, height);
    }

    @BluescriptMethod
    public void fillRectangle(int x, int y, int width, int height) {
        graphics.fillRect(x, y, width, height);
    }

    @BluescriptMethod
    public void drawOval(int x, int y, int width, int height) {
        graphics.drawOval(x, y, width, height);
    }

    @BluescriptMethod
    public void fillOval(int x, int y, int width, int height) {
        graphics.fillOval(x, y, width, height);
    }

    @BluescriptMethod
    public void drawRoundRectangle(int x, int y, int width, int height, int arcWidth, int arcHeight) {
        graphics.drawRoundRect(x, y, width, height, arcWidth, arcHeight);
    }

    @BluescriptMethod
    public void fillRoundRectangle(int x, int y, int width, int height, int arcWidth, int arcHeight) {
        graphics.fillRoundRect(x, y, width, height, arcWidth, arcHeight);
    }

    @BluescriptMethod
    public void drawString(String text, int x, int y) {
        graphics.drawString(text, x, y);
    }

    @BluescriptMethod
    public void setFontSize(int size) {
        Font current = graphics.getFont();
        graphics.setFont(current.deriveFont((float) size));
    }

    @BluescriptMethod
    public void setStrokeWidth(float width) {
        graphics.setStroke(new BasicStroke(width));
    }

    @BluescriptMethod
    public void translate(int x, int y) {
        graphics.translate(x, y);
    }

    @BluescriptMethod
    public void rotate(double radians) {
        graphics.rotate(radians);
    }

    @BluescriptMethod
    public void scale(double x, double y) {
        graphics.scale(x, y);
    }

    @BluescriptMethod
    public void resetTransform() {
        graphics.setTransform(new AffineTransform());
    }


    @Override
    public String toString() {
        return "";
    }
}