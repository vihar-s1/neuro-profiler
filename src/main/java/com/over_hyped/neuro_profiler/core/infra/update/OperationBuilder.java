package com.over_hyped.neuro_profiler.core.infra.update;

import java.util.Collection;

public final class OperationBuilder {

    private OperationBuilder() {}

    public static Operation  set(String field, Object value) {
        return new Operation().type(Operation.Type.SET).field(field).addValue(value);
    }

    public static Operation unset(String field) {
        return new Operation().type(Operation.Type.UNSET).field(field);
    }

    public static Operation add(String field, Object value){
        if (value instanceof Collection<?> collection) {
            return add(field, collection);
        }
        return new Operation().type(Operation.Type.ADD).field(field).addValue(value);
    }

    public static Operation add(String field, Collection<?> values) {
        return new Operation().type(Operation.Type.ADD).field(field).addValues(values);
    }

    public static Operation remove(String field, Object value){
        if (value instanceof Collection<?> collection) {
            return remove(field, collection);
        }
        return new Operation().type(Operation.Type.REMOVE).field(field).addValue(value);
    }

    public static Operation remove(String field, Collection<?> values) {
        return new Operation().type(Operation.Type.REMOVE).field(field).addValues(values);
    }

    public static Operation addToSet(String field, Object value){
        if (value instanceof Collection<?> collection) {
            return addToSet(field, collection);
        }
        return new Operation().type(Operation.Type.ADD_TO_SET).field(field).addValue(value);
    }

    public static Operation addToSet(String field, Collection<?> values) {
        return new Operation().type(Operation.Type.ADD_TO_SET).field(field).addValues(values);
    }


    public static Operation removeFromSet(String field, Object value){
        if (value instanceof Collection<?> collection) {
            return removeFromSet(field, collection);
        }
        return new Operation().type(Operation.Type.REMOVE_FROM_SET).field(field).addValue(value);
    }

    public static Operation removeFromSet(String field, Collection<?> values) {
        return new Operation().type(Operation.Type.REMOVE_FROM_SET).field(field).addValues(values);
    }

    public static Operation increment(String field, long count) {
        return new Operation().type(Operation.Type.INCREMENT).field(field).addValue(count);
    }
}
