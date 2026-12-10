package lanse.bluescript.builtinmacros;

import lanse.bluescript.BlueScriptInterpreter;
import lanse.bluescript.BlueScriptParser;
import lanse.bluescript.VariableCollection;
import lanse.bluescript.types.BlueObject;
import lanse.bluescript.types.primitives.ClassManager;
import lanse.bluescript.types.primitives.bool.Bool;
import lanse.bluescript.types.primitives.list.BlueList;
import lanse.bluescript.types.primitives.numbers.BigDub;
import lanse.bluescript.types.primitives.numbers.BigInt;
import lanse.bluescript.types.primitives.numbers.F64;
import lanse.bluescript.types.primitives.numbers.Numeric;
import lanse.bluescript.types.primitives.string.BlueString;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.List;

public class Sort extends BuiltinMacro {
    @Override
    public BlueObject execute(BlueScriptInterpreter interpreter, VariableCollection argumentContext, BlueScriptParser.Node callNode) {
        Object value = interpreter.evaluate(callNode.children().get(1), argumentContext);

        if (!(value instanceof BlueList list)) {
            throw BlueScriptInterpreter.error("sort() requires a list", callNode);
        }

        sortList(list, callNode.line(), interpreter.builtinCreator());
        return null;
    }

    public static void sortList(BlueList list, int line, ClassManager.BuiltinCreator builtinCreator) {
        list.sortWith((a, b) -> {
            if (a == b) {
                return 0;
            }

            if (a == null) {
                return 1;
            }

            if (b == null) {
                return -1;
            }

            //Autocorrected by Java, cool when keywords
            switch (a) {
                case Numeric x when b instanceof Numeric y -> {
                    if (x instanceof BigDub || y instanceof BigDub) {
                        BigDub left = x instanceof BigDub d ? d : builtinCreator.builtinBigDub(new BigDecimal(x.toString()));
                        BigDub right = y instanceof BigDub d ? d : builtinCreator.builtinBigDub(new BigDecimal(y.toString()));
                        return left.compareTo(right);
                    }

                    if (x instanceof BigInt || y instanceof BigInt) {
                        //TODO: or F32
                        if (x instanceof F64 || y instanceof F64) {
                            return Double.compare(x.javaValue().doubleValue(), y.javaValue().doubleValue());
                        }

                        BigInteger left = x instanceof BigInt i ? i.javaValue() : BigInteger.valueOf(x.javaValue().longValue());
                        BigInteger right = y instanceof BigInt i ? i.javaValue() : BigInteger.valueOf(y.javaValue().longValue());
                        return left.compareTo(right);
                    }

                    if (x instanceof F64 || y instanceof F64) {
                        return Double.compare(x.javaValue().doubleValue(), y.javaValue().doubleValue());
                    }

                    return Long.compare(x.javaValue().longValue(), y.javaValue().longValue());
                }
                case BlueString x when b instanceof BlueString y -> {
                    return x.compareTo(y);
                }
                case Bool x when b instanceof Bool y -> {
                    return Boolean.compare(x.value(), y.value());
                }
                default -> {
                }
            }

            throw new RuntimeException("Cannot sort " + a.getClass().getSimpleName() + " with " + b.getClass().getSimpleName() + " at line " + line);
        });
    }
}
