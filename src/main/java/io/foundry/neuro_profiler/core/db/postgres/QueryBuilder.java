package io.foundry.neuro_profiler.core.db.postgres;

import io.foundry.neuro_profiler.core.infra.filter.Filter;
import io.foundry.neuro_profiler.core.infra.filter.FilterBuilder;
import io.foundry.neuro_profiler.core.infra.filter.FilterUtils;
import io.foundry.neuro_profiler.core.infra.query.MatchQuery;
import io.foundry.neuro_profiler.core.infra.query.Page;
import io.foundry.neuro_profiler.core.infra.query.Sort;
import io.foundry.neuro_profiler.core.infra.update.Operation;
import io.foundry.neuro_profiler.core.infra.update.Update;
import io.foundry.neuro_profiler.core.infra.update.UpdateUtils;
import io.foundry.neuro_profiler.core.infra.utils.CollectionUtils;
import jakarta.annotation.Nullable;
import jakarta.persistence.EntityManager;
import jakarta.persistence.Query;
import jakarta.persistence.criteria.*;

import java.util.Collection;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

// package-private class --- only accessible inside current package
final class QueryBuilder {

    static <T> Query createFindQuery(EntityManager em, Class<T> entityClass, MatchQuery query) {
        CriteriaBuilder cb = em.getCriteriaBuilder();
        CriteriaQuery<T> cq = cb.createQuery(entityClass);
        Root<T> root = cq.from(entityClass);

        cq.select(root);
        Predicate predicate = buildPredicate(cb, root, query.getFilter());
        if (predicate != null) {
            cq.where(predicate);
        }
        List<Order> sortOrders = buildSortOrders(cb, root, query.getSorts());
        if (sortOrders != null) {
            cq.orderBy(sortOrders);
        }
        return applyPagination(em.createQuery(cq), query.getPage());
    }

    static <T> Query createUpdateQuery(EntityManager em, Class<T> entityClass,
                                                           MatchQuery query, Update update) {
        CriteriaBuilder cb = em.getCriteriaBuilder();
        CriteriaUpdate<T> cu = cb.createCriteriaUpdate(entityClass);
        Root<T> root = cu.from(entityClass);

        applyUpdateOperations(cb, cu, root, update.getOperations());
        Predicate predicate = buildPredicate(cb, root, query.getFilter());
        if (predicate != null) {
            cu.where(predicate);
        }
        return applyPagination(em.createQuery(cu), query.getPage());
    }

    static <T> Query createDeleteQuery(EntityManager em, Class<T> entityClass, MatchQuery query) {
        CriteriaBuilder cb = em.getCriteriaBuilder();
        CriteriaDelete<T> cd = cb.createCriteriaDelete(entityClass);
        Root<T> root = cd.from(entityClass);

        Predicate predicate = buildPredicate(cb, root, query.getFilter());
        if (predicate != null) {
            cd.where(predicate);
        }
        return applyPagination(em.createQuery(cd), query.getPage());
    }

    static <T> Query createCountQuery(EntityManager em, Class<T> entityClass, MatchQuery query) {
        CriteriaBuilder cb = em.getCriteriaBuilder();
        CriteriaQuery<Long> cq = cb.createQuery(Long.class);
        Root<T> root = cq.from(entityClass);

        cq.select(cb.count(root));

        Predicate predicate = buildPredicate(cb, root, query.getFilter());
        if (predicate != null) {
            cq.where(predicate);
        }

        return em.createQuery(cq);
    }

    static MatchQuery createIdQuery(Object id) {
        MatchQuery query = new MatchQuery();
        query.setFilter(FilterBuilder.equals("id", id));
        return query;
    }

