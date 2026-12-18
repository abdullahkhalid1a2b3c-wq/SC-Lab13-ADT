package graph;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Testing Strategy for ConcreteEdgesGraph:
 *
 * ConcreteEdgesGraph uses an edge-centric representation with:
 * - Set<String> vertices
 * - List<Edge> edges
 *
 * Additional tests beyond GraphInstanceTest:
 * - toString() format for empty graph, vertices only, vertices with edges
 * - Edge constructor validation (null source, null target, negative weight)
 * - Edge weight == 0 allowed
 * - Edge getters
 * - Edge toString() exact format "source -> target (weight)"
 * - Edge equals/hashCode
 */
public class ConcreteEdgesGraphTest extends GraphInstanceTest {

    @Override
    public Graph<String> emptyInstance() {
        return new ConcreteEdgesGraph();
    }

    // === ConcreteEdgesGraph.toString() tests ===

    @Test
    public void testToStringEmptyGraph() {
        ConcreteEdgesGraph g = new ConcreteEdgesGraph();
        String s = g.toString();
        assertTrue(s.contains("ConcreteEdgesGraph"));
        assertTrue(s.contains("Vertices: []"));
        assertTrue(s.contains("Edges:"));
    }

    @Test
    public void testToStringVerticesOnly() {
        ConcreteEdgesGraph g = new ConcreteEdgesGraph();
        g.add("A");
        g.add("B");
        String s = g.toString();
        assertTrue(s.contains("Vertices: [A, B]") || s.contains("Vertices: [B, A]"));
        assertTrue(s.contains("Edges:"));
    }

    @Test
    public void testToStringWithEdges() {
        ConcreteEdgesGraph g = new ConcreteEdgesGraph();
        g.set("A", "B", 5);
        g.set("B", "C", 10);
        String s = g.toString();
        assertTrue(s.contains("A -> B (5)"));
        assertTrue(s.contains("B -> C (10)"));
    }

    // === Edge tests ===

    @Test
    public void testEdgeConstructorNullSourceThrows() {
        assertThrows(IllegalArgumentException.class, () ->
            new ConcreteEdgesGraph.Edge(null, "B", 5));
    }

    @Test
    public void testEdgeConstructorNullTargetThrows() {
        assertThrows(IllegalArgumentException.class, () ->
            new ConcreteEdgesGraph.Edge("A", null, 5));
    }

    @Test
    public void testEdgeConstructorNegativeWeightThrows() {
        assertThrows(IllegalArgumentException.class, () ->
            new ConcreteEdgesGraph.Edge("A", "B", -1));
    }

    @Test
    public void testEdgeConstructorWeightZeroAllowed() {
        ConcreteEdgesGraph.Edge e = new ConcreteEdgesGraph.Edge("A", "B", 0);
        assertEquals("A", e.getSource());
        assertEquals("B", e.getTarget());
        assertEquals(0, e.getWeight());
    }

    @Test
    public void testEdgeGetters() {
        ConcreteEdgesGraph.Edge e = new ConcreteEdgesGraph.Edge("A", "B", 5);
        assertEquals("A", e.getSource());
        assertEquals("B", e.getTarget());
        assertEquals(5, e.getWeight());
    }

    @Test
    public void testEdgeToStringFormat() {
        ConcreteEdgesGraph.Edge e = new ConcreteEdgesGraph.Edge("A", "B", 5);
        assertEquals("A -> B (5)", e.toString());
    }

    @Test
    public void testEdgeEqualsSameObject() {
        ConcreteEdgesGraph.Edge e1 = new ConcreteEdgesGraph.Edge("A", "B", 5);
        ConcreteEdgesGraph.Edge e2 = new ConcreteEdgesGraph.Edge("A", "B", 5);
        assertEquals(e1, e2);
        assertEquals(e1.hashCode(), e2.hashCode());
    }

    @Test
    public void testEdgeEqualsDifferentWeight() {
        ConcreteEdgesGraph.Edge e1 = new ConcreteEdgesGraph.Edge("A", "B", 5);
        ConcreteEdgesGraph.Edge e2 = new ConcreteEdgesGraph.Edge("A", "B", 10);
        assertNotEquals(e1, e2);
    }

    @Test
    public void testEdgeEqualsDifferentSource() {
        ConcreteEdgesGraph.Edge e1 = new ConcreteEdgesGraph.Edge("A", "B", 5);
        ConcreteEdgesGraph.Edge e2 = new ConcreteEdgesGraph.Edge("C", "B", 5);
        assertNotEquals(e1, e2);
    }

    @Test
    public void testEdgeEqualsDifferentTarget() {
        ConcreteEdgesGraph.Edge e1 = new ConcreteEdgesGraph.Edge("A", "B", 5);
        ConcreteEdgesGraph.Edge e2 = new ConcreteEdgesGraph.Edge("A", "C", 5);
        assertNotEquals(e1, e2);
    }

    @Test
    public void testEdgeEqualsNull() {
        ConcreteEdgesGraph.Edge e = new ConcreteEdgesGraph.Edge("A", "B", 5);
        assertNotEquals(e, null);
    }

    @Test
    public void testEdgeEqualsDifferentType() {
        ConcreteEdgesGraph.Edge e = new ConcreteEdgesGraph.Edge("A", "B", 5);
        assertNotEquals(e, "not an edge");
    }

    @Test
    public void testEdgeHashCodeConsistent() {
        ConcreteEdgesGraph.Edge e1 = new ConcreteEdgesGraph.Edge("A", "B", 5);
        ConcreteEdgesGraph.Edge e2 = new ConcreteEdgesGraph.Edge("A", "B", 5);
        assertEquals(e1.hashCode(), e2.hashCode());
    }
}