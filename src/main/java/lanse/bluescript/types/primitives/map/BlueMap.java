package lanse.bluescript.types.primitives.map;

import lanse.bluescript.types.BlueObject;
import lanse.bluescript.types.primitives.BuiltinClassManager;

import java.util.Map;

public class BlueMap extends BlueObject {
    //TODO: please generics save us from this
    private Map<BlueObject, BlueObject> map;

    public BlueMap(Map<BlueObject, BlueObject> map) {
        super(BuiltinClassManager.getBlueMapClass());
        this.map = map;
    }

    public BlueObject get(BlueObject key) {
        //TODO: or BlueNull instead of java null
        return map.get(key);
    }

    public BlueObject set(BlueObject index, BlueObject value) {
        //TODO: conversion if needed?
        map.put(index, value);
        return value;
    }

    @Override
    public String toString() {
        return map.toString();
    }
}
