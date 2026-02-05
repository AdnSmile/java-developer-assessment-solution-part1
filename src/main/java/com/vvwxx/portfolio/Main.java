package com.vvwxx.portfolio;

import com.vvwxx.portfolio.problem1.Category;

import java.util.ArrayList;
import java.util.List;

import static com.vvwxx.portfolio.problem1.TreeStructure.createHierarchy;
import static com.vvwxx.portfolio.problem1.TreeStructure.printHierarchy;

//TIP To <b>Run</b> code, press <shortcut actionId="Run"/> or
// click the <icon src="AllIcons.Actions.Execute"/> icon in the gutter.
public class Main {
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
}