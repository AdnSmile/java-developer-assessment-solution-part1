# Java Developer Assessment - Solution

## Table of Contents
- [Problem 1: Tree Builder](#problem-1-tree-builder-flat-to-hierarchy-transformation)
- [Problem 2: Filter Engine](#problem-2-filter-engine-dynamic-filtering)
- [Problem 3: Data Reconciliation](#problem-3-data-reconciliation-merging-logic)
- [How to Run](#how-to-run)

---

## Problem 1: Tree Builder (Flat to Hierarchy Transformation)

### Objective
Transform a flat list of categories into a hierarchical tree structure.

### Thought Process

**Problem:**
- We have category data in flat list format
- Each category has `id`, `name`, `parentId`
- We need to create a tree structure where children are stored inside their parent

**Solution:**
1. **Use HashMap for fast access** (O(1))
    - Key: Category ID
    - Value: Category Object
    - This allows us to find parents quickly

2. **Two iterations:**
    - Iteration 1: Insert all categories into Map and reset children
    - Iteration 2: Build parent-child relationships

3. **Handle Edge Cases:**
    - Random order: No problem because we use Map
    - Circular dependency: Check by tracing parents upward
    - Missing parent: Treat as root category

### Code Explanation

**Step 1: Build HashMap and Reset Children**
```java
Map<Integer, Category> categoryMap = new HashMap<>();

for (Category category : categories) {
    category.setChildren(new ArrayList<>());
    categoryMap.put(category.getId(), category);
}
```
**Why HashMap?** Because we need fast access. If we use List, we have to loop every time to find parent (slow!).

**Step 2: Build Relationships**
```java
for (Category category : categories) {
    if (category.getParentId() == null) {
        rootCategories.add(category);  // This is a root category
    } else {
        Category parent = categoryMap.get(category.getParentId());
        
        if (parent == null) {
            rootCategories.add(category);  // Missing parent, treat as root
        } else {
            // Check circular dependency before adding
            if (isCircularDependency(category, parent, categoryMap)) {
                continue;  // Skip this category
            }
            parent.addChild(category);
        }
    }
}
```

**Circular Dependency Detection:**
```java
public static boolean isCircularDependency(Category currentCategory, Category parent, 
                                            Map<Integer, Category> categoryMap) {
    Set<Integer> visited = new HashSet<>();
    Category temp = parent;
    
    while (temp != null) {
        if (temp.getId().equals(currentCategory.getId())) {
            return true;  // Found a loop!
        }
        
        if (visited.contains(temp.getId())) {
            return true;  // Already visited = loop
        }
        
        visited.add(temp.getId());
        
        if (temp.getParentId() == null) {
            break;  // Reached root
        }
        temp = categoryMap.get(temp.getParentId());
    }
    
    return false;
}
```

### Complexity
- **Time Complexity:** O(n) where n = number of categories
- **Space Complexity:** O(n) for HashMap

### Test Cases
The implementation includes 4 test cases:
1. **Normal Hierarchy** - Standard tree structure
2. **Child Before Parent** - Random order handling
3. **Circular Dependency** - A→B→A detection
4. **Missing Parent** - Non-existent parent ID

---

## Problem 2: Filter Engine (Dynamic Filtering)

### Objective
Build a flexible and easily extensible filter system.

### Thought Process

**Problem:**
- Filter criteria can vary (sometimes only price, sometimes price + category, etc.)
- If we use many if-else statements, code becomes messy
- If new criteria are added (e.g., brand), we must edit a lot of code

**Solution: Use Predicate with Builder Pattern**

A Predicate is like a "rule" that returns true/false.

```java
// Simple Predicate example
Predicate<Product> expensive = product -> product.getPrice() > 10000;

// We can combine Predicates with AND
Predicate<Product> expensiveElectronics = 
    product -> product.getPrice() > 10000 && 
               product.getCategory().equals("Electronics");
```

### 📝 Code Explanation

**Main Filter Method:**
```java
public static List<Product> filterProducts(List<Product> products, Criteria criteria) {
    ProductFilterBuilder filterBuilder = new ProductFilterBuilder();
    
    // Add filters based on criteria
    if (criteria.getMinPrice() != null) {
        filterBuilder.withMinPrice(criteria.getMinPrice());
    }
    
    if (criteria.getMaxPrice() != null) {
        filterBuilder.withMaxPrice(criteria.getMaxPrice());
    }
    
    if (criteria.getCategory() != null && !criteria.getCategory().isEmpty()) {
        filterBuilder.withCategory(criteria.getCategory());
    }
    
    // Future filters can be added here easily
    // if (criteria.getBrand() != null) {
    //     filterBuilder.withBrand(criteria.getBrand());
    // }
    
    return filterBuilder.apply(products);
}
```

**Filter Builder Implementation:**
```java
static class ProductFilterBuilder {
    private List<Predicate<Product>> filters = new ArrayList<>();
    
    public void withMinPrice(Integer minPrice) {
        filters.add(product -> product.getPrice() >= minPrice);
    }
    
    public void withMaxPrice(Integer maxPrice) {
        filters.add(product -> product.getPrice() <= maxPrice);
    }
    
    public void withCategory(String category) {
        filters.add(product -> product.getCategory().equalsIgnoreCase(category));
    }
    
    // Future filter example
    public void withBrand(String brand) {
        // filters.add(product -> product.getBrand().equalsIgnoreCase(brand));
    }
    
    public List<Product> apply(List<Product> products) {
        // Combine all filters with AND logic
        Predicate<Product> allFilter = filters.stream()
                .reduce(Predicate::and)
                .orElse(product -> true);
        
        // Apply combined filter
        return products.stream()
                .filter(allFilter)
                .collect(Collectors.toList());
    }
}
```

### Advantages of This Approach

1. **No Hard-coding**
    - No nested if-else statements
    - Cleaner code

2. **Easy to Extend**
   ```java
   // To add brand filter, just add:
   if (criteria.getBrand() != null) {
       filterBuilder.withBrand(criteria.getBrand());
   }
   ```

3. **Reusable**
    - Predicates can be used elsewhere
    - Can be tested separately

4. **Builder Pattern Benefits**
    - Clear and readable
    - Easy to add new filters
    - Follows open-closed principle

### Test Cases
The implementation includes 6 test cases:
1. Filter by minPrice only
2. Filter by category only
3. Filter by minPrice and maxPrice
4. Filter by minPrice and category
5. Filter by maxPrice and category
6. Filter by all criteria (minPrice, maxPrice, category)

**Sample Products:**
- Electronics: iPhone 17, Samsung TV, Dyson products
- Fashion: Nike Shoes, Adidas T-Shirt, Adidas Jacket
- Food: McDonald McSpicy, KFC Chicken, Burger King

---

## Problem 3: Data Reconciliation (Merging Logic)

### Objective
Merge data from 2 sources with specific priority rules.

### Thought Process

**Merge Rules:**
1. Key only in A → take from A
2. Key only in B → take from B
3. Key in both A and B → take from B, EXCEPT if value in B is null/empty

**Example:**
```
Source A: { id: "1", name: "Apple", price: 100 }
Source B: { id: "1", name: "",      price: 150 }

Result:   { id: "1", name: "Apple", price: 150 }
          (name remains "Apple" because B is empty)
```

### Code Explanation

**Step 1: Convert Both Sources to Maps**
```java
// Create map from sourceA
Map<Object, Map<String, Object>> mapA = new HashMap<>();
for (Map<String, Object> record : sourceA) {
    Object keyValue = record.get(Key);
    if (keyValue != null) {
        mapA.put(keyValue, new HashMap<>(record));
    }
}

// Create map from sourceB
Map<Object, Map<String, Object>> mapB = new HashMap<>();
for (Map<String, Object> record : sourceB) {
    Object keyValue = record.get(Key);
    if (keyValue != null) {
        mapB.put(keyValue, new HashMap<>(record));
    }
}
```

**Why Map?** So we can quickly check if a key exists in the other source (O(1) lookup).

**Step 2: Process All Data from SourceA**
```java
Map<Object, Map<String, Object>> mergedMap = new HashMap<>();

for (Map.Entry<Object, Map<String, Object>> entry : mapA.entrySet()) {
    Object keyValue = entry.getKey();
    Map<String, Object> recordA = entry.getValue();
    
    if (mapB.containsKey(keyValue)) {
        // Key exists in both - merge them
        Map<String, Object> recordB = mapB.get(keyValue);
        Map<String, Object> mergedRecord = mergeRecords(recordA, recordB);
        mergedMap.put(keyValue, mergedRecord);
    } else {
        // Key only in A - use A
        mergedMap.put(keyValue, recordA);
    }
}
```

**Step 3: Add Data from SourceB Not in SourceA**
```java
for (Map.Entry<Object, Map<String, Object>> entry : mapB.entrySet()) {
    Object keyValue = entry.getKey();
    if (!mergedMap.containsKey(keyValue)) {
        // Key only in B - use B
        mergedMap.put(keyValue, entry.getValue());
    }
}
```

**Step 4: Merge Individual Records**
```java
private static Map<String, Object> mergeRecords(
        Map<String, Object> recordA,
        Map<String, Object> recordB) {
    
    Map<String, Object> merged = new HashMap<>();
    
    // Take all from A first
    merged.putAll(recordA);
    
    // Override with B, EXCEPT null/empty
    for (Map.Entry<String, Object> entry : recordB.entrySet()) {
        String fieldName = entry.getKey();
        Object valueB = entry.getValue();
        
        // Only override if B is not null and not empty string
        if (valueB != null && !isEmptyString(valueB)) {
            merged.put(fieldName, valueB);
        }
    }
    
    return merged;
}

private static boolean isEmptyString(Object value) {
    if (value instanceof String) {
        return ((String) value).isEmpty();
    }
    return false;
}
```

**Key Logic:**
1. Take all fields from A
2. Loop through each field in B
3. If value in B has content (not null/empty), replace value from A
4. If value in B is null/empty, keep value from A

### 🔍 Visual Illustration

```
Source A:
┌────────────────────────────┐
│ id: "1"                    │
│ name: "Apple"              │
│ price: 100                 │
└────────────────────────────┘

Source B:
┌────────────────────────────┐
│ id: "1"                    │
│ name: "" (EMPTY!)          │
│ price: 150                 │
└────────────────────────────┘

Merge Process:
1. Take all from A: {id:"1", name:"Apple", price:100}
2. Override price from B: price = 150
3. Skip name from B (empty): name stays "Apple"

Result:
┌────────────────────────────┐
│ id: "1"                    │
│ name: "Apple" (from A)     │
│ price: 150 (from B)        │
└────────────────────────────┘
```

### Test Cases
The implementation includes 3 test cases:
1. **Empty in Source B** - Name field empty, price updated
2. **Key Only in Source A** - Complete record from A
3. **Key Only in Source B** - Complete record from B

---

## How to Run

### Project Structure
```
src/
├── com/vvwxx/portfolio/problem1/
│   ├── Category.java
│   └── TreeStructure.java
├── com/vvwxx/portfolio/problem2/
│   ├── Criteria.java
│   ├── FilterEngine.java
│   └── Product.java
└── com/vvwxx/portfolio/problem3/
    └── DataReconciliation.java
```

### Compile All Files

```bash
# Navigate to project root
cd path/to/project

# Compile all files
javac -d bin src/com/vvwxx/portfolio/problem1/*.java
javac -d bin src/com/vvwxx/portfolio/problem2/*.java
javac -d bin src/com/vvwxx/portfolio/problem3/*.java
```

### Run Each Problem

**Problem 1:**
```bash
java -cp bin com.vvwxx.portfolio.problem1.TreeStructure
```

**Expected Output:**
```
CASE 1: Normal Hierarchy
=====================================
- Electronics (ID: 1)
  - Laptops (ID: 2)
    - MacBook (ID: 4)
  - PC (ID: 3)
- Fashion (ID: 5)

CASE 2: Child Before Parent
=====================================
(Same hierarchy structure)

CASE 3: Circular Dependency
=====================================
- C (ID: 3)
(A and B skipped due to circular dependency)

CASE 4: Missing Parent
=====================================
- Electronics (ID: 1)
- Laptops (ID: 2)
(Laptops treated as root due to missing parent 999)
```

**Problem 2:**
```bash
java -cp bin com.vvwxx.portfolio.problem2.FilterEngine
```

**Expected Output:**
```
All products
======================
Product{id=1, name='iPhone 17', price=15000, category='Electronics'}
Product{id=2, name='Samsung TV', price=10000, category='Electronics'}
...

CASE 1: filter by minPrice: 5000
====================================
Product{id=1, name='iPhone 17', price=15000, category='Electronics'}
Product{id=2, name='Samsung TV', price=10000, category='Electronics'}
...
```

**Problem 3:**
```bash
java -cp bin com.vvwxx.portfolio.problem3.DataReconciliation
```

**Expected Output:**
```
CASE 1: Empty in source B
===================================

Source A:
=========
{price=100, name=Apple, id=1}

Source B:
=========
{price=150, name=, id=1}

Merge Result:
=============
{price=150, name=Apple, id=1}

Explanation: The name remains 'Apple' because B is an empty string.
```

---

## Key Design Decisions

### Problem 1: Why Reset Children?
```java
category.setChildren(new ArrayList<>());
```
This prevents duplicate children if the method is called multiple times on the same categories.

### Problem 2: Why Builder Pattern?
- Makes it easy to add new filters without modifying core logic
- Clear separation of concerns
- Follows SOLID principles (Open-Closed Principle)

### Problem 3: Why Create New HashMap?
```java
mapA.put(keyValue, new HashMap<>(record));
```
This prevents modifying the original data sources - we work with copies.

---

Nessafitri