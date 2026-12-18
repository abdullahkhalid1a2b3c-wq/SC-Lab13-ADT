package graph;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Testing Strategy for ConcreteVerticesGraph:
 *
 * ConcreteVerticesGraph uses a vertex-centric representation with:
 * - List<Vertex> vertices
 *
 * Additional tests beyond GraphInstanceTest:
 * - toString() format for empty graph, vertices only, vertices with edges
 * - Vertex constructor validation (null label)
 * - Vertex edge add/update/remove
 * - Vertex getSources()/getTargets() return defensive copies
 * - Vertex toString()
 */
public class ConcreteVerticesGraphTest extends GraphInstanceTest {

    @Override
    public Graph<String> emptyInstance() {
        return new ConcreteVerticesGraph();
    }

    // === ConcreteVerticesGraph.toString() tests ===

    @Test
    public void testToStringEmptyGraph() {
        ConcreteVerticesGraph g = new ConcreteVerticesGraph();
        String s = g.toString();
        assertTrue(s.contains("ConcreteVerticesGraph"));
        assertTrue(s.contains("Vertices: "));
        assertTrue(s.contains("Edges:"));
    }

    @Test
    public void testToStringVerticesOnly() {
        ConcreteVerticesGraph g = new ConcreteVerticesGraph();
        g.add("A");
        g.add("B");
        String s = g.toString();
        assertTrue(s.contains("A"));
        assertTrue(s.contains("B"));
        assertTrue(s.contains("Edges:"));
    }

    @Test
    public void testToStringWithEdges() {
        ConcreteVerticesGraph g = new ConcreteVerticesGraph();
        g.set("A", "B", 5);
        g.set("B", "C", 10);
        String s = g.toString();
        assertTrue(s.contains("A -> B (5)"));
        assertTrue(s.contains("B -> C (10)"));
    }

    // === Vertex tests ===

    @Test
    public void testVertexConstructorNullLabelThrows() {
        assertThrows(IllegalArgumentException.class, () ->
            new ConcreteVerticesGraph.Vertex(null));
    }

    @Test
    public void testVertexGetLabel() {
        ConcreteVerticesGraph.Vertex v = new ConcreteVerticesGraph.Vertex("A");
        assertEquals("A", v.getLabel());
    }

    @Test
    public void testVertexSetTarget() {
        ConcreteVerticesGraph.Vertex v = new ConcreteVerticesGraph.Vertex("A");
        int prev = v.setTarget("B", 5);
        assertEquals(0, prev);
        assertEquals(5, v.getTargets().get("B").intValue());
    }

    @Test
    public void testVertexUpdateTarget() {
        ConcreteVerticesGraph.Vertex v = new ConcreteVerticesGraph.Vertex("A");
        v.setTarget("B", 5);
        int prev = v.setTarget("B", 15);
        assertEquals(5, prev);
        assertEquals(15, v.getTargets().get("B").intValue());
    }

    @Test
    public void testVertexRemoveTarget() {
        ConcreteVerticesGraph.Vertex v = new ConcreteVerticesGraph.Vertex("A");
        v.setTarget("B", 5);
        int prev = v.removeTarget("B");
        assertEquals(5, prev);
        assertTrue(v.getTargets().isEmpty());
    }

    @Test
    public void testVertexRemoveNonExistentTarget() {
        ConcreteVerticesGraph.Vertex v = new ConcreteVerticesGraph.Vertex("A");
        int prev = v.removeTarget("B");
        assertEquals(0, prev);
    }

    @Test
    public void testVertexSetSource() {
        ConcreteVerticesGraph.Vertex v = new ConcreteVerticesGraph.Vertex("B");
        int prev = v.setSource("A", 5);
        assertEquals(0, prev);
        assertEquals(5, v.getSources().get("A").intValue());
    }

    @Test
    public void testVertexRemoveSource() {
        ConcreteVerticesGraph.Vertex v = new ConcreteVerticesGraph.Vertex("B");
        v.setSource("A", 5);
        int prev = v.removeSource("A");
        assertEquals(5, prev);
        assertTrue(v.getSources().isEmpty());
    }

    @Test
    public void testVertexGetTargetsDefensiveCopy() {
        ConcreteVerticesGraph.Vertex v = new ConcreteVerticesGraph.Vertex("A");
        v.setTarget("B", 5);
        var targets = v.getTargets();
        // The returned map is a copy, so modifying it shouldn't affect the vertex
        targets.put("C", 99);
        assertFalse(v.getTargets().containsKey("C"));
        assertEquals(5, v.getTargets().get("B").intValue());
    }

    @Test
    public void testVertexGetSourcesDefensiveCopy() {
        ConcreteVerticesGraph.Vertex v = new ConcreteVerticesGraph.Vertex("B");
        v.setSource("A", 5);
        var sources = v.getSources();
        // The returned map is a copy, so modifying it shouldn't affect the vertex
        sources.put("C", 99);
        assertFalse(v.getSources().containsKey("C"));
        assertEquals(5, v.getSources().get("A").intValue());
    }

    @Test
    public void testVertexToString() {
        ConcreteVerticesGraph.Vertex v = new ConcreteVerticesGraph.Vertex("A");
        assertEquals("Vertex(A)", v.toString());
    }
}