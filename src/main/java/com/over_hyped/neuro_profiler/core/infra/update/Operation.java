package com.over_hyped.neuro_profiler.core.infra.update;

import java.util.*;

public class Operation {
    public enum Type {
        SET, UNSET, ADD, REMOVE, ADD_TO_SET, REMOVE_FROM_SET, INCREMENT
    }

    private String field;
    private Type type;
    private List<Object> values;
    private Map<String, Object> options;

    public String getField() {
        return field;
    }

    public void setField(String field) {
        this.field = field;
    }

    public Operation field(String field) {
        this.field = field;
        return this;
    }

    public Type getType() {
        return type;
    }

    public void setType(Type type) {
        this.type = type;
    }

    public Operation type(Operation.Type type) {
        this.type = type;
        return this;
    }

    public List<Object> getValues() {
        return values;
    }

    public void setValues(List<Object> values) {
        this.values = values;
    }

    public Operation addValue(Object value) {
        if (value == null) {
            return this;
        }
        if (this.values == null) {
            this.values = new ArrayList<>();
        }
        this.values.add(value);
        return this;
    }

    public Operation addValues(Collection<?> values) {
        if (values == null) {
            return this;
        }
        if (this.values == null) {
            this.values = new ArrayList<>();
        }
        this.values.addAll(values);
        return this;
    }

    public Map<String, Object> getOptions() {
        return options;
    }

    public void setOptions(Map<String, Object> options) {
        this.options = options;
    }

    public Operation withOption(String key, Object option) {
        if (option == null) {
            return this;
        }
        if (this.options == null) {
            this.options = new HashMap<>();
        }
        this.options.put(key, option);
        return this;
    }
}
