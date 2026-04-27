/* SPDX-License-Identifier: Apache-2.0 */
package hu.bme.mit.ftsrg.hypernate.query;

import hu.bme.mit.ftsrg.hypernate.registry.Registry;
import java.util.ArrayList;
import java.util.List;

/**
 * Fluent query builder implementation for Hypernate.
 *
 * <p>Enables type-safe querying with WHERE conditions, sorting, and result limiting. Uses CouchDB
 * query syntax under the hood for future Fabric integration.
 *
 * @param <T> the entity type being queried
 */
public class QueryBuilder<T> implements RichQuery.WhereClauseProxy<T> {

  private final Class<T> entityType;
  private final Registry registry;
  private WhereClause whereClause;
  private String sortField;
  private SortOrder sortOrder;
  private int limitCount;

  /**
   * Create a new query builder for the specified entity type.
   *
   * @param entityType the class of entities to query
   * @param registry the Hypernate registry
   */
  public QueryBuilder(Class<T> entityType, Registry registry) {
    this.entityType = entityType;
    this.registry = registry;
    this.sortOrder = SortOrder.ASC;
    this.limitCount = Integer.MAX_VALUE;
  }

  @Override
  public RichQuery.WhereClauseProxy<T> where(String fieldName) {
    this.whereClause = new WhereClause(fieldName);
    return this;
  }

  @Override
  public RichQuery.WhereClauseProxy<T> and(String fieldName) {
    if (whereClause == null) {
      whereClause = new WhereClause(fieldName);
    } else {
      whereClause.and(fieldName);
    }
    return this;
  }

  @Override
  public RichQuery.WhereClauseProxy<T> is(Object value) {
    ensureWhereClause();
    whereClause.is(value);
    return this;
  }

  @Override
  public RichQuery.WhereClauseProxy<T> isNot(Object value) {
    ensureWhereClause();
    whereClause.isNot(value);
    return this;
  }

  @Override
  public RichQuery.WhereClauseProxy<T> greaterThan(Object value) {
    ensureWhereClause();
    whereClause.greaterThan(value);
    return this;
  }

  @Override
  public RichQuery.WhereClauseProxy<T> greaterThanOrEqual(Object value) {
    ensureWhereClause();
    whereClause.greaterThanOrEqual(value);
    return this;
  }

  @Override
  public RichQuery.WhereClauseProxy<T> lessThan(Object value) {
    ensureWhereClause();
    whereClause.lessThan(value);
    return this;
  }

  @Override
  public RichQuery.WhereClauseProxy<T> lessThanOrEqual(Object value) {
    ensureWhereClause();
    whereClause.lessThanOrEqual(value);
    return this;
  }

  @Override
  public RichQuery.WhereClauseProxy<T> in(Object... values) {
    ensureWhereClause();
    whereClause.in(values);
    return this;
  }

  @Override
  public RichQuery.WhereClauseProxy<T> notIn(Object... values) {
    ensureWhereClause();
    whereClause.notIn(values);
    return this;
  }

  @Override
  public RichQuery.WhereClauseProxy<T> contains(String substring) {
    ensureWhereClause();
    whereClause.contains(substring);
    return this;
  }

  @Override
  public RichQuery<T> sortBy(String fieldName, SortOrder order) {
    this.sortField = fieldName;
    this.sortOrder = order;
    return this;
  }

  @Override
  public RichQuery<T> limit(int maxResults) {
    if (maxResults < 1) {
      throw new IllegalArgumentException("Limit must be >= 1, got: " + maxResults);
    }
    this.limitCount = maxResults;
    return this;
  }

  @Override
  public List<T> execute() {
    // For now, return all entities and filter/sort in memory
    // Future: integrate with CouchDB queries via Fabric

    List<T> allEntities = registry.readAll(entityType);

    // Apply filtering
    if (whereClause != null) {
      allEntities = filterByWhereClause(allEntities);
    }

    // Apply sorting
    if (sortField != null && sortOrder != null) {
      sortResults(allEntities);
    }

    // Apply limit
    if (limitCount < Integer.MAX_VALUE && allEntities.size() > limitCount) {
      allEntities = new ArrayList<>(allEntities.subList(0, limitCount));
    }

    return allEntities;
  }

  private List<T> filterByWhereClause(List<T> entities) {
    // In-memory filtering based on criteria
    // This is a placeholder implementation
    // Actual implementation would parse CouchDB query into predicates
    List<QueryCriteria> criteria = whereClause.getCriteria();

    List<T> filtered = new ArrayList<>();
    for (T entity : entities) {
      boolean match = true;
      for (QueryCriteria criterion : criteria) {
        if (!matchesCriterion(entity, criterion)) {
          match = false;
          break;
        }
      }
      if (match) {
        filtered.add(entity);
      }
    }
    return filtered;
  }

