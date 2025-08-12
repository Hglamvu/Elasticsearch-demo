package com.example.elasticsearch;

import java.util.List;

public class Main {
    public static void main(String[] args) {
        ElasticsearchService service = new ElasticsearchService();
        
        try {
            System.out.println("=".repeat(50));
            System.out.println("DEMO ELASTICSEARCH FEATURES");
            System.out.println("=".repeat(50));
            
            // Test 1: Auto Complete
            System.out.println("\n 1. AUTO COMPLETE");
            System.out.println("-".repeat(30));
            
            testAutoComplete(service, "iP");
            testAutoComplete(service, "Sam");
            testAutoComplete(service, "Mac");
            
            // Test 2: Did You Mean (Fuzzy Search)
            System.out.println("\n 2. DID YOU MEAN (Fuzzy Search)");
            System.out.println("-".repeat(30));
            
            testFuzzySearch(service, "iPhon");    // iPhone
            testFuzzySearch(service, "Samsng");   // Samsung  
            testFuzzySearch(service, "Macbok");   // MacBook
            
            // Test 3: Term Suggester
            System.out.println("\n 3. TERM SUGGESTER");
            System.out.println("-".repeat(30));
            
            testTermSuggester(service, "iPhon");
            testTermSuggester(service, "Galxy");
            
            // Test 4: Search Products
            System.out.println("\n 4. SEARCH PRODUCTS");
            System.out.println("-".repeat(30));
            
            testSearch(service, "điện thoại");
            testSearch(service, "laptop");
            testSearch(service, "Apple");
            
        } catch (Exception e) {
            System.err.println(" Lỗi: " + e.getMessage());
            e.printStackTrace();
        } finally {
            try {
                service.close();
                System.out.println("\n Đã đóng kết nối Elasticsearch");
            } catch (Exception e) {
                System.err.println(" Lỗi khi đóng kết nối: " + e.getMessage());
            }
        }
    }
    
    private static void testAutoComplete(ElasticsearchService service, String prefix) {
        try {
            List<String> results = service.autoComplete(prefix);
            System.out.println("Kết quả: " + results);
        } catch (Exception e) {
            System.err.println("Lỗi: " + e.getMessage());
        }
    }
    
    private static void testFuzzySearch(ElasticsearchService service, String text) {
        try {
            List<String> results = service.fuzzySearch(text);
            System.out.println("Gợi ý: " + results);
        } catch (Exception e) {
            System.err.println("Lỗi: " + e.getMessage());
        }
    }
    
    private static void testTermSuggester(ElasticsearchService service, String text) {
        try {
            List<String> results = service.termSuggester(text);
            System.out.println("Gợi ý từ: " + results);
        } catch (Exception e) {
            System.err.println("Lỗi: " + e.getMessage());
        }
    }
    
    private static void testSearch(ElasticsearchService service, String query) {
        try {
            List<String> results = service.searchProducts(query);
            System.out.println("Tìm thấy:");
            results.forEach(result -> System.out.println("  • " + result));
        } catch (Exception e) {
            System.err.println("Lỗi: " + e.getMessage());
        }
    }
}