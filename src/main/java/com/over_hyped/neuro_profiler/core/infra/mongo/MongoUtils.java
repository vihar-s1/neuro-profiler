package com.over_hyped.neuro_profiler.core.infra.mongo;

import com.mongodb.client.model.Filters;
import com.mongodb.client.model.Updates;
import com.over_hyped.neuro_profiler.core.infra.filter.Filter;
import com.over_hyped.neuro_profiler.core.infra.repository.BaseBean;
import com.over_hyped.neuro_profiler.core.infra.update.Operation;
import com.over_hyped.neuro_profiler.core.infra.update.Update;
import com.over_hyped.neuro_profiler.core.infra.utils.CollectionUtils;
import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import org.bson.conversions.Bson;
import org.bson.types.Decimal128;
import org.bson.types.ObjectId;

import java.math.BigDecimal;
import java.util.List;
import java.util.Objects;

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

    public static @Nullable Bson toMongoUpdate(@Nullable Update update) {
        if (Update.isEmpty(update)) {
            return null;
        }

        List<Bson> operations = update.getOperations().parallelStream()
                .map(MongoUtils::toMongoUpdate).filter(Objects::nonNull).toList();
        return CollectionUtils.isEmpty(operations) ? null : Updates.combine(operations);
    }

    public static @Nullable Bson toMongoUpdate(@Nullable Operation operation) {
        if (operation == null || operation.getType() == null) {
            return null;
        }
        return switch (operation.getType()) {
            case SET -> Updates.set(operation.getField(), getFirstValueOrFail(operation));
            case UNSET -> Updates.unset(operation.getField());
            case ADD -> Updates.pushEach(operation.getField(), getValuesOrFail(operation));
            case REMOVE -> Updates.pullAll(operation.getField(), getValuesOrFail(operation));
            case ADD_TO_SET -> Updates.addEachToSet(operation.getField(), getValuesOrFail(operation));
            case REMOVE_FROM_SET -> Updates.pullAll(operation.getField(), getValuesOrFail(operation));
            case INCREMENT -> Updates.inc(operation.getField(), getFirstValueOrFail(operation));
        };
    }

    private static @Nullable Object transformValue(String field, Object value) {
        if (value == null) {
            return null;
        }
        if (BaseBean.ID.equals(field)) {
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

    private static <T> T getFirstValueOrFail(Operation operation) {
        if (operation == null || CollectionUtils.isEmpty(operation.getValues())) {
            throw new IllegalArgumentException("operation.values must have atleast one element");
        }
        // noinspection unchecked
        return (T) transformValue(operation.getField(), operation.getValues().getFirst());
    }

    private static List<Object> getValuesOrFail(Filter filter) {
        if (filter == null || CollectionUtils.isEmpty(filter.getValues())) {
            throw new IllegalArgumentException("Filter.values must have atleast one element");
        }
        return transformValues(filter.getField(), filter.getValues());
    }

    private static List<Object> getValuesOrFail(Operation operation) {
        if (operation == null || CollectionUtils.isEmpty(operation.getValues())) {
            throw new IllegalArgumentException("operation.values must have atleast one element");
        }
        return transformValues(operation.getField(), operation.getValues());
    }
}
