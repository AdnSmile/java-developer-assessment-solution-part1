package com.vvwxx.portfolio.problem1;

import java.util.*;

public class TreeStructure {

    public static void main(String[] args) {

        System.out.println("\nCASE 1: Normal Hierarchy");
        System.out.println("=====================================");
        List<Category> categories1 = new ArrayList<>();
        categories1.add(new Category(1, "Electronics", null));
        categories1.add(new Category(2, "Laptops", 1));
        categories1.add(new Category(3, "PC", 1));
        categories1.add(new Category(4, "MacBook", 2));
        categories1.add(new Category(5, "Fashion", null));
        printHierarchy(createHierarchy(categories1));

        System.out.println("\nCASE 2: Child Before Parent");
        System.out.println("=====================================");
        List<Category> categories2 = new ArrayList<>();
        categories2.add(new Category(4, "MacBook", 2));
        categories2.add(new Category(2, "Laptops", 1));
        categories2.add(new Category(5, "Fashion", null));
        categories2.add(new Category(1, "Electronics", null));
        categories2.add(new Category(3, "PC", 1));
        printHierarchy(createHierarchy(categories2));

        System.out.println("\nCASE 3: Circular Dependency");
        System.out.println("=====================================");
        List<Category> categories3 = new ArrayList<>();
        categories3.add(new Category(1, "A", 2)); // A parent B
        categories3.add(new Category(2, "B", 1)); // B parent A
        categories3.add(new Category(3, "C", null));
        printHierarchy(createHierarchy(categories3));

        System.out.println("\nCASE 4: Missing Parent");
        System.out.println("=====================================");
        List<Category> categories4 = new ArrayList<>();
        categories4.add(new Category(1, "Electronics", null));
        categories4.add(new Category(2, "Laptops", 999));
        printHierarchy(createHierarchy(categories4));
    }

    // convert flat list to hierarchy tree
    public static List<Category> createHierarchy(List<Category> categories) {

        Map<Integer, Category> categoryMap = new HashMap<>();

        for (Category category : categories) {
            category.setChildren(new ArrayList<>());
            categoryMap.put(category.getId(), category);
        }

        List<Category> rootCategories = new ArrayList<>();

        for (Category category : categories) {

            if (category.getParentId() == null) {
                rootCategories.add(category);
            } else {

                Category parent = categoryMap.get(category.getParentId());

                if (parent == null) {
                    rootCategories.add(category);
                } else {

                    // check Circular Dependency
                    if (isCircularDependency(category, parent, categoryMap)) {
                        continue;
                    }

                    parent.addChild(category);
                }
            }

        }

        return rootCategories;
    }

    // check Circular Dependency
    public static boolean isCircularDependency(Category currentCategory, Category parent, Map<Integer, Category> categoryMap) {

        Set<Integer> visited = new HashSet<>();
        Category temp = parent;

        while (temp != null) {

            if (temp.getId().equals(currentCategory.getId())) {
                return true;
            }

            if (visited.contains(temp.getId())) {
                return true;
            }

            visited.add(temp.getId());

            if (temp.getParentId() == null) {
                break;
            }
            temp = categoryMap.get(temp.getParentId());
        }

        return false;
    }

    public static void printHierarchy(List<Category> categories) {

        for (Category category : categories) {
            System.out.print(category.toTreeString(0));
        }
    }
}
