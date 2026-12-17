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

public class BlueList extends BlueObject implements Iterable<BlueObject> {
    private List<BlueObject> list;

    public BlueList(List<BlueObject> list) {
        super(BuiltinClassManager.blueListClass);
        this.list = list;
    }

    public int javaSize() {
        return list.size();
    }

    @BluescriptMethod
    public BlueObject get(BlueUnsignedInt index) {
        return list.get(index.javaSignedIntValue());
    }

    @BluescriptMethod
    public BlueObject get(BlueInt index) {
        return list.get(index.javaIntValue());
    }

    @BluescriptMethod
    public BlueObject set(BlueUnsignedInt index, BlueObject value) {
        //TODO: conversion if needed?
        return list.set(index.javaSignedIntValue(), value);
    }

    @BluescriptMethod
    public BlueObject set(BlueInt index, BlueObject value) {
        //TODO: conversion if needed?
        return list.set(index.javaIntValue(), value);
    }

    @BluescriptMethod
    public BlueObject random() {
        if (list.isEmpty()) {
            return null;
        }

        //TODO - i forget where the RANDOM field is
        return list.get(new Random().nextInt(list.size()));
    }

    @BluescriptMethod
    public BlueInt size(){
        return new BlueInt(list.size());
    }

    public void sortWith(Comparator<BlueObject> comparator) {
        list.sort(comparator);
    }

    @Override
    public String toString() {
        return list.toString();
    }

    @NotNull
    @Override
    public Iterator<BlueObject> iterator() {
        return list.iterator();
    }
}
