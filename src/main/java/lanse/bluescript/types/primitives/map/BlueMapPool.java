package lanse.bluescript.types.primitives.map;

import lanse.bluescript.BlueScriptInterpreter;
import lanse.bluescript.editor.UnlocatedBlueScriptException;
import lanse.bluescript.types.BlueObject;
import lanse.bluescript.types.primitives.BuiltinClassManager;
import lanse.bluescript.types.primitives.list.BlueList;

import java.util.Map;

public class BlueMapPool extends BlueObject {
    private final Map<BlueObject, BlueList> map;

    public BlueMapPool(Map<BlueObject, BlueList> map) {
        super(BuiltinClassManager.getBlueMapPoolClass());
        this.map = map;
    }

    public BlueObject get(BlueObject key) {
        //TODO: or BlueNull instead of java null
        return map.get(key);
    }

    public BlueObject set(BlueObject key, BlueObject value) throws UnlocatedBlueScriptException {
        //TODO: conversion if needed?
        if (!(value instanceof BlueList list)) {
            throw BlueScriptInterpreter.error("Cannot put a " + value.getClazz().getName() + " into a hashpool!");
        }
        map.put(key, list);
        return value;
    }

    @Override
    public String toString() {
        return map.toString();
    }
}
