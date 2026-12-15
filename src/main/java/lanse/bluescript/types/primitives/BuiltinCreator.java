package lanse.bluescript.types.primitives;

import lanse.bluescript.types.primitives.bool.Bool;
import lanse.bluescript.types.primitives.numbers.*;

import java.math.BigDecimal;
import java.math.BigInteger;

public class BuiltinCreator {

    public static F32 builtinF32(float value) {
        return BuiltinClassManager.getF32Class().builtin(value);
    }

    public static F64 builtinF64(double value) {
        return BuiltinClassManager.getF64Class().builtin(value);
    }

    public static I32 builtinI32(int value) {
        return BuiltinClassManager.getI32Class().builtin(value);
    }

    public static I64 builtinI64(long value) {
        return BuiltinClassManager.getI64Class().builtin(value);
    }

    public static BigInt builtinBigInteger(BigInteger value) {
        return BuiltinClassManager.getBigIntClass().builtin(value);
    }

    public static BigDub builtinBigDub(BigDecimal value) {
        return BuiltinClassManager.getBigDubClass().builtin(value);
    }

    public static Bool builtinBool(boolean value) {
        return BuiltinClassManager.getBoolClass().builtin(value);
    }

}
