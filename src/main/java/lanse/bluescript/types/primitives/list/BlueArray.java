package lanse.bluescript.types.primitives.list;

import lanse.bluescript.BluescriptMethod;
import lanse.bluescript.types.BlueObject;
import lanse.bluescript.types.primitives.BuiltinClassManager;
import lanse.bluescript.types.primitives.numbers.BlueInt;
import lanse.bluescript.types.primitives.numbers.BlueUnsignedInt;
import org.jetbrains.annotations.NotNull;

import java.util.Comparator;
import java.util.Iterator;
import java.util.List;
import java.util.Random;

public class BlueArray extends BlueObject implements Iterable<BlueObject> {
    private List<BlueObject> array;
    private final int arraySize;

    public BlueArray(List<BlueObject> array) {
        super(BuiltinClassManager.blueArrayClass);
        this.array = array;
        this.arraySize = array.size();
    }

    public int javaSize() {
        return array.size();
    }

    @BluescriptMethod
    public BlueObject get(BlueUnsignedInt index) {
        return array.get(index.javaSignedIntValue());
    }

    @BluescriptMethod
    public BlueObject get(BlueInt index) {
        return array.get(index.javaIntValue());
    }

    @BluescriptMethod
    public BlueObject set(BlueUnsignedInt index, BlueObject value) {
        //TODO: conversion if needed?
        return array.set(index.javaSignedIntValue(), value);
    }

    @BluescriptMethod
    public BlueObject set(BlueInt index, BlueObject value) {
        //TODO: conversion if needed?
        return array.set(index.javaIntValue(), value);
    }

    @BluescriptMethod
    public BlueObject random() {
        if (array.isEmpty()) {
            return null;
        }

        //TODO - i forget where the RANDOM field is
        return array.get(new Random().nextInt(array.size()));
    }

    @BluescriptMethod
    public BlueInt size(){
        return new BlueInt(arraySize);
    }

    public void sortWith(Comparator<BlueObject> comparator) {
        array.sort(comparator);
    }

    @Override
    public String toString() {
        return array.toString();
    }

    @NotNull
    @Override
    public Iterator<BlueObject> iterator() {
        return array.iterator();
    }
}
