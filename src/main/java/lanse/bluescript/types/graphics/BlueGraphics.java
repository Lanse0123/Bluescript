package lanse.bluescript.types.graphics;

import lanse.bluescript.BluescriptMethod;
import lanse.bluescript.types.BlueObject;
import lanse.bluescript.types.primitives.BuiltinClassManager;
import lanse.bluescript.types.primitives.numbers.BlueDouble;
import lanse.bluescript.types.primitives.numbers.BlueFloat;
import lanse.bluescript.types.primitives.numbers.BlueInt;
import lanse.bluescript.types.primitives.string.BlueString;

import java.awt.*;
import java.awt.geom.AffineTransform;

public class BlueGraphics extends BlueObject {

    private final Graphics2D graphics;

    public BlueGraphics(Graphics2D graphics) {
        super(BuiltinClassManager.graphicsClass);
        this.graphics = graphics;
    }

    @BluescriptMethod
    public void setColor(BlueInt red, BlueInt green, BlueInt blue) {
        graphics.setColor(new Color(red.javaIntValue(), green.javaIntValue(), blue.javaIntValue()));
    }

    @BluescriptMethod
    public void setAlpha(BlueInt alpha) {
        Color current = graphics.getColor();
        graphics.setColor(new Color(current.getRed(), current.getGreen(), current.getBlue(), alpha.javaIntValue()));
    }

    @BluescriptMethod
    public void drawLine(BlueInt x1, BlueInt y1, BlueInt x2, BlueInt y2) {
        graphics.drawLine(x1.javaIntValue(), y1.javaIntValue(), x2.javaIntValue(), y2.javaIntValue());
    }

    @BluescriptMethod
    public void drawRectangle(BlueInt x, BlueInt y, BlueInt width, BlueInt height) {
        graphics.drawRect(x.javaIntValue(), y.javaIntValue(), width.javaIntValue(), height.javaIntValue());
    }

    @BluescriptMethod
    public void fillRectangle(BlueInt x, BlueInt y, BlueInt width, BlueInt height) {
        graphics.fillRect(x.javaIntValue(), y.javaIntValue(), width.javaIntValue(), height.javaIntValue());
    }

    @BluescriptMethod
    public void drawOval(BlueInt x, BlueInt y, BlueInt width, BlueInt height) {
        graphics.drawOval(x.javaIntValue(), y.javaIntValue(), width.javaIntValue(), height.javaIntValue());
    }

    @BluescriptMethod
    public void fillOval(BlueInt x, BlueInt y, BlueInt width, BlueInt height) {
        graphics.fillOval(x.javaIntValue(), y.javaIntValue(), width.javaIntValue(), height.javaIntValue());
    }

    @BluescriptMethod
    public void drawRoundRectangle(BlueInt x, BlueInt y, BlueInt width, BlueInt height, BlueInt arcWidth, BlueInt arcHeight) {
        graphics.drawRoundRect(x.javaIntValue(), y.javaIntValue(), width.javaIntValue(), height.javaIntValue(), arcWidth.javaIntValue(), arcHeight.javaIntValue());
    }

    @BluescriptMethod
    public void fillRoundRectangle(BlueInt x, BlueInt y, BlueInt width, BlueInt height, BlueInt arcWidth, BlueInt arcHeight) {
        graphics.fillRoundRect(x.javaIntValue(), y.javaIntValue(), width.javaIntValue(), height.javaIntValue(), arcWidth.javaIntValue(), arcHeight.javaIntValue());
    }

    @BluescriptMethod
    public void drawString(BlueString text, BlueInt x, BlueInt y) {
        graphics.drawString(text.toString(), x.javaIntValue(), y.javaIntValue());
    }

    @BluescriptMethod
    public void setFontSize(BlueInt size) {
        Font current = graphics.getFont();
        graphics.setFont(current.deriveFont((float) size.javaIntValue()));
    }

    @BluescriptMethod
    public void setStrokeWidth(BlueFloat width) {
        graphics.setStroke(new BasicStroke(width.javaValue()));
    }

    @BluescriptMethod
    public void translate(BlueInt x, BlueInt y) {
        graphics.translate(x.javaIntValue(), y.javaIntValue());
    }

    @BluescriptMethod
    public void rotate(BlueDouble radians) {
        graphics.rotate(radians.javaValue());
    }

    @BluescriptMethod
    public void scale(BlueDouble x, BlueDouble y) {
        graphics.scale(x.javaValue(), y.javaValue());
    }

    @BluescriptMethod
    public void resetTransform() {
        graphics.setTransform(new AffineTransform());
    }

    //TODO: make some way to disallow using after this
    @BluescriptMethod
    public void finishDrawing() {
        graphics.dispose();
    }

    @Override
    public String toString() {
        return "";
    }
}