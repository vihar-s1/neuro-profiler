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

    public Op getOp() {
        return op;
    }

    public void setOp(Op op) {
        this.op = op;
    }

    public List<Object> getValues() {
        return values;
    }

    public void setValues(List<Object> values) {
        this.values = values;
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


    public static class Builder {
        private String field;
        private Op op;
        @BsonIgnore
        private List<Object> values; // for non-compound operators
        private List<Filter> filters; // for compound operators

        public String field() {
            return field;
        }

        public Builder withField(String field) {
            this.field = field;
            return this;
        }

        public Op op() {
            return op;
        }

        public Builder withOp(Op op) {
            this.op = op;
            return this;
        }

        public List<Object> values() {
            return values;
        }

        public Builder withValues(List<Object> values) {
            this.values = values;
            return this;
        }

        public Builder addValue(Object value) {
            if (this.values == null) {
                this.values = new ArrayList<>();
            }
            values.add(value);
            return this;
        }

        public List<Filter> filters() {
            return filters;
        }

        public Builder withFilters(List<Filter> filters) {
            this.filters = filters;
            return this;
        }

        public Builder addFilter(Filter filter) {
            if (this.filters == null) {
                this.filters = new ArrayList<>();
            }
            filters.add(filter);
            return this;
        }

        public Filter build() {
            if (this.op == null) {
                throw new MissingValueException("Filter.op cannot be null");
            }
            else if (this.op.isCompound() && CollectionUtils.isEmpty(this.filters)) {
                throw new MissingValueException("Filter.filters cannot be empty for compound op");
            }
            else if (!this.op().isCompound() && (StringUtils.isBlank(this.field) || CollectionUtils.isEmpty(this.values()))) {
                throw new MissingValueException("Filter.values and Filter.field cannot be empty for non-compound op");
            }

            Filter filter = new Filter();
            filter.setOp(op);
            if(op.isCompound()) {
                filter.setFilters(filters);
            }
            else {
                filter.setField(field);
                filter.setValues(values);
            }
            return filter;
        }
    }
}
