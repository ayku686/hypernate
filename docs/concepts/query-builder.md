# Query Builder Feature

## Overview

The Hypernate Query Builder provides a fluent, type-safe API for querying entities from the Fabric ledger with advanced filtering, sorting, and limiting capabilities. It abstracts CouchDB query syntax while maintaining clean, readable code.

## Architecture

The query system consists of five main components:

### 1. **SortOrder Enum**
Specifies result ordering direction:
```java
public enum SortOrder {
  ASC,   // Ascending order
  DESC   // Descending order
}
```

### 2. **QueryCriteria**
Represents a single query criterion (field + operator + values). Internally maps to CouchDB operators:
- `EQUALS` ($eq) - Exact match
- `NOT_EQUALS` ($ne) - Not equal
- `GREATER_THAN` ($gt) - Greater than
- `GREATER_THAN_OR_EQUAL` ($gte) - Greater than or equal
- `LESS_THAN` ($lt) - Less than
- `LESS_THAN_OR_EQUAL` ($lte) - Less than or equal
- `IN` ($in) - Value in set
- `NOT_IN` ($nin) - Value not in set
- `CONTAINS` ($regex) - Substring search

### 3. **WhereClause**
Fluent builder for chaining WHERE conditions. Collects criteria and supports AND logic:
```java
WhereClause clause = new WhereClause("color")
    .is("blue")
    .and("size").greaterThan(10)
    .and("owner").in("Alice", "Bob");
```

### 4. **RichQuery Interface**
Defines the complete fluent API with two sub-interfaces:
- Main interface: `sortBy()`, `limit()`, `execute()`
- `WhereClauseProxy`: Extends with `where()`, `and()`, comparison operators

### 5. **QueryBuilder Implementation**
Concrete implementation that:
- Accepts entity class and Registry instance
- Builds query state through fluent calls
- Executes queries using Registry.readAll() with in-memory filtering
- Handles reflection-based field access for comparisons
- Supports result sorting and limiting

## Usage

### Basic Query

```java
// Query all assets where color is "blue"
List<Asset> blueAssets = registry.query(Asset.class)
    .where("color").is("blue")
    .execute();
```

### Multiple Conditions (AND)

```java
// Query assets: color=blue AND size>10 AND owner in [Alice, Bob]
List<Asset> results = registry.query(Asset.class)
    .where("color").is("blue")
    .and("size").greaterThan(10)
    .and("owner").in("Alice", "Bob")
    .execute();
```

### Sorting

```java
// Sort results by value descending
List<Asset> sorted = registry.query(Asset.class)
    .where("status").is("active")
    .sortBy("value", SortOrder.DESC)
    .execute();
```

### Limiting Results

```java
// Get top 5 most valuable active assets
List<Asset> topAssets = registry.query(Asset.class)
    .where("status").is("active")
    .sortBy("value", SortOrder.DESC)
    .limit(5)
    .execute();
```

### Complex Query

```java
// Comprehensive example
List<Asset> results = registry.query(Asset.class)
    .where("color").is("blue")
    .and("size").greaterThan(10)
    .and("owner").in("Alice", "Bob")
    .and("status").isNot("deleted")
    .sortBy("createdAt", SortOrder.DESC)
    .limit(50)
    .execute();
```

## Comparison Operators

All comparison methods available on WhereClause:

| Method | Meaning | Example |
|--------|---------|---------|
| `is(value)` | Equals | `.is("blue")` |
| `isNot(value)` | Not equals | `.isNot("deleted")` |
| `greaterThan(value)` | > | `.greaterThan(100)` |
| `greaterThanOrEqual(value)` | >= | `.greaterThanOrEqual(50)` |
| `lessThan(value)` | < | `.lessThan(100)` |
| `lessThanOrEqual(value)` | <= | `.lessThanOrEqual(100)` |
| `in(...values)` | Value in set | `.in("A", "B", "C")` |
| `notIn(...values)` | Value not in set | `.notIn("X", "Y")` |
| `contains(substring)` | Substring search | `.contains("blue")` |

## Implementation Details

### Fluent Chain Design

The API uses a clever proxy pattern to enable seamless method chaining:

