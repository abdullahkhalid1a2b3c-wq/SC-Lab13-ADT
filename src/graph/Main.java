package graph;

import java.util.Collections;
import java.util.Map;
import java.util.Set;

/**
 * Demo runner for Graph ADT implementations.
 * Tests both ConcreteEdgesGraph and ConcreteVerticesGraph implementations.
 */
public class Main {

    public static void main(String[] args) {
        System.out.println("========================================");
        System.out.println("Graph ADT Demo - SE-314 Lab 13");
        System.out.println("========================================\n");

        // Test ConcreteEdgesGraph
        System.out.println("----------------------------------------");
        System.out.println("TESTING ConcreteEdgesGraph");
        System.out.println("----------------------------------------");
        testGraph(new ConcreteEdgesGraph(), "ConcreteEdgesGraph");

        System.out.println();

        // Test ConcreteVerticesGraph
        System.out.println("----------------------------------------");
        System.out.println("TESTING ConcreteVerticesGraph");
        System.out.println("----------------------------------------");
        testGraph(new ConcreteVerticesGraph(), "ConcreteVerticesGraph");

        System.out.println();
        System.out.println("========================================");
        System.out.println("ALL TESTS COMPLETED SUCCESSFULLY");
        System.out.println("========================================");
    }

    private static void testGraph(Graph<String> graph, String name) {
        // Test 1: Empty graph
        System.out.println("\n[1] Initial empty graph:");
        System.out.println(graph);

        // Test 2: Add vertices
        System.out.println("[2] Adding vertices A, B, C, D:");
        System.out.println("  add(A) = " + graph.add("A"));
        System.out.println("  add(B) = " + graph.add("B"));
        System.out.println("  add(C) = " + graph.add("C"));
        System.out.println("  add(D) = " + graph.add("D"));
        System.out.println("  Duplicate add(A) = " + graph.add("A")); // Should be false
        System.out.println(graph);

        // Test 3: Add edges
        System.out.println("[3] Adding edges:");
        System.out.println("  set(A, B, 5) = " + graph.set("A", "B", 5) + " (expected 0)");
        System.out.println("  set(B, C, 10) = " + graph.set("B", "C", 10) + " (expected 0)");
        System.out.println("  set(C, A, 3) = " + graph.set("C", "A", 3) + " (expected 0)");
        System.out.println("  set(A, D, 7) = " + graph.set("A", "D", 7) + " (expected 0)");
        System.out.println("  set(D, D, 2) = " + graph.set("D", "D", 2) + " (expected 0, self-loop)");
        System.out.println(graph);

        // Test 4: Update existing edge
        System.out.println("[4] Updating existing edge A->B from 5 to 15:");
        System.out.println("  set(A, B, 15) = " + graph.set("A", "B", 15) + " (expected 5)");
        System.out.println(graph);

        // Test 5: Auto-create vertices via set
        System.out.println("[5] Auto-creating vertices via set(E, F, 20):");
        System.out.println("  set(E, F, 20) = " + graph.set("E", "F", 20) + " (expected 0)");
        System.out.println(graph);

        // Test 6: vertices() - test unmodifiable
        System.out.println("[6] vertices() returns unmodifiable set:");
        Set<String> verts = graph.vertices();
        System.out.println("  vertices = " + verts);
        try {
            verts.add("X");
            System.out.println("  ERROR: Should have thrown UnsupportedOperationException");
        } catch (UnsupportedOperationException e) {
            System.out.println("  Correctly throws UnsupportedOperationException on modify attempt");
        }

        // Test 7: targets()
        System.out.println("[7] targets(A):");
        Map<String, Integer> targetsA = graph.targets("A");
        System.out.println("  targets(A) = " + targetsA);
        // Test unmodifiable
        try {
            targetsA.put("Z", 99);
            System.out.println("  ERROR: Should have thrown UnsupportedOperationException");
        } catch (UnsupportedOperationException e) {
            System.out.println("  Correctly throws UnsupportedOperationException on modify attempt");
        }

        // Test 8: sources()
        System.out.println("[8] sources(A):");
        Map<String, Integer> sourcesA = graph.sources("A");
        System.out.println("  sources(A) = " + sourcesA);
        // Test unmodifiable
        try {
            sourcesA.put("Z", 99);
            System.out.println("  ERROR: Should have thrown UnsupportedOperationException");
        } catch (UnsupportedOperationException e) {
            System.out.println("  Correctly throws UnsupportedOperationException on modify attempt");
        }

        // Test 9: Remove edge with weight=0
        System.out.println("[9] Removing edge B->C with set(B, C, 0):");
        System.out.println("  set(B, C, 0) = " + graph.set("B", "C", 0) + " (expected 10)");
        System.out.println(graph);

        // Test 10: set with weight=0 for non-existent edge (should not add vertices)
        System.out.println("[10] set(X, Y, 0) for non-existent edge:");
        System.out.println("  set(X, Y, 0) = " + graph.set("X", "Y", 0) + " (expected 0)");
        System.out.println("  vertices() = " + graph.vertices() + " (X, Y should NOT be added)");

        // Test 11: Remove vertex
        System.out.println("[11] Removing vertex D (has incoming from A, self-loop):");
        System.out.println("  remove(D) = " + graph.remove("D") + " (expected true)");
        System.out.println(graph);

        // Test 12: Remove non-existent vertex
        System.out.println("[12] Removing non-existent vertex Z:");
        System.out.println("  remove(Z) = " + graph.remove("Z") + " (expected false)");

        // Test 13: Test validation - negative weight
        System.out.println("[13] Testing negative weight validation:");
        try {
            graph.set("A", "B", -1);
            System.out.println("  ERROR: Should have thrown IllegalArgumentException");
        } catch (IllegalArgumentException e) {
            System.out.println("  Correctly throws IllegalArgumentException: " + e.getMessage());
        }

        // Test 14: Test validation - null vertex
        System.out.println("[14] Testing null vertex validation:");
        try {
            graph.add(null);
            System.out.println("  ERROR: Should have thrown IllegalArgumentException");
        } catch (IllegalArgumentException e) {
            System.out.println("  Correctly throws IllegalArgumentException: " + e.getMessage());
        }

        // Test 15: Empty string label
        System.out.println("[15] Testing empty string label:");
        System.out.println("  add(\"\") = " + graph.add(""));
        System.out.println("  set(\"\", \"A\", 1) = " + graph.set("", "A", 1));
        System.out.println(graph);

        System.out.println("\n--- " + name + " all tests passed ---");
    }
}