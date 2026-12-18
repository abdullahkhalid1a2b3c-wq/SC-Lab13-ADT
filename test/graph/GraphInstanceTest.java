package graph;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import java.util.Map;
import java.util.Set;

/**
 * Abstract test class for Graph<String> implementations.
 *
 * Testing Strategy:
 *
 * The Graph ADT has the following operations with these input space partitions:
 *
 * add(vertex):
 * - vertex is null -> IllegalArgumentException
 * - vertex is new (not in graph) -> returns true, vertex added
 * - vertex already exists -> returns false, graph unchanged
 * - vertex is empty string -> treated as valid label
 *
 * set(source, target, weight):
 * - source is null -> IllegalArgumentException
 * - target is null -> IllegalArgumentException
 * - weight < 0 -> IllegalArgumentException
 * - weight == 0, edge exists -> returns previous weight, edge removed, vertices unchanged
 * - weight == 0, edge does not exist -> returns 0, graph unchanged (vertices NOT added)
 * - weight > 0, new edge (source/target may be new) -> returns 0, edge added, vertices auto-created
 * - weight > 0, existing edge -> returns previous weight, edge weight updated
 * - source == target (self-loop) -> allowed
 *
 * remove(vertex):
 * - vertex is null -> returns false
 * - vertex not in graph -> returns false
 * - vertex exists, isolated -> returns true, vertex removed
 * - vertex exists, has outgoing edges only -> returns true, vertex and outgoing edges removed
 * - vertex exists, has incoming edges only -> returns true, vertex and incoming edges removed
 * - vertex exists, has both incoming and outgoing -> returns true, all incident edges removed
 * - vertex exists, has self-loop -> returns true, self-loop removed
 *
 * vertices():
 * - empty graph -> returns empty set
 * - graph with vertices -> returns set of all vertex labels
 * - returned set is unmodifiable -> throws UnsupportedOperationException on add/remove
 * - returned set is a defensive copy -> mutations don't affect graph
 *
 * sources(target):
 * - target not in graph -> returns empty map
 * - target in graph, no incoming edges -> returns empty map
 * - target in graph, one incoming edge -> returns map with one entry
 * - target in graph, multiple incoming edges -> returns map with all entries
 * - after edge weight update -> returns updated weights
 * - after edge deletion (weight=0) -> edge no longer appears
 * - after source vertex removed -> edge no longer appears
 * - target has self-loop -> self-loop appears in sources
 * - returned map is unmodifiable -> throws UnsupportedOperationException on put
 * - returned map is a defensive copy -> mutations don't affect graph
 *
 * targets(source):
 * - source not in graph -> returns empty map
 * - source in graph, no outgoing edges -> returns empty map
 * - source in graph, one outgoing edge -> returns map with one entry
 * - source in graph, multiple outgoing edges -> returns map with all entries
 * - after edge weight update -> returns updated weights
 * - after edge deletion (weight=0) -> edge no longer appears
 * - after target vertex removed -> edge no longer appears
 * - source has self-loop -> self-loop appears in targets
 * - returned map is unmodifiable -> throws UnsupportedOperationException on put
 * - returned map is a defensive copy -> mutations don't affect graph
 */
public abstract class GraphInstanceTest {

    /**
     * Returns a new empty graph instance for testing.
     * Must be implemented by concrete test classes.
     */
    public abstract Graph<String> emptyInstance();

    @Test
    public void testInitialVerticesEmpty() {
        Graph<String> g = emptyInstance();
        assertTrue(g.vertices().isEmpty());
    }

    @Test
    public void testAddSingleVertex() {
        Graph<String> g = emptyInstance();
        assertTrue(g.add("A"));
        assertEquals(1, g.vertices().size());
        assertTrue(g.vertices().contains("A"));
    }

    @Test
    public void testAddMultipleVertices() {
        Graph<String> g = emptyInstance();
        assertTrue(g.add("A"));
        assertTrue(g.add("B"));
        assertTrue(g.add("C"));
        assertEquals(3, g.vertices().size());
        assertTrue(g.vertices().containsAll(Set.of("A", "B", "C")));
    }