```
query()                    → RichQuery (entry point)
  └─ where(field)          → WhereClauseProxy
      └─ is/greaterThan... → WhereClauseProxy (chainable)
          └─ and(field)    → WhereClauseProxy (continue chain)
              └─ sortBy()  → RichQuery (or limit/execute)
```

### Query Execution

The `execute()` method:
1. Fetches all entities of type T via `registry.readAll()`
2. Applies WHERE clause criteria via in-memory filtering
3. Sorts results using reflection-based field access
4. Applies limit to result count
5. Returns filtered, sorted, limited list

**Future Integration**: CouchDB query generation via `WhereClause.toCouchDBQuery()` will enable server-side execution for better performance.

### Type Safety

- Generic type parameter `<T>` ensures compile-time type checking
- Entity class passed to `query(Class<T>)` prevents type mismatches
- Reflection uses correct field names from entity class

## Testing

Comprehensive unit tests in `QueryBuilderTest` cover:
- WHERE clause building with `is()`, `isNot()`, comparison operators
- AND chaining with multiple conditions
- SortBy with ASC/DESC
- Limit functionality
- Fluent chain combinations
- Query execution with mocked Registry
- CouchDB query generation
- All QueryCriteria operators

```java
// Test example
List<Asset> results = registry.query(Asset.class)
    .where("color").is("blue")
    .and("size").greaterThan(10)
    .sortBy("value", SortOrder.DESC)
    .limit(50)
    .execute();
```

## Integration with Registry

The `Registry` class provides the entry point:

```java
// Add to Registry class
public <T> RichQuery.WhereClauseProxy query(final Class<T> clazz) {
  return new QueryBuilder<>(clazz, this);
}
```

QueryBuilder internally uses:
- `registry.readAll(entityType)` - Fetch all entities
- Reflection for field value extraction
- Comparable interface for sorting

## Future Enhancements

### CouchDB Integration
When targeting Fabric ledgers with CouchDB, the `WhereClause.toCouchDBQuery()` method generates proper selectors:
```json
{
  "color": "blue",
  "size": {"$gt": 10},
  "owner": {"$in": ["Alice", "Bob"]}
}
```

### Server-Side Filtering
Execute complex queries directly on the ledger instead of in-memory filtering for better performance with large datasets.

### Query Composition
Allow building query fragments for reuse:
```java
WhereClause inStock = new WhereClause("quantity").greaterThan(0);
// Reuse in multiple queries
registry.query(Asset.class).where(...).and(...).execute();
```

### Aggregation
Support count, sum, average operations:
```java
long count = registry.query(Asset.class)
    .where("status").is("active")
    .count();
```

## Code Organization

Query-related classes in `hu.bme.mit.ftsrg.hypernate.query` package:
- `SortOrder.java` - Ordering enum
- `QueryCriteria.java` - Query criterion representation
- `WhereClause.java` - WHERE clause builder
- `RichQuery.java` - Fluent API interface
- `QueryBuilder.java` - Implementation

## Example Contract Usage

```java
public class AssetContract extends HypernateContract {

  @Transaction(intent = Transaction.Type.EVALUATE)
  public String queryByColor(HypernateContext context, String color) {
    Registry registry = new Registry(context.getStub());
    
    List<Asset> assets = registry.query(Asset.class)
        .where("color").is(color)
        .sortBy("value", SortOrder.DESC)
        .execute();
    
    return context.success(assets);
  }

  @Transaction(intent = Transaction.Type.EVALUATE)
  public String queryExpensiveItems(HypernateContext context, int minValue) {
    Registry registry = new Registry(context.getStub());
    
    List<Asset> expensiveAssets = registry.query(Asset.class)
        .where("value").greaterThan(minValue)
        .and("status").is("available")
        .sortBy("value", SortOrder.DESC)
        .limit(100)
        .execute();
    
    return context.success(expensiveAssets);
  }
}
```

## Design Principles

The query builder follows Hypernate's architecture philosophy:

1. **Type Safety**: Compile-time type checking through generics
2. **Fluent API**: Natural, chainable method calls
3. **Abstraction**: Hides CouchDB complexity from developers
4. **Extensibility**: Easy to add new operators or features
5. **Testing**: Mockable Registry enables comprehensive unit tests
6. **Performance**: In-memory filtering for now, server-side later
