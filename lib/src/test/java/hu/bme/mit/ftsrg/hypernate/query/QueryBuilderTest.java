/* SPDX-License-Identifier: Apache-2.0 */
package hu.bme.mit.ftsrg.hypernate.query;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import hu.bme.mit.ftsrg.hypernate.registry.Registry;
import java.util.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

/** Unit tests for QueryBuilder fluent API. */
@DisplayName("QueryBuilder Tests")
class QueryBuilderTest {

  @Mock private Registry mockRegistry;

  private QueryBuilder<TestEntity> queryBuilder;

  @BeforeEach
  void setUp() {
    MockitoAnnotations.openMocks(this);
    queryBuilder = new QueryBuilder<>(TestEntity.class, mockRegistry);
  }

  @Test
  @DisplayName("where clause with is condition")
  void testWhereIs() {
    QueryBuilder<TestEntity> result =
        (QueryBuilder<TestEntity>) queryBuilder.where("name").is("Alice");

    assertNotNull(queryBuilder.getWhereClause());
    assertEquals(1, queryBuilder.getWhereClause().getCriteria().size());
    assertEquals("name", queryBuilder.getWhereClause().getCriteria().get(0).getFieldName());
  }

  @Test
  @DisplayName("chained AND conditions")
  void testAndCondition() {
    QueryBuilder<TestEntity> result =
        (QueryBuilder<TestEntity>)
            queryBuilder.where("color").is("blue").and("size").greaterThan(10);

    assertEquals(2, queryBuilder.getWhereClause().getCriteria().size());
    assertEquals("color", queryBuilder.getWhereClause().getCriteria().get(0).getFieldName());
    assertEquals("size", queryBuilder.getWhereClause().getCriteria().get(1).getFieldName());
    assertEquals(
        QueryCriteria.Operator.GREATER_THAN,
        queryBuilder.getWhereClause().getCriteria().get(1).getOperator());
  }

  @Test
  @DisplayName("multiple comparison operators")
  void testComparisonOperators() {
    queryBuilder.where("value").greaterThan(100);
    assertEquals(
        QueryCriteria.Operator.GREATER_THAN,
        queryBuilder.getWhereClause().getCriteria().get(0).getOperator());

    queryBuilder = new QueryBuilder<>(TestEntity.class, mockRegistry);
    queryBuilder.where("value").lessThan(50);
    assertEquals(
        QueryCriteria.Operator.LESS_THAN,
        queryBuilder.getWhereClause().getCriteria().get(0).getOperator());

    queryBuilder = new QueryBuilder<>(TestEntity.class, mockRegistry);
    queryBuilder.where("value").in(1, 2, 3);
    assertEquals(
        QueryCriteria.Operator.IN,
        queryBuilder.getWhereClause().getCriteria().get(0).getOperator());
  }

  @Test
  @DisplayName("sort by with order")
  void testSortBy() {
    queryBuilder.sortBy("value", SortOrder.DESC);
    assertEquals("value", queryBuilder.getSortField());
    assertEquals(SortOrder.DESC, queryBuilder.getSortOrder());

    queryBuilder = new QueryBuilder<>(TestEntity.class, mockRegistry);
    queryBuilder.sortBy("name", SortOrder.ASC);
    assertEquals("name", queryBuilder.getSortField());
    assertEquals(SortOrder.ASC, queryBuilder.getSortOrder());
  }

  @Test
  @DisplayName("limit sets max results")
  void testLimit() {
    queryBuilder.limit(25);
    assertEquals(25, queryBuilder.getLimitCount());

    queryBuilder.limit(100);
    assertEquals(100, queryBuilder.getLimitCount());
  }

  @Test
  @DisplayName("fluent chain combination")
  void testFluentChain() {
    queryBuilder
        .where("status")
        .is("active")
        .and("age")
        .greaterThan(18)
        .sortBy("createdAt", SortOrder.DESC)
        .limit(50);

    assertEquals(2, queryBuilder.getWhereClause().getCriteria().size());
    assertEquals("createdAt", queryBuilder.getSortField());
    assertEquals(50, queryBuilder.getLimitCount());
  }

  @Test
  @DisplayName("execute returns mock registry results")
  void testExecute() {
    List<TestEntity> mockResults =
        Arrays.asList(new TestEntity("Alice", 25, "blue"), new TestEntity("Bob", 30, "green"));
    when(mockRegistry.readAll(TestEntity.class)).thenReturn(mockResults);

    QueryBuilder<TestEntity> builder =
        (QueryBuilder<TestEntity>) queryBuilder.where("name").is("Alice");
    List<TestEntity> results = builder.execute();

    assertNotNull(results);
    verify(mockRegistry).readAll(TestEntity.class);
  }

  @Test
  @DisplayName("CouchDB query generation")
  void testCouchDBQueryGeneration() {
    WhereClause clause = new WhereClause("color").is("red").and("size").greaterThan(5);
    String couchDB = clause.toCouchDBQuery();

    assertNotNull(couchDB);
    assertTrue(couchDB.contains("color"));
    assertTrue(couchDB.contains("red"));
    assertTrue(couchDB.contains("size"));
  }

  @Test
  @DisplayName("comparison operators in criteria")
  void testQueryCriteriaOperators() {
    QueryCriteria equals = new QueryCriteria("name", QueryCriteria.Operator.EQUALS, "test");
    QueryCriteria greaterThan = new QueryCriteria("age", QueryCriteria.Operator.GREATER_THAN, 18);
    QueryCriteria inSet =
        new QueryCriteria("status", QueryCriteria.Operator.IN, "active", "pending");

    assertEquals(QueryCriteria.Operator.EQUALS, equals.getOperator());
    assertEquals(QueryCriteria.Operator.GREATER_THAN, greaterThan.getOperator());
    assertEquals(QueryCriteria.Operator.IN, inSet.getOperator());
  }

  @Test
  @DisplayName("SortOrder enum values")
  void testSortOrderEnum() {
    assertEquals(SortOrder.ASC, SortOrder.ASC);
    assertEquals(SortOrder.DESC, SortOrder.DESC);
    assertNotEquals(SortOrder.ASC, SortOrder.DESC);
  }

  @Test
  @DisplayName("where clause with all operators")
  void testAllWhereOperators() {
    WhereClause clause = new WhereClause("field");
    clause.is(1);
    clause.and("field").isNot(2);
    clause.and("field").greaterThan(3);
    clause.and("field").greaterThanOrEqual(4);
    clause.and("field").lessThan(5);
    clause.and("field").lessThanOrEqual(6);
    clause.and("field").in(7, 8, 9);
    clause.and("field").notIn(10, 11);
    clause.and("field").contains("test");

    assertEquals(9, clause.getCriteria().size());
  }

  // Test entity class
  static class TestEntity {
    String name;
    int age;
    String color;

    TestEntity(String name, int age, String color) {
      this.name = name;
      this.age = age;
      this.color = color;
    }
  }
}