    // Helper methods for filter, sorting, pagination, etc.
    private static @Nullable <T> Predicate buildPredicate(CriteriaBuilder cb, Root<T> root, Filter filter) {
        if (filter == null) {
            return null;
        }

        return switch (filter.getOp()) {
            case AND -> cb.and(filter.getFilters().stream().map(subFilter -> buildPredicate(cb, root, subFilter)).filter(Objects::nonNull).toList());
            case OR -> cb.or(filter.getFilters().stream().map(subFilter -> buildPredicate(cb, root, subFilter)).filter(Objects::nonNull).toList());
            case NOT -> cb.not(buildPredicate(cb, root, FilterUtils.getFirstSubFilter(filter)));
            case EQUALS -> cb.equal(root.get(filter.getField()), FilterUtils.getFirstValue(filter));
            case NOT_EQUALS -> cb.notEqual(root.get(filter.getField()), FilterUtils.getFirstValue(filter));
            case IN -> cb.in(root.get(filter.getField())).in(filter.getValues());
            case NOT_IN -> cb.in(root.get(filter.getField())).in(filter.getValues()).not();
            case LT -> {
                Path<? extends Number> numberField = root.get(filter.getField());
                Number number = FilterUtils.getFirstValue(filter);
                yield cb.lt(numberField, number);
            }
            case LTE -> {
                Path<? extends Number> numberField = root.get(filter.getField());
                Number number = FilterUtils.getFirstValue(filter);
                yield cb.le(numberField, number);
            }
            case GT -> {
                Path<? extends Number> numberField = root.get(filter.getField());
                Number number = FilterUtils.getFirstValue(filter);
                yield cb.gt(numberField, number);
            }
            case GTE -> {
                Path<? extends Number> numberField = root.get(filter.getField());
                Number number = FilterUtils.getFirstValue(filter);
                yield cb.ge(numberField, number);
            }
            case CONTAINS -> {
                Expression<String> stringField = root.get(filter.getField()).as(String.class);
                String pattern = "%" + FilterUtils.getFirstValue(filter) + "%";
                yield cb.like(stringField, pattern);
            }
            case ICONTAINS -> {
                Expression<String> stringField = root.get(filter.getField()).as(String.class);
                String pattern = ("%" + FilterUtils.getFirstValue(filter) + "%").toLowerCase();
                yield cb.like(cb.lower(stringField), pattern);
            }
            case IS_PRESENT -> {
                Expression<?> field = root.get(filter.getField());
                yield FilterUtils.getFirstValue(filter) ? cb.isNotNull(field) : cb.isNull(field);
            }
        };
    }

    private static @Nullable <T> List<Order> buildSortOrders(CriteriaBuilder cb, Root<T> root, List<Sort> sorts) {
        if (CollectionUtils.isEmpty(sorts)) {
            return null;
        }
        return sorts.stream().map(sort -> switch (sort.getOrder()) {
            case ASC -> cb.asc(root.get(sort.getField()));
            case DESC -> cb.desc(root.get(sort.getField()));
        }).toList();
    }

    private static Query applyPagination(Query query, Page page) {
        if (page == null) {
            return query;
        }
        return query.setFirstResult(page.getOffset()).setMaxResults(page.getLimit());
    }

	private static <T> void applyUpdateOperations(CriteriaBuilder cb, CriteriaUpdate<?> cu, Root<T> root, Collection<Operation> operations) {
		CollectionUtils.consumeValues(operations, operation -> {
			if (operation.getValues() == null || operation.getValues().isEmpty()) {
				return;
			}
			Path<Object> fieldPath = root.get(operation.getField());
			switch (operation.getType()) {
				case SET -> cu.set(fieldPath, (Object) UpdateUtils.getFirstValue(operation));
				case UNSET -> cu.set(fieldPath, (Object) null);
				case ADD_TO_SET -> applyAddToSetOperation(cb, cu, operation, fieldPath);
				case REMOVE_FROM_SET -> applyRemoveFromSetOperation(cb, cu, operation, fieldPath);
				case INCREMENT -> applyIncrementOperation(cb, cu, operation, fieldPath);
			}
		});
	}

    private static void applyAddToSetOperation(CriteriaBuilder cb, CriteriaUpdate<?> cu, Operation operation, Path<Object> fieldPath) {
        throw new UnsupportedOperationException("ADD_TO_SET operation requires JSONB or custom implementation");
    }

    private static void applyRemoveFromSetOperation(CriteriaBuilder cb, CriteriaUpdate<?> cu, Operation operation, Path<Object> fieldPath) {
        throw new UnsupportedOperationException("REMOVE_FROM_SET operation requires JSONB or custom implementation");
    }

    private static void applyIncrementOperation(CriteriaBuilder cb, CriteriaUpdate<?> cu, Operation operation, Path<Object> fieldPath) {
        Object value = UpdateUtils.getFirstValue(operation);
        if (value instanceof Number numberValue) {
            Expression<Number> currentValue = fieldPath.as(Number.class);
            Expression<Number> incrementValue = cb.literal(numberValue);
            cu.set(fieldPath, Optional.ofNullable(cb.sum(currentValue, incrementValue)));
        }
    }
}
