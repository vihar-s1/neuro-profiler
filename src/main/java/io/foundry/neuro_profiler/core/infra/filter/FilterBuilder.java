/*
 * Created On: 2025-08-23 23:13:15
 * Project: neuro-profiler
 */
package io.foundry.neuro_profiler.core.infra.filter;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;

public final class FilterBuilder {

	private FilterBuilder() {}

	// Compound operators
	public static Filter and(Filter... filters) {
		return new Filter().withOp(Filter.Op.AND).withFilters(Arrays.asList(filters));
	}

	public static Filter or(Filter... filters) {
		return new Filter().withOp(Filter.Op.OR).withFilters(Arrays.asList(filters));
	}

	public static Filter not(Filter filter) {
		return new Filter().withOp(Filter.Op.NOT).addFilter(filter);
	}

	// Comparison operators
	public static Filter equals(String field, Object value) {
		return new Filter().withOp(Filter.Op.EQUALS).withField(field).addValue(value);
	}

	public static Filter notEquals(String field, Object value) {
		return new Filter().withOp(Filter.Op.NOT_EQUALS).withField(field).addValue(value);
	}

	public static Filter lessThan(String field, Comparable<?> value) {
		return new Filter().withOp(Filter.Op.LT).withField(field).addValue(value);
	}

	public static Filter lessThanOrEqual(String field, Comparable<?> value) {
		return new Filter().withOp(Filter.Op.LTE).withField(field).addValue(value);
	}

	public static Filter greaterThan(String field, Comparable<?> value) {
		return new Filter().withOp(Filter.Op.GT).withField(field).addValue(value);
	}

	public static Filter greaterThanOrEqual(String field, Comparable<?> value) {
		return new Filter().withOp(Filter.Op.GTE).withField(field).addValue(value);
	}

	// Collection operators
	public static Filter in(String field, Collection<?> values) {
		return new Filter().withOp(Filter.Op.IN).withField(field).withValues(new ArrayList<>(values));
	}

	public static Filter in(String field, Object... values) {
		return in(field, Arrays.asList(values));
	}

	public static Filter notIn(String field, Collection<?> values) {
		return new Filter().withOp(Filter.Op.NOT_IN).withField(field).withValues(new ArrayList<>(values));
	}

	public static Filter notIn(String field, Object... values) {
		return notIn(field, Arrays.asList(values));
	}

	// String operators
	public static Filter contains(String field, String value) {
		return new Filter().withOp(Filter.Op.CONTAINS).withField(field).addValue(value);
	}

	public static Filter containsIgnoreCase(String field, String value) {
		return new Filter().withOp(Filter.Op.ICONTAINS).withField(field).addValue(value);
	}

    // field operators
    public static Filter isPresent(String field) {
        return new Filter().withOp(Filter.Op.IS_PRESENT).withField(field).addValue(true);
    }

    public static Filter isNotPresent(String field) {
        return new Filter().withOp(Filter.Op.IS_PRESENT).withField(field).addValue(false);
    }

	// Convenience methods for common patterns
	public static Filter isNull(String field) {
		return equals(field, null);
	}

	public static Filter isNotNull(String field) {
		return notEquals(field, null);
	}

	// Range queries
	public static Filter between(String field, Comparable<?> lower, Comparable<?> upper) {
		return and(
				greaterThanOrEqual(field, lower),
				lessThanOrEqual(field, upper)
		);
	}

	public static Filter notBetween(String field, Comparable<?> lower, Comparable<?> upper) {
		return not(between(field, lower, upper));
	}

}