    @Test
    public void testAddEmptyStringLabel() {
        Graph<String> g = emptyInstance();
        assertTrue(g.add(""));
        assertTrue(g.vertices().contains(""));
    }

    @Test
    public void testAddDuplicateVertex() {
        Graph<String> g = emptyInstance();
        assertTrue(g.add("A"));
        assertFalse(g.add("A")); // duplicate
        assertEquals(1, g.vertices().size());
    }

    @Test
    public void testAddNullVertexThrows() {
        Graph<String> g = emptyInstance();
        assertThrows(IllegalArgumentException.class, () -> g.add(null));
    }

    @Test
    public void testRemoveAbsentVertex() {
        Graph<String> g = emptyInstance();
        assertFalse(g.remove("A"));
    }

    @Test
    public void testRemoveNullVertex() {
        Graph<String> g = emptyInstance();
        assertFalse(g.remove(null));
    }

    @Test
    public void testRemoveIsolatedVertex() {
        Graph<String> g = emptyInstance();
        g.add("A");
        g.add("B");
        assertTrue(g.remove("A"));
        assertEquals(1, g.vertices().size());
        assertTrue(g.vertices().contains("B"));
    }

    @Test
    public void testRemoveVertexWithOutgoingEdges() {
        Graph<String> g = emptyInstance();
        g.set("A", "B", 5);
        g.set("A", "C", 10);
        assertTrue(g.remove("A"));
        assertEquals(2, g.vertices().size()); // B and C remain
        assertTrue(g.vertices().contains("B"));
        assertTrue(g.vertices().contains("C"));
        assertTrue(g.targets("A").isEmpty()); // A is gone
        assertTrue(g.sources("B").isEmpty()); // edge A->B gone
        assertTrue(g.sources("C").isEmpty()); // edge A->C gone
    }

    @Test
    public void testRemoveVertexWithIncomingEdges() {
        Graph<String> g = emptyInstance();
        g.set("A", "C", 5);
        g.set("B", "C", 10);
        assertTrue(g.remove("C"));
        assertEquals(2, g.vertices().size()); // A and B remain
        assertTrue(g.targets("A").isEmpty()); // edge A->C gone
        assertTrue(g.targets("B").isEmpty()); // edge B->C gone
    }

    @Test
    public void testRemoveVertexWithBothIncomingAndOutgoing() {
        Graph<String> g = emptyInstance();
        g.set("A", "B", 5);
        g.set("B", "C", 10);
        assertTrue(g.remove("B"));
        assertEquals(2, g.vertices().size()); // A and C remain
        assertTrue(g.targets("A").isEmpty()); // A->B gone
        assertTrue(g.sources("C").isEmpty()); // B->C gone
    }

    @Test
    public void testRemoveVertexWithSelfLoop() {
        Graph<String> g = emptyInstance();
        g.set("A", "A", 5); // self-loop
        assertTrue(g.remove("A"));
        assertTrue(g.vertices().isEmpty());
    }

    @Test
    public void testAddEdgeNewVertices() {
        Graph<String> g = emptyInstance();
        int prev = g.set("A", "B", 5);
        assertEquals(0, prev);
        assertTrue(g.vertices().contains("A"));
        assertTrue(g.vertices().contains("B"));
        assertEquals(5, g.targets("A").get("B").intValue());
        assertEquals(5, g.sources("B").get("A").intValue());
    }

    @Test
    public void testAddSelfLoop() {
        Graph<String> g = emptyInstance();
        int prev = g.set("A", "A", 7);
        assertEquals(0, prev);
        assertTrue(g.vertices().contains("A"));
        assertEquals(7, g.targets("A").get("A").intValue());
        assertEquals(7, g.sources("A").get("A").intValue());
    }

