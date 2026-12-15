package lanse.bluescript.types.gametypes.textures;

import lanse.bluescript.types.BlueObject;
import lanse.bluescript.types.primitives.BuiltinClassManager;

public class TextureKey extends BlueObject {
    public TextureKey() {
        super(BuiltinClassManager.getTextureKeyClass());
    }

    @Override
    public String toString() {
        return "TextureKey[]";
    }
}