  private boolean matchesCriterion(T entity, QueryCriteria criterion) {
    // Extract field value via reflection and compare
    try {
      Object fieldValue = getFieldValue(entity, criterion.getFieldName());
      if (fieldValue == null) {
        return false;
      }

      switch (criterion.getOperator()) {
        case EQUALS:
          return fieldValue.equals(criterion.getValues()[0]);
        case NOT_EQUALS:
          return !fieldValue.equals(criterion.getValues()[0]);
        case GREATER_THAN:
          return compareValues(fieldValue, criterion.getValues()[0]) > 0;
        case GREATER_THAN_OR_EQUAL:
          return compareValues(fieldValue, criterion.getValues()[0]) >= 0;
        case LESS_THAN:
          return compareValues(fieldValue, criterion.getValues()[0]) < 0;
        case LESS_THAN_OR_EQUAL:
          return compareValues(fieldValue, criterion.getValues()[0]) <= 0;
        case IN:
          for (Object val : criterion.getValues()) {
            if (fieldValue.equals(val)) {
              return true;
            }
          }
          return false;
        case NOT_IN:
          for (Object val : criterion.getValues()) {
            if (fieldValue.equals(val)) {
              return false;
            }
          }
          return true;
        case CONTAINS:
          return fieldValue.toString().contains(criterion.getValues()[0].toString());
        default:
          throw new IllegalArgumentException("Unknown operator: " + criterion.getOperator());
      }
    } catch (NoSuchFieldException e) {
      throw new IllegalArgumentException(
          "Field not found for query: "
              + criterion.getFieldName()
              + " on "
              + entity.getClass().getName(),
          e);
    } catch (IllegalAccessException e) {
      throw new IllegalArgumentException("Cannot access field: " + criterion.getFieldName(), e);
    } catch (ClassCastException e) {
      throw new IllegalArgumentException(
          "Type mismatch in comparison for field: " + criterion.getFieldName(), e);
    }
  }

  private Object getFieldValue(T entity, String fieldName)
      throws NoSuchFieldException, IllegalAccessException {
    if (entity == null) {
      throw new IllegalArgumentException("Entity cannot be null");
    }

    java.lang.reflect.Field field = entity.getClass().getDeclaredField(fieldName);
    field.setAccessible(true);

    try {
      return field.get(entity);
    } catch (IllegalAccessException e) {
      // Shouldn't happen after setAccessible(true), but if it does, propagate
      throw new IllegalAccessException("Cannot access field " + fieldName + ": " + e.getMessage());
    }
  }

  private int compareValues(Object a, Object b) {
    if (a == null && b == null) return 0;
    if (a == null) return 1; // null values sort last
    if (b == null) return -1;

    if (!(a instanceof Comparable)) {
      throw new IllegalArgumentException("Not comparable: " + a.getClass());
    }
    if (!(b instanceof Comparable)) {
      throw new IllegalArgumentException("Not comparable: " + b.getClass());
    }

    try {
      @SuppressWarnings("unchecked")
      Comparable<Object> comp = (Comparable<Object>) a;
      return comp.compareTo(b);
    } catch (ClassCastException e) {
      throw new IllegalArgumentException("Type mismatch in comparison", e);
    }
  }

  private void sortResults(List<T> entities) {
    entities.sort(
        (e1, e2) -> {
          try {
            Object v1 = getFieldValue(e1, sortField);
            Object v2 = getFieldValue(e2, sortField);

            int cmp = compareValues(v1, v2);
            return sortOrder == SortOrder.ASC ? cmp : -cmp;
          } catch (Exception e) {
            throw new RuntimeException("Error sorting by field: " + sortField, e);
          }
        });
  }

  private void ensureWhereClause() {
    if (whereClause == null) {
      throw new IllegalStateException("where() must be called before using comparison operators");
    }
  }

  /**
   * Get the WHERE clause criteria (for testing and introspection).
   *
   * @return the current WHERE clause, or null if none set
   */
  public WhereClause getWhereClause() {
    return whereClause;
  }

  /**
   * Get the sort field (for testing and introspection).
   *
   * @return the sort field name, or null if none set
   */
  public String getSortField() {
    return sortField;
  }

  /**
   * Get the sort order (for testing and introspection).
   *
   * @return the sort order
   */
  public SortOrder getSortOrder() {
    return sortOrder;
  }

  /**
   * Get the limit count (for testing and introspection).
   *
   * @return the maximum result count
   */
  public int getLimitCount() {
    return limitCount;
  }
}