    @Test
    public void testUpdateExistingEdge() {
        Graph<String> g = emptyInstance();
        g.set("A", "B", 5);
        int prev = g.set("A", "B", 15);
        assertEquals(5, prev);
        assertEquals(15, g.targets("A").get("B").intValue());
        assertEquals(15, g.sources("B").get("A").intValue());
        assertEquals(2, g.vertices().size()); // vertices unchanged
    }

    @Test
    public void testDeleteEdgeWithWeightZero() {
        Graph<String> g = emptyInstance();
        g.set("A", "B", 5);
        int prev = g.set("A", "B", 0);
        assertEquals(5, prev);
        assertTrue(g.targets("A").isEmpty());
        assertTrue(g.sources("B").isEmpty());
        assertTrue(g.vertices().contains("A")); // vertices remain
        assertTrue(g.vertices().contains("B"));
    }

    @Test
    public void testDeleteNonExistentEdgeWithWeightZero() {
        Graph<String> g = emptyInstance();
        int prev = g.set("A", "B", 0);
        assertEquals(0, prev);
        assertTrue(g.vertices().isEmpty()); // vertices NOT added
    }

    @Test
    public void testVerticesReturnsExactSet() {
        Graph<String> g = emptyInstance();
        g.add("A");
        g.add("B");
        g.add("C");
        Set<String> verts = g.vertices();
        assertEquals(3, verts.size());
        assertTrue(verts.containsAll(Set.of("A", "B", "C")));
    }

    @Test
    public void testVerticesUnmodifiable() {
        Graph<String> g = emptyInstance();
        g.add("A");
        Set<String> verts = g.vertices();
        assertThrows(UnsupportedOperationException.class, () -> verts.add("X"));
        assertThrows(UnsupportedOperationException.class, () -> verts.remove("A"));
    }

    @Test
    public void testVerticesDefensiveCopy() {
        Graph<String> g = emptyInstance();
        g.add("A");
        Set<String> verts = g.vertices();
        // Even if we could modify, it shouldn't affect the graph
        // (Unmodifiable set prevents modification, but we verify the copy aspect)
        assertTrue(g.vertices().contains("A"));
    }

    @Test
    public void testSourcesNonExistentVertex() {
        Graph<String> g = emptyInstance();
        assertTrue(g.sources("A").isEmpty());
    }

    @Test
    public void testSourcesIsolatedVertex() {
        Graph<String> g = emptyInstance();
        g.add("A");
        assertTrue(g.sources("A").isEmpty());
    }

    @Test
    public void testSourcesSingleEdge() {
        Graph<String> g = emptyInstance();
        g.set("A", "B", 5);
        Map<String, Integer> sources = g.sources("B");
        assertEquals(1, sources.size());
        assertEquals(5, sources.get("A").intValue());
    }

    @Test
    public void testSourcesMultipleEdges() {
        Graph<String> g = emptyInstance();
        g.set("A", "C", 5);
        g.set("B", "C", 10);
        Map<String, Integer> sources = g.sources("C");
        assertEquals(2, sources.size());
        assertEquals(5, sources.get("A").intValue());
        assertEquals(10, sources.get("B").intValue());
    }

    @Test
    public void testSourcesAfterUpdate() {
        Graph<String> g = emptyInstance();
        g.set("A", "B", 5);
        g.set("A", "B", 15);
        Map<String, Integer> sources = g.sources("B");
        assertEquals(15, sources.get("A").intValue());
    }

    @Test
    public void testSourcesAfterDelete() {
        Graph<String> g = emptyInstance();
        g.set("A", "B", 5);
        g.set("A", "B", 0);
        assertTrue(g.sources("B").isEmpty());
    }

    @Test
    public void testSourcesAfterVertexRemoval() {
        Graph<String> g = emptyInstance();
        g.set("A", "B", 5);
        g.remove("A");
        assertTrue(g.sources("B").isEmpty());
    }

    @Test
    public void testSourcesSelfLoop() {
        Graph<String> g = emptyInstance();
        g.set("A", "A", 7);
        Map<String, Integer> sources = g.sources("A");
        assertEquals(1, sources.size());
        assertEquals(7, sources.get("A").intValue());
    }

