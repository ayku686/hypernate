/* SPDX-License-Identifier: Apache-2.0 */
package hu.bme.mit.ftsrg.hypernate.query;

import java.util.ArrayList;
import java.util.List;

/**
 * Fluent builder for chaining WHERE clause conditions with AND logic.
 *
 * <p>Example usage:
 *
 * <pre>
 * WhereClause clause = new WhereClause("color")
 *     .is("blue")
 *     .and("size").greaterThan(10)
 *     .and("owner").in("Alice", "Bob");
 * </pre>
 */
public class WhereClause {

  private final List<QueryCriteria> criteria = new ArrayList<>();
  private String currentField;

  /**
   * Create a new WHERE clause starting with the specified field.
   *
   * @param fieldName the first field to filter on
   */
  public WhereClause(String fieldName) {
    this.currentField = fieldName;
  }

  /**
   * Add an equality condition on the current field: field == value.
   *
   * @param value the value to match
   * @return this builder for chaining
   */
  public WhereClause is(Object value) {
    criteria.add(new QueryCriteria(currentField, QueryCriteria.Operator.EQUALS, value));
    return this;
  }

  /**
   * Add an inequality condition on the current field: field != value.
   *
   * @param value the value to not match
   * @return this builder for chaining
   */
  public WhereClause isNot(Object value) {
    criteria.add(new QueryCriteria(currentField, QueryCriteria.Operator.NOT_EQUALS, value));
    return this;
  }

  /**
   * Add a "greater than" condition on the current field: field > value.
   *
   * @param value the lower bound (exclusive)
   * @return this builder for chaining
   */
  public WhereClause greaterThan(Object value) {
    criteria.add(new QueryCriteria(currentField, QueryCriteria.Operator.GREATER_THAN, value));
    return this;
  }

  /**
   * Add a "greater than or equal" condition: field >= value.
   *
   * @param value the lower bound (inclusive)
   * @return this builder for chaining
   */
  public WhereClause greaterThanOrEqual(Object value) {
    criteria.add(
        new QueryCriteria(currentField, QueryCriteria.Operator.GREATER_THAN_OR_EQUAL, value));
    return this;
  }

  /**
   * Add a "less than" condition on the current field: field < value.
   *
   * @param value the upper bound (exclusive)
   * @return this builder for chaining
   */
  public WhereClause lessThan(Object value) {
    criteria.add(new QueryCriteria(currentField, QueryCriteria.Operator.LESS_THAN, value));
    return this;
  }

  /**
   * Add a "less than or equal" condition: field <= value.
   *
   * @param value the upper bound (inclusive)
   * @return this builder for chaining
   */
  public WhereClause lessThanOrEqual(Object value) {
    criteria.add(new QueryCriteria(currentField, QueryCriteria.Operator.LESS_THAN_OR_EQUAL, value));
    return this;
  }

  /**
   * Add an "in set" condition: field IN [values...].
   *
   * @param values the allowed values
   * @return this builder for chaining
   */
  public WhereClause in(Object... values) {
    criteria.add(new QueryCriteria(currentField, QueryCriteria.Operator.IN, values));
    return this;
  }

  /**
   * Add a "not in set" condition: field NOT IN [values...].
   *
   * @param values the disallowed values
   * @return this builder for chaining
   */
  public WhereClause notIn(Object... values) {
    criteria.add(new QueryCriteria(currentField, QueryCriteria.Operator.NOT_IN, values));
    return this;
  }

  /**
   * Add a "contains substring" condition.
   *
   * @param substring the substring to search for
   * @return this builder for chaining
   */
  public WhereClause contains(String substring) {
    criteria.add(new QueryCriteria(currentField, QueryCriteria.Operator.CONTAINS, substring));
    return this;
  }

  /**
   * Move to the next field and AND it with previous conditions.
   *
   * @param fieldName the next field to filter on
   * @return this builder for chaining
   */
  public WhereClause and(String fieldName) {
    this.currentField = fieldName;
    return this;
  }

  /**
   * Get all criteria collected so far (for AND'ing together).
   *
   * @return immutable list of query criteria
   */
  public List<QueryCriteria> getCriteria() {
    return new ArrayList<>(criteria);
  }

  /**
   * Convert all criteria to a CouchDB query filter.
   *
   * @return CouchDB selector string (for internal use)
   */
  public String toCouchDBQuery() {
    if (criteria.isEmpty()) {
      return "{}";
    }
    StringBuilder sb = new StringBuilder("{");
    for (int i = 0; i < criteria.size(); i++) {
      if (i > 0) sb.append(", ");
      sb.append(criteria.get(i).toCouchDBSelector());
    }
    sb.append("}");
    return sb.toString();
  }

  @Override
  public String toString() {
    return criteria.toString();
  }
}
