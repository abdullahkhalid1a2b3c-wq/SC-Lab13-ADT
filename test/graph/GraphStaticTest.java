package graph;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Testing Strategy for Graph.empty():
 *
 * Partition the input space:
 * - Graph.empty() with String labels -> should return empty Graph<String>
 * - Graph.empty() with Integer labels -> should return empty Graph<Integer>
 * - Multiple calls to empty() -> should return independent instances
 *
 * For each case, verify:
 * - vertices() returns empty set
 * - sources(any) returns empty map
 * - targets(any) returns empty map
 * - add() works on returned instance
 */
public class GraphStaticTest {

    @Test
    public void testEmptyStringGraph() {
        Graph<String> g = Graph.empty();
        assertNotNull(g);
        assertTrue(g.vertices().isEmpty());
        assertTrue(g.sources("any").isEmpty());
        assertTrue(g.targets("any").isEmpty());
    }

    @Test
    public void testEmptyGraphWithStringLabels() {
        Graph<String> g = Graph.empty();
        assertNotNull(g);
        assertTrue(g.vertices().isEmpty());
        assertTrue(g.sources("any").isEmpty());
        assertTrue(g.targets("any").isEmpty());
    }

    @Test
    public void testMultipleEmptyCallsIndependent() {
        Graph<String> g1 = Graph.empty();
        Graph<String> g2 = Graph.empty();

        g1.add("A");
        assertTrue(g1.vertices().contains("A"));
        assertFalse(g2.vertices().contains("A"));
    }

    @Test
    public void testEmptyGraphAddVertex() {
        Graph<String> g = Graph.empty();
        assertTrue(g.add("A"));
        assertEquals(1, g.vertices().size());
        assertTrue(g.vertices().contains("A"));
    }

    @Test
    public void testEmptyGraphAddEdge() {
        Graph<String> g = Graph.empty();
        int prev = g.set("A", "B", 5);
        assertEquals(0, prev);
        assertTrue(g.vertices().contains("A"));
        assertTrue(g.vertices().contains("B"));
        assertEquals(5, g.targets("A").get("B").intValue());
        assertEquals(5, g.sources("B").get("A").intValue());
    }
}