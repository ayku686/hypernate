/* SPDX-License-Identifier: Apache-2.0 */
package hu.bme.mit.ftsrg.hypernate.query;

import lombok.Getter;

/** Represents a single query criterion (field, operator, values). */
@Getter
public class QueryCriteria {

  private final String fieldName;
  private final Operator operator;
  private final Object[] values;

  /** Enum representing comparison operators for query conditions. */
  public enum Operator {
    /** Exact equality: field == value */
    EQUALS("$eq"),
    /** Not equal: field != value */
    NOT_EQUALS("$ne"),
    /** Greater than: field > value */
    GREATER_THAN("$gt"),
    /** Greater than or equal: field >= value */
    GREATER_THAN_OR_EQUAL("$gte"),
    /** Less than: field < value */
    LESS_THAN("$lt"),
    /** Less than or equal: field <= value */
    LESS_THAN_OR_EQUAL("$lte"),
    /** Value is in array: field IN [values] */
    IN("$in"),
    /** Value is not in array: field NOT IN [values] */
    NOT_IN("$nin"),
    /** String contains substring */
    CONTAINS("$regex");

    private final String couchDBOperator;

    Operator(String couchDBOperator) {
      this.couchDBOperator = couchDBOperator;
    }

    public String getCouchDBOperator() {
      return couchDBOperator;
    }
  }

  /**
   * Create a new query criterion.
   *
   * @param fieldName the name of the field to query
   * @param operator the comparison operator
   * @param values the values to compare against
   */
  public QueryCriteria(String fieldName, Operator operator, Object... values) {
    this.fieldName = fieldName;
    this.operator = operator;
    this.values = values;
  }

  /**
   * Convert this criterion to CouchDB query format.
   *
   * @return a string representation of the CouchDB selector
   */
  public String toCouchDBSelector() {
    if (values.length == 0) {
      throw new IllegalArgumentException("Query criterion must have at least one value");
    }

    String value = values[0].toString();

    switch (operator) {
      case EQUALS:
        return "\"" + fieldName + "\": " + formatValue(value);
      case NOT_EQUALS:
        return "\"" + fieldName + "\": {\"$ne\": " + formatValue(value) + "}";
      case GREATER_THAN:
        return "\"" + fieldName + "\": {\"$gt\": " + formatValue(value) + "}";
      case GREATER_THAN_OR_EQUAL:
        return "\"" + fieldName + "\": {\"$gte\": " + formatValue(value) + "}";
      case LESS_THAN:
        return "\"" + fieldName + "\": {\"$lt\": " + formatValue(value) + "}";
      case LESS_THAN_OR_EQUAL:
        return "\"" + fieldName + "\": {\"$lte\": " + formatValue(value) + "}";
      case IN:
        return "\"" + fieldName + "\": {\"$in\": [" + formatValues(values) + "]}";
      case NOT_IN:
        return "\"" + fieldName + "\": {\"$nin\": [" + formatValues(values) + "]}";
      case CONTAINS:
        return "\"" + fieldName + "\": {\"$regex\": \"" + value + "\"}";
      default:
        throw new IllegalArgumentException("Unknown operator: " + operator);
    }
  }

  private String formatValue(String value) {
    // Try to parse as number
    try {
      Double.parseDouble(value);
      return value; // Return as is (JSON number)
    } catch (NumberFormatException e) {
      return "\"" + value + "\""; // Return as string
    }
  }

  private String formatValues(Object[] vals) {
    StringBuilder sb = new StringBuilder();
    for (int i = 0; i < vals.length; i++) {
      if (i > 0) sb.append(", ");
      sb.append(formatValue(vals[i].toString()));
    }
    return sb.toString();
  }

  @Override
  public String toString() {
    return fieldName + " " + operator + " " + java.util.Arrays.toString(values);
  }
}
