/* SPDX-License-Identifier: Apache-2.0 */
package hu.bme.mit.ftsrg.hypernate.query;

import java.util.List;

/**
 * Fluent API for building rich queries against the Hypernate registry.
 *
 * <p>Supports WHERE conditions, sorting, and result limiting:
 *
 * <pre>
 * List&lt;Asset&gt; results = registry.query(Asset.class)
 *     .where("color").is("blue")
 *     .and("size").greaterThan(10)
 *     .and("owner").in("Alice", "Bob")
 *     .sortBy("value", SortOrder.DESC)
 *     .limit(50)
 *     .execute();
 * </pre>
 *
 * @param <T> the entity type being queried
 */
public interface RichQuery<T> {

  /**
   * Start filtering with a WHERE clause on the specified field.
   *
   * @param fieldName the name of the field to filter on
   * @return a WhereClause builder for chaining conditions
   */
  WhereClauseProxy<T> where(String fieldName);

  /**
   * Sort results by the specified field in the given order.
   *
   * @param fieldName the field to sort by
   * @param order the sort direction (ASC or DESC)
   * @return this query for chaining
   */
  RichQuery<T> sortBy(String fieldName, SortOrder order);

  /**
   * Limit the number of results returned.
   *
   * @param maxResults the maximum number of results to return
   * @return this query for chaining
   */
  RichQuery<T> limit(int maxResults);

  /**
   * Execute the query and return results.
   *
   * @return list of entities matching the query criteria
   */
  List<T> execute();

  /**
   * Proxy interface to allow returning to RichQuery from WhereClause operations. This enables the
   * fluent chain: query.where("field").is("value").and("field2")...
   */
  interface WhereClauseProxy<T> extends RichQuery<T> {
    /**
     * Add another condition ANDed to the current WHERE clause.
     *
     * @param fieldName the next field to filter on
     * @return a WhereClause proxy for chaining conditions
     */
    WhereClauseProxy<T> and(String fieldName);

    /**
     * Add an equality condition: field == value.
     *
     * @param value the value to match
     * @return a WhereClause proxy for continued chaining
     */
    WhereClauseProxy<T> is(Object value);

    /**
     * Add an inequality condition: field != value.
     *
     * @param value the value to not match
     * @return a WhereClause proxy for continued chaining
     */
    WhereClauseProxy<T> isNot(Object value);

    /**
     * Add a "greater than" condition: field > value.
     *
     * @param value the lower bound (exclusive)
     * @return a WhereClause proxy for continued chaining
     */
    WhereClauseProxy<T> greaterThan(Object value);

    /**
     * Add a "greater than or equal" condition: field >= value.
     *
     * @param value the lower bound (inclusive)
     * @return a WhereClause proxy for continued chaining
     */
    WhereClauseProxy<T> greaterThanOrEqual(Object value);

    /**
     * Add a "less than" condition: field < value.
     *
     * @param value the upper bound (exclusive)
     * @return a WhereClause proxy for continued chaining
     */
    WhereClauseProxy<T> lessThan(Object value);

    /**
     * Add a "less than or equal" condition: field <= value.
     *
     * @param value the upper bound (inclusive)
     * @return a WhereClause proxy for continued chaining
     */
    WhereClauseProxy<T> lessThanOrEqual(Object value);

    /**
     * Add an "in set" condition: field IN [values...].
     *
     * @param values the allowed values
     * @return a WhereClause proxy for continued chaining
     */
    WhereClauseProxy<T> in(Object... values);

    /**
     * Add a "not in set" condition: field NOT IN [values...].
     *
     * @param values the disallowed values
     * @return a WhereClause proxy for continued chaining
     */
    WhereClauseProxy<T> notIn(Object... values);

    /**
     * Add a "contains substring" condition.
     *
     * @param substring the substring to search for
     * @return a WhereClause proxy for continued chaining
     */
    WhereClauseProxy<T> contains(String substring);
  }
}
