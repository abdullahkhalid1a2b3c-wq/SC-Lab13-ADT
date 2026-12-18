package graph;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * ConcreteEdgesGraph implements Graph<String> using an edge-centric representation.
 *
 * Representation:
 *   - vertices: a Set of all vertex labels in the graph
 *   - edges: a List of Edge objects representing directed weighted edges
 *
 * Abstraction Function (AF):
 *   - The graph contains exactly the vertices in the set 'vertices'.
 *   - The graph contains exactly the directed edges represented by the Edge objects in 'edges'.
 *   - Each Edge(s, t, w) represents a directed edge from s to t with weight w.
 *
 * Representation Invariant (RI):
 *   - vertices != null
 *   - edges != null
 *   - No vertex in vertices is null
 *   - No Edge in edges is null
 *   - For every edge e in edges: e.getSource() is in vertices AND e.getTarget() is in vertices
 *   - For every edge e in edges: e.getWeight() > 0
 *   - No two edges in edges have the same (source, target) pair
 *
 * Safety from Rep Exposure:
 *   - vertices field is private and never returned directly; vertices() returns an unmodifiable defensive copy
 *   - edges field is private and never returned directly
 *   - Edge class is package-private and immutable; its fields are final and private
 *   - sources() and targets() return new HashMap instances (defensive copies)
 *   - No mutable internal state is exposed to clients
 */
public class ConcreteEdgesGraph implements Graph<String> {

    private final Set<String> vertices = new HashSet<>();
    private final List<Edge> edges = new ArrayList<>();

    /**
     * Creates an empty graph.
     */
    public ConcreteEdgesGraph() {
        checkRep();
    }

    /**
     * Checks the representation invariant.
     * Throws AssertionError if RI is violated.
     */
    private void checkRep() {
        assert vertices != null : "vertices set is null";
        assert edges != null : "edges list is null";

        for (String v : vertices) {
            assert v != null : "null vertex in vertices set";
        }

        for (Edge e : edges) {
            assert e != null : "null edge in edges list";
            assert vertices.contains(e.getSource()) : "edge source not in vertices: " + e.getSource();
            assert vertices.contains(e.getTarget()) : "edge target not in vertices: " + e.getTarget();
            assert e.getWeight() > 0 : "edge weight not positive: " + e.getWeight();
        }

        // Check for duplicate (source, target) pairs
        Set<String> seen = new HashSet<>();
        for (Edge e : edges) {
            String key = e.getSource() + "\0" + e.getTarget();
            assert !seen.contains(key) : "duplicate edge: " + e.getSource() + " -> " + e.getTarget();
            seen.add(key);
        }
    }

    @Override
    public boolean add(String vertex) {
        if (vertex == null) {
            throw new IllegalArgumentException("vertex cannot be null");
        }
        boolean added = vertices.add(vertex);
        checkRep();
        return added;
    }

    @Override
    public int set(String source, String target, int weight) {
        if (source == null || target == null) {
            throw new IllegalArgumentException("source and target cannot be null");
        }
        if (weight < 0) {
            throw new IllegalArgumentException("weight cannot be negative");
        }

        // Find existing edge
        Edge existingEdge = null;
        int existingIndex = -1;
        for (int i = 0; i < edges.size(); i++) {
            Edge e = edges.get(i);
            if (e.getSource().equals(source) && e.getTarget().equals(target)) {
                existingEdge = e;
                existingIndex = i;
                break;
            }
        }

        int previousWeight = 0;

        if (weight == 0) {
            // Remove edge if it exists
            if (existingEdge != null) {
                previousWeight = existingEdge.getWeight();
                edges.remove(existingIndex);
            }
            // Do NOT add missing vertices when weight == 0
        } else {
            // weight > 0: add or update edge
            if (existingEdge != null) {
                previousWeight = existingEdge.getWeight();
                edges.set(existingIndex, new Edge(source, target, weight));
            } else {
                // Add vertices if not present
                vertices.add(source);
                vertices.add(target);
                edges.add(new Edge(source, target, weight));
            }
        }

        checkRep();
        return previousWeight;
    }

    @Override
    public boolean remove(String vertex) {
        if (vertex == null || !vertices.contains(vertex)) {
            return false;
        }

        // Remove all edges where source or target equals vertex
        edges.removeIf(e -> e.getSource().equals(vertex) || e.getTarget().equals(vertex));

        // Remove the vertex
        vertices.remove(vertex);

        checkRep();
        return true;
    }

    @Override
    public Set<String> vertices() {
        checkRep();
        return Collections.unmodifiableSet(new HashSet<>(vertices));
    }

    @Override
    public Map<String, Integer> sources(String target) {
        checkRep();
        Map<String, Integer> result = new HashMap<>();
        for (Edge e : edges) {
            if (e.getTarget().equals(target)) {
                result.put(e.getSource(), e.getWeight());
            }
        }
        return Collections.unmodifiableMap(result);
    }

    @Override
    public Map<String, Integer> targets(String source) {
        checkRep();
        Map<String, Integer> result = new HashMap<>();
        for (Edge e : edges) {
            if (e.getSource().equals(source)) {
                result.put(e.getTarget(), e.getWeight());
            }
        }
        return Collections.unmodifiableMap(result);
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append("ConcreteEdgesGraph:\n");
        sb.append("  Vertices: ").append(vertices).append("\n");
        sb.append("  Edges:\n");
        for (Edge e : edges) {
            sb.append("    ").append(e.toString()).append("\n");
        }
        return sb.toString();
    }

    /**
     * Package-private immutable Edge class representing a directed weighted edge.
     *
     * Abstraction Function (AF):
     *   - Represents a directed edge from source to target with the given weight.
     *
     * Representation Invariant (RI):
     *   - source != null
     *   - target != null
     *   - weight >= 0
     *
     * Safety from Rep Exposure:
     *   - All fields are private and final
     *   - No mutable state; String is immutable, int is primitive
     *   - No methods mutate the object
     *   - equals/hashCode based on immutable fields
     */
    static class Edge {
        private final String source;
        private final String target;
        private final int weight;

        /**
         * Creates a new Edge.
         *
         * @param source the source vertex label
         * @param target the target vertex label
         * @param weight the edge weight (must be >= 0)
         * @throws IllegalArgumentException if source is null, target is null, or weight < 0
         */
        Edge(String source, String target, int weight) {
            if (source == null) {
                throw new IllegalArgumentException("source cannot be null");
            }
            if (target == null) {
                throw new IllegalArgumentException("target cannot be null");
            }
            if (weight < 0) {
                throw new IllegalArgumentException("weight cannot be negative");
            }
            this.source = source;
            this.target = target;
            this.weight = weight;
            checkRep();
        }

        private void checkRep() {
            assert source != null : "source is null";
            assert target != null : "target is null";
            assert weight >= 0 : "weight is negative: " + weight;
        }

        public String getSource() {
            return source;
        }

        public String getTarget() {
            return target;
        }

        public int getWeight() {
            return weight;
        }

        @Override
        public String toString() {
            return source + " -> " + target + " (" + weight + ")";
        }

        @Override
        public boolean equals(Object obj) {
            if (this == obj) return true;
            if (obj == null || getClass() != obj.getClass()) return false;
            Edge other = (Edge) obj;
            return weight == other.weight
                && source.equals(other.source)
                && target.equals(other.target);
        }

        @Override
        public int hashCode() {
            int result = source.hashCode();
            result = 31 * result + target.hashCode();
            result = 31 * result + weight;
            return result;
        }
    }
}