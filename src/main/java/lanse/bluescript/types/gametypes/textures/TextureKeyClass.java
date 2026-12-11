package lanse.bluescript.types.gametypes.textures;

import lanse.bluescript.BlueScriptInterpreter;
import lanse.bluescript.editor.UnlocatedBlueScriptException;
import lanse.bluescript.types.AnyFunction;
import lanse.bluescript.types.BlueClass;
import lanse.bluescript.types.BlueObject;
import lanse.bluescript.types.BluescriptFunction;
import lanse.bluescript.types.primitives.ClassManager;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.logging.Level;
import java.util.logging.Logger;

/** Written by Lanse and James
 * <br><br>
 * This class stores most textures in a map that can be efficiently searched. If a texture is missing, it automatically
 * sets it to the missing texture. **/
public class TextureKeyClass extends BlueClass {
    public TextureKeyClass(ClassManager.BuiltinClassGetter classGetter) {
        super("TextureKey", Map.of(), Map.of(
                new BluescriptFunction.FunctionKey("getCopyOfTexture", List.of(classGetter.getStringClass())),
                (AnyFunction.StaticOneArgOneReturn) TextureKeyClass::getCopyOfTexture
        ));
    }

    @Override
    public BlueObject newInstance(List<BlueObject> arguments, BlueClass subclass) throws UnlocatedBlueScriptException {
        if (!arguments.isEmpty()) {
            throw BlueScriptInterpreter.error("TextureKey takes no parameters, but got " + arguments.size());
        }
        return new TextureKey(this);
    }

    private static final Map<String, BufferedImage> TEXTURE_KEY = new HashMap<>();

    public static BufferedImage getTexture(String path) {
        BufferedImage cached = TEXTURE_KEY.get(path);
        if (cached != null) {
            return cached;
        }

        try {
            BufferedImage texture = ImageIO.read(Objects.requireNonNull(TextureKey.class.getClassLoader().getResourceAsStream(path)));
            TEXTURE_KEY.put(path, texture);
            return texture;
        }
        catch (IOException | NullPointerException e) {
            if (path.equals("invalid.png")) {
                Logger.getGlobal().log(Level.SEVERE, "Failed to load fallback texture: things are really broken!", e);
                throw new RuntimeException(e);
            }

            Logger.getGlobal().log(Level.WARNING, "Failed to load texture: " + path, e);
            BufferedImage invalid = invalidTexture();
            TEXTURE_KEY.put(path, invalid);
            return invalid;
        }
    }

    public static BlueObject getCopyOfTexture(BlueObject path) {
        BufferedImage src = getTexture(path.toString());
        BufferedImage copy = new BufferedImage(src.getWidth(), src.getHeight(), BufferedImage.TYPE_INT_ARGB);
        copy.getGraphics().drawImage(src, 0, 0, null);
//        return copy;
        return null;
    }

    public static BufferedImage invalidTexture() {
        return getTexture("invalid.png");
    }
}
