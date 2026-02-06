package com.vvwxx.portfolio.problem3;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class DataReconciliation {

    public static void main(String[] args) {

        System.out.println("CASE 1: Empty in source B");
        System.out.println("===================================");

        List<Map<String, Object>> sourceA1 = new ArrayList<>();
        Map<String, Object> a1 = new HashMap<>();
        a1.put("id", "1");
        a1.put("name", "Apple");
        a1.put("price", 100);
        sourceA1.add(a1);

        List<Map<String, Object>> sourceB1 = new ArrayList<>();
        Map<String, Object> b1 = new HashMap<>();
        b1.put("id", "1");
        b1.put("name", "");
        b1.put("price", 150);
        sourceB1.add(b1);

        printResults("Source A:", sourceA1);
        printResults("Source B:", sourceB1);

        List<Map<String, Object>> result1 = mergeData(sourceA1, sourceB1, "id");
        printResults("Merge Result:", result1);
        System.out.println("\nExplanation: The name remains 'Apple' because B is an empty string.");

        System.out.println("\n\nCASE 2: Key only in source A");
        System.out.println("===================================");

        List<Map<String, Object>> sourceA2 = new ArrayList<>();
        Map<String, Object> a2 = new HashMap<>();
        a2.put("id", "2");
        a2.put("name", "Banana");
        a2.put("price", 50);
        sourceA2.add(a2);

        List<Map<String, Object>> sourceB2 = new ArrayList<>();

        printResults("Source A:", sourceA2);
        printResults("Source B:", sourceB2);

        List<Map<String, Object>> result2 = mergeData(sourceA2, sourceB2, "id");
        printResults("Merge Result:", result2);
        System.out.println("\nExplanation: Since it is only in Source A, take all the data from Source A.");

        System.out.println("\n\nCASE 3: Key only in Source B");
        System.out.println("===================================");

        List<Map<String, Object>> sourceA3 = new ArrayList<>();

        List<Map<String, Object>> sourceB3 = new ArrayList<>();
        Map<String, Object> b3 = new HashMap<>();
        b3.put("id", "3");
        b3.put("name", "Orange");
        b3.put("price", 75);
        sourceB3.add(b3);

        printResults("Source A:", sourceA3);
        printResults("Source B:", sourceB3);

        List<Map<String, Object>> result3 = mergeData(sourceA3, sourceB3, "id");
        printResults("Merge Result:", result3);
        System.out.println("\nExplanation: Since it is only in Source B, take all the data from Source B.");

    }

    // merge data source
    public static List<Map<String, Object>> mergeData(
            List<Map<String, Object>> sourceA,
            List<Map<String, Object>> sourceB,
            String Key
    ) {

        // create map from sourceA
        Map<Object, Map<String, Object>> mapA = new HashMap<>();
        for (Map<String, Object> record : sourceA) {

            Object keyValue = record.get(Key);
            if (keyValue != null) {
                mapA.put(keyValue, new HashMap<>(record));
            }
        }

        // create map from sourceB
        Map<Object, Map<String, Object>> mapB = new HashMap<>();
        for (Map<String, Object> record : sourceB) {

            Object keyValue = record.get(Key);
            if (keyValue != null) {
                mapB.put(keyValue, new HashMap<>(record));
            }
        }

        Map<Object, Map<String, Object>> mergedMap = new HashMap<>();

        // process all data from sourceA
        for (Map.Entry<Object, Map<String, Object>> entry : mapA.entrySet()) {

            Object keyValue = entry.getKey();
            Map<String, Object> recordA = entry.getValue();

            // merge if key in sourceB
            if (mapB.containsKey(keyValue)) {
                Map<String, Object> recordB = mapB.get(keyValue);
                Map<String, Object> mergedRecord = mergeRecords(recordA, recordB);
                mergedMap.put(keyValue, mergedRecord);
            } else {
                mergedMap.put(keyValue, recordA);
            }
        }

        // add data from sourceB that is not in sourceA
        for (Map.Entry<Object, Map<String, Object>> entry : mapB.entrySet()) {

            Object keyValue = entry.getKey();
            if (!mergedMap.containsKey(keyValue)) {
                mergedMap.put(keyValue, entry.getValue());
            }
        }

        return new ArrayList<>(mergedMap.values());
    }

    // merge record
    private static Map<String, Object> mergeRecords(
            Map<String, Object> recordA,
            Map<String, Object> recordB
    ) {

        Map<String, Object> merged = new HashMap<>();

        merged.putAll(recordA);

        for (Map.Entry<String, Object> entry : recordB.entrySet()) {

            String fieldName = entry.getKey();
            Object valueB = entry.getValue();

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

    private static void printResults(String title, List<Map<String, Object>> data) {
        System.out.println("\n" + title);
        System.out.println("=".repeat(title.length()));

        if (data.isEmpty()) {
            System.out.println("(empty)");
            return;
        }

        for (Map<String, Object> record : data) {
            System.out.println(record);
        }
    }

}

