package lanse.bluescript.builtinmacros;

import lanse.bluescript.BlueScriptInterpreter;
import lanse.bluescript.BlueScriptParser;
import lanse.bluescript.VariableCollection;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.List;

public class Sort extends BuiltinMacro {
    @Override
    public Object execute(BlueScriptInterpreter interpreter, VariableCollection argumentContext, BlueScriptParser.Node callNode) {
        Object value = interpreter.evaluate(callNode.children().get(1), argumentContext);

        if (!(value instanceof List<?> list)) {
            throw BlueScriptInterpreter.error("sort() requires a list", callNode);
        }

        sortList(list, callNode.line());
        return null;
    }

    public static void sortList(List<?> list, int line) {
        List<Object> values = (List<Object>) list;

        values.sort((a, b) -> {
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
                case Number x when b instanceof Number y -> {
                    if (x instanceof BigDecimal || y instanceof BigDecimal) {
                        BigDecimal left = x instanceof BigDecimal d ? d : new BigDecimal(x.toString());
                        BigDecimal right = y instanceof BigDecimal d ? d : new BigDecimal(y.toString());
                        return left.compareTo(right);
                    }

                    if (x instanceof BigInteger || y instanceof BigInteger) {
                        if (x instanceof Double || y instanceof Double || x instanceof Float || y instanceof Float) {
                            return Double.compare(x.doubleValue(), y.doubleValue());
                        }

                        BigInteger left = x instanceof BigInteger i ? i : BigInteger.valueOf(x.longValue());
                        BigInteger right = y instanceof BigInteger i ? i : BigInteger.valueOf(y.longValue());
                        return left.compareTo(right);
                    }

                    if (x instanceof Double || y instanceof Double || x instanceof Float || y instanceof Float) {
                        return Double.compare(x.doubleValue(), y.doubleValue());
                    }

                    return Long.compare(x.longValue(), y.longValue());
                }
                case String x when b instanceof String y -> {
                    return x.compareTo(y);
                }
                case Boolean x when b instanceof Boolean y -> {
                    return Boolean.compare(x, y);
                }
                default -> {
                }
            }

            throw new RuntimeException("Cannot sort " + a.getClass().getSimpleName() + " with " + b.getClass().getSimpleName() + " at line " + line);
        });
    }
}
