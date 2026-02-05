package com.vvwxx.portfolio.problem2;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;
import java.util.stream.Collectors;

public class FilterEngine {

    public static void main(String[] args) {

        List<Product> products = new ArrayList<>();
        products.add(new Product(1, "iPhone 17", 15000, "Electronics"));
        products.add(new Product(2, "Samsung TV", 10000, "Electronics"));
        products.add(new Product(3, "Dyson Vacuum", 9000, "Electronics"));
        products.add(new Product(4, "Dyson Hairdryer", 12000, "Electronics"));
        products.add(new Product(5, "Nike Shoes", 3000, "Fashion"));
        products.add(new Product(6, "Adidas T-Shirt", 5000, "Fashion"));
        products.add(new Product(7, "Adidas Jacket", 7000, "Fashion"));
        products.add(new Product(8, "McDonald McSpicy", 40, "Food"));
        products.add(new Product(9, "KFC Chicken", 50, "Food"));
        products.add(new Product(10, "Burger King", 30, "Food"));

        System.out.println("All products");
        System.out.println("======================");
        products.forEach(System.out::println);

        // Filter by minPrice
        Criteria criteria1 = new Criteria(5000, null, null);
        System.out.println("\nCASE 1: filter by minPrice: " + criteria1.getMinPrice());
        System.out.println("====================================");
        List<Product> filter1 = filterProducts(products, criteria1);
        filter1.forEach(System.out::println);

        // Filter by category
        Criteria criteria2 = new Criteria(null, null, "Food");
        System.out.println("\nCASE 2: filter by category: " + criteria2.getCategory());
        System.out.println("====================================");
        List<Product> filter2 = filterProducts(products, criteria2);
        filter2.forEach(System.out::println);

        // Filter by minPrice and maxPrice
        Criteria criteria3 = new Criteria(5000, 10000, null);
        System.out.println("\nCASE 3: filter by minPrice: " + criteria3.getMinPrice() + " and maxPrice: " + criteria3.getMaxPrice());
        System.out.println("====================================");
        List<Product> filter3 = filterProducts(products, criteria3);
        filter3.forEach(System.out::println);

        // Filter by minPrice and category
        Criteria criteria4 = new Criteria(10000, null, "Electronics");
        System.out.println("\nCASE 4: filter by minPrice: " + criteria4.getMinPrice() + " and category: " + criteria4.getCategory());
        System.out.println("====================================");
        List<Product> filter4 = filterProducts(products, criteria4);
        filter4.forEach(System.out::println);

        // Filter by maxPrice and category
        Criteria criteria6 = new Criteria(null, 40, "Food");
        System.out.println("\nCASE 5: filter by maxPrice: " + criteria6.getMaxPrice() + " and category: " + criteria6.getCategory());
        System.out.println("====================================");
        List<Product> filter6 = filterProducts(products, criteria6);
        filter6.forEach(System.out::println);

        // filter by maxPrice, minPrice and category
        Criteria criteria5 = new Criteria(5000, 10000, "Fashion");
        System.out.println("\nCASE 6: filter by minPrice: " + criteria5.getMinPrice() + ", maxPrice: "+ criteria5.getMaxPrice() + " and category: " + criteria5.getCategory());
        System.out.println("====================================");
        List<Product> filter5 = filterProducts(products, criteria5);
        filter5.forEach(System.out::println);
    }

    public static List<Product> filterProducts(List<Product> products, Criteria criteria) {

        ProductFilterBuilder filterBuilder = new ProductFilterBuilder();

        if (criteria.getMinPrice() != null) {
            filterBuilder.withMinPrice(criteria.getMinPrice());
        }

        if (criteria.getMaxPrice() != null) {
            filterBuilder.withMaxPrice(criteria.getMaxPrice());
        }

        if (criteria.getCategory() != null && !criteria.getCategory().isEmpty()) {
            filterBuilder.withCategory(criteria.getCategory());
        }

        // add brand filter in the future here

        return filterBuilder.apply(products);
    }

    // Extensible Product filter with filter builder pattern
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

        // if brand criteria added in the future
        public void withbrand(String brand) {

            // if product have new brand field
            // filters.add(product -> product.getBrand().equalsIgnoreCase(brand));
        }

        public List<Product> apply(List<Product> products) {

            Predicate<Product> allFilter = filters.stream()
                    .reduce(Predicate::and)
                    .orElse(product -> true);

            return products.stream()
                    .filter(allFilter)
                    .collect(Collectors.toList());
        }
    }
}
