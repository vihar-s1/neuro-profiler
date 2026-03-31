package com.over_hyped.neuro_profiler.core.infra.filter;

import com.alibaba.fastjson2.annotation.JSONField;
import com.fasterxml.jackson.core.type.TypeReference;
import com.over_hyped.neuro_profiler.core.infra.exceptions.MissingValueException;
import com.over_hyped.neuro_profiler.core.infra.utils.CollectionUtils;
import com.over_hyped.neuro_profiler.core.infra.utils.JsonUtils;
import com.over_hyped.neuro_profiler.core.infra.utils.StringUtils;
import org.bson.codecs.pojo.annotations.BsonIgnore;

import java.util.ArrayList;
import java.util.List;

public class Filter {

    public enum Op {
        AND(true),
        OR(true),
        NOT(true),
        EQUALS(false),
        NOT_EQUALS(false),
        IN(false),
        NOT_IN(false),
        LT(false),
        LTE(false),
        GT(false),
        GTE(false),
        CONTAINS(false),
        ICONTAINS(false)
        ;

        private final boolean isCompound;

        Op(boolean isCompound) {
            this.isCompound = isCompound;
        }

        public boolean isCompound() {
            return isCompound;
        }
    }

    private String field;
    private Op op;
    @BsonIgnore
    private List<Object> values; // for non-compound operators
    private List<Filter> filters; // for compound operators

    public String getField() {
        return field;
    }

    public void setField(String field) {
        this.field = field;
    }

    public Filter withField(String field) {
        setField(field);
        return this;
    }

    public Op getOp() {
        return op;
    }

    public void setOp(Op op) {
        this.op = op;
    }

    public Filter withOp(Op op) {
        setOp(op);
        return this;
    }

    public List<Object> getValues() {
        return values;
    }

    public void setValues(List<Object> values) {
        this.values = values;
    }

    public Filter withValues(List<Object> values) {
        setValues(values);
        return this;
    }

    public Filter addValue(Object value) {
        if (this.values == null) {
            this.values = new ArrayList<>();
        }
        values.add(value);
        return this;
    }

    /**
     * To be used only to store data in mongodb
     * @return json serialized string of "values" to filter with
     */
    @JSONField(serialize = false)
    public String getValuesStr() {
        if (CollectionUtils.isEmpty(values)) {
            return null;
        }
        return JsonUtils.toJson(values);
    }

    /**
     * To be used only to retrieve data from mongo
     * @param valuesStr Json Serialized String of "values" to filter with
     */
    @JSONField(deserialize = false)
    public void setValuesStr(String valuesStr) {
        if (StringUtils.isBlank(valuesStr)) {
            this.values = null;
        }
        this.values = JsonUtils.fromJson(valuesStr, new TypeReference<>() {});
    }

    public List<Filter> getFilters() {
        return filters;
    }

    public void setFilters(List<Filter> filters) {
        this.filters = filters;
    }

    public Filter withFilters(List<Filter> filters) {
        setFilters(filters);
        return this;
    }

    public Filter addFilter(Filter filter) {
        if (this.filters == null) {
            this.filters = new ArrayList<>();
        }
        filters.add(filter);
        return this;
    }
}
