package com.over_hyped.neuro_profiler.core.infra.mongo;

import com.mongodb.client.model.Filters;
import com.over_hyped.neuro_profiler.core.infra.filter.Filter;
import com.over_hyped.neuro_profiler.core.infra.utils.CollectionUtils;
import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import org.bson.conversions.Bson;
import org.bson.types.Decimal128;
import org.bson.types.ObjectId;

import java.math.BigDecimal;
import java.util.List;

public final class MongoUtils {

    public static @Nonnull Bson toMongoFilter(@Nullable Filter filter) {
        if (filter == null) {
            return Filters.empty();
        }

        return switch (filter.getOp()) {
            case AND -> Filters.and(CollectionUtils.transformToList(filter.getFilters(), MongoUtils::toMongoFilter));
            case OR -> Filters.or(CollectionUtils.transformToList(filter.getFilters(), MongoUtils::toMongoFilter));
            case NOT -> {
                Bson innerFilter = filter.getFilters().size() == 1 ? toMongoFilter(filter.getFilters().getFirst()) :
                        Filters.and(CollectionUtils.transformToList(filter.getFilters(), MongoUtils::toMongoFilter));
                yield Filters.not(innerFilter);
            }
            case EQUALS -> Filters.eq(filter.getField(), getFirstValueOrFail(filter));
            case NOT_EQUALS -> Filters.ne(filter.getField(), getFirstValueOrFail(filter));
            case IN -> Filters.in(filter.getField(), getValuesOrFail(filter));
            case NOT_IN -> Filters.nin(filter.getField(), getValuesOrFail(filter));
            case LT -> Filters.lt(filter.getField(), getFirstValueOrFail(filter));
            case LTE -> Filters.lte(filter.getField(), getFirstValueOrFail(filter));
            case GT -> Filters.gt(filter.getField(), getFirstValueOrFail(filter));
            case GTE -> Filters.gte(filter.getField(), getFirstValueOrFail(filter));
            case CONTAINS -> Filters.regex(filter.getField(), String.valueOf(getFirstValueOrFail(filter)));
            case ICONTAINS -> Filters.regex(filter.getField(), String.valueOf(getValuesOrFail(filter)), "i");
        };
    }

    private static @Nullable Object transformValue(String field, Object value) {
        if (value == null) {
            return null;
        }
        if (MongoBean.ID.equals(field)) {
            String valueStr = String.valueOf(value);
            if (ObjectId.isValid(valueStr)) {
                return new ObjectId(valueStr);
            }
        }
        if (value instanceof Double || value instanceof Float) {
            return new Decimal128(new BigDecimal(value.toString()));
        }
        return value;
    }
    
    private static @Nonnull List<Object> transformValues(String field, List<Object> values) {
        return CollectionUtils.transformToList(values, value -> transformValue(field, value));
    }
    
    private static Object getFirstValueOrFail(Filter filter) {
        if (filter == null || CollectionUtils.isEmpty(filter.getValues())) {
            throw new IllegalArgumentException("Filter.values must have atleast one element");
        }
        return transformValue(filter.getField(), filter.getValues().getFirst());
    }
    
    private static List<Object> getValuesOrFail(Filter filter) {
        if (filter == null || CollectionUtils.isEmpty(filter.getValues())) {
            throw new IllegalArgumentException("Filter.values must have atleast one element");
        }
        return transformValues(filter.getField(), filter.getValues());
    }
}