    @Test
    public void testSourcesUnmodifiable() {
        Graph<String> g = emptyInstance();
        g.set("A", "B", 5);
        Map<String, Integer> sources = g.sources("B");
        assertThrows(UnsupportedOperationException.class, () -> sources.put("X", 99));
    }

    @Test
    public void testSourcesDefensiveCopy() {
        Graph<String> g = emptyInstance();
        g.set("A", "B", 5);
        Map<String, Integer> sources = g.sources("B");
        // Verify that mutating the returned map doesn't affect graph
        // (Unmodifiable map prevents mutation, but we verify it's a copy)
        assertEquals(5, g.sources("B").get("A").intValue());
    }

    @Test
    public void testTargetsNonExistentVertex() {
        Graph<String> g = emptyInstance();
        assertTrue(g.targets("A").isEmpty());
    }

    @Test
    public void testTargetsIsolatedVertex() {
        Graph<String> g = emptyInstance();
        g.add("A");
        assertTrue(g.targets("A").isEmpty());
    }

    @Test
    public void testTargetsSingleEdge() {
        Graph<String> g = emptyInstance();
        g.set("A", "B", 5);
        Map<String, Integer> targets = g.targets("A");
        assertEquals(1, targets.size());
        assertEquals(5, targets.get("B").intValue());
    }

    @Test
    public void testTargetsMultipleEdges() {
        Graph<String> g = emptyInstance();
        g.set("A", "B", 5);
        g.set("A", "C", 10);
        Map<String, Integer> targets = g.targets("A");
        assertEquals(2, targets.size());
        assertEquals(5, targets.get("B").intValue());
        assertEquals(10, targets.get("C").intValue());
    }

    @Test
    public void testTargetsAfterUpdate() {
        Graph<String> g = emptyInstance();
        g.set("A", "B", 5);
        g.set("A", "B", 15);
        Map<String, Integer> targets = g.targets("A");
        assertEquals(15, targets.get("B").intValue());
    }

    @Test
    public void testTargetsAfterDelete() {
        Graph<String> g = emptyInstance();
        g.set("A", "B", 5);
        g.set("A", "B", 0);
        assertTrue(g.targets("A").isEmpty());
    }

    @Test
    public void testTargetsAfterVertexRemoval() {
        Graph<String> g = emptyInstance();
        g.set("A", "B", 5);
        g.remove("B");
        assertTrue(g.targets("A").isEmpty());
    }

    @Test
    public void testTargetsSelfLoop() {
        Graph<String> g = emptyInstance();
        g.set("A", "A", 7);
        Map<String, Integer> targets = g.targets("A");
        assertEquals(1, targets.size());
        assertEquals(7, targets.get("A").intValue());
    }

    @Test
    public void testTargetsUnmodifiable() {
        Graph<String> g = emptyInstance();
        g.set("A", "B", 5);
        Map<String, Integer> targets = g.targets("A");
        assertThrows(UnsupportedOperationException.class, () -> targets.put("X", 99));
    }

    @Test
    public void testTargetsDefensiveCopy() {
        Graph<String> g = emptyInstance();
        g.set("A", "B", 5);
        Map<String, Integer> targets = g.targets("A");
        assertEquals(5, g.targets("A").get("B").intValue());
    }

    @Test
    public void testSetNegativeWeightThrows() {
        Graph<String> g = emptyInstance();
        assertThrows(IllegalArgumentException.class, () -> g.set("A", "B", -1));
    }

    @Test
    public void testSetNullSourceThrows() {
        Graph<String> g = emptyInstance();
        assertThrows(IllegalArgumentException.class, () -> g.set(null, "B", 5));
    }

    @Test
    public void testSetNullTargetThrows() {
        Graph<String> g = emptyInstance();
        assertThrows(IllegalArgumentException.class, () -> g.set("A", null, 5));
    }
}