package graph;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * ConcreteVerticesGraph implements Graph<String> using a vertex-centric representation.
 *
 * Representation:
 *   - vertices: a List of Vertex objects, each representing a vertex and its incident edges
 *
 * Abstraction Function (AF):
 *   - The graph contains exactly the vertices whose labels appear in the 'vertices' list.
 *   - For each Vertex v in vertices, the outgoing edges are given by v.getTargets()
 *     (mapping target label -> weight) and the incoming edges are given by v.getSources()
 *     (mapping source label -> weight).
 *   - The graph contains a directed edge from s to t with weight w iff
 *     there exists a Vertex with label s whose targets map contains t -> w.
 *
 * Representation Invariant (RI):
 *   - vertices != null
 *   - No Vertex in vertices is null
 *   - No two vertices in vertices have the same label
 *   - For every Vertex v in vertices:
 *       - v.getLabel() != null
 *       - For every target in v.getTargets(): target vertex label exists in vertices
 *       - For every source in v.getSources(): source vertex label exists in vertices
 *       - All edge weights in v.getTargets() and v.getSources() are > 0
 *       - v.getTargets() and v.getSources() are consistent:
 *           For every (target, weight) in v.getTargets(),
 *           the Vertex with that target label has v.getLabel() in its sources map with same weight
 *   - No internal Vertex reference is ever returned to clients
 *
 * Safety from Rep Exposure:
 *   - vertices field is private and never returned directly
 *   - Vertex class is package-private and mutable but never exposed
 *   - vertices() returns an unmodifiable defensive copy of labels
 *   - sources() and targets() return new HashMap instances (defensive copies)
 *   - Vertex.getSources() and Vertex.getTargets() return defensive copies
 *   - No mutable internal state is exposed to clients
 */
public class ConcreteVerticesGraph implements Graph<String> {

    private final List<Vertex> vertices = new ArrayList<>();

    /**
     * Creates an empty graph.
     */
    public ConcreteVerticesGraph() {
        checkRep();
    }

    /**
     * Checks the representation invariant.
     * Throws AssertionError if RI is violated.
     */
    private void checkRep() {
        assert vertices != null : "vertices list is null";

        // Check no null vertices and no duplicate labels
        Set<String> seenLabels = new HashSet<>();
        for (Vertex v : vertices) {
            assert v != null : "null vertex in vertices list";
            String label = v.getLabel();
            assert label != null : "vertex has null label";
            assert !seenLabels.contains(label) : "duplicate vertex label: " + label;
            seenLabels.add(label);
        }

        // Check each vertex's edges
        for (Vertex v : vertices) {
            v.checkRep();

            // Check that all targets exist as vertices
            for (String target : v.getTargets().keySet()) {
                assert seenLabels.contains(target) : "target vertex not in graph: " + target;
            }

            // Check that all sources exist as vertices
            for (String source : v.getSources().keySet()) {
                assert seenLabels.contains(source) : "source vertex not in graph: " + source;
            }
        }

        // Check consistency between vertices' sources and targets
        for (Vertex v : vertices) {
            String label = v.getLabel();
            Map<String, Integer> targets = v.getTargets();
            for (Map.Entry<String, Integer> entry : targets.entrySet()) {
                String target = entry.getKey();
                int weight = entry.getValue();
                Vertex targetVertex = findVertex(target);
                assert targetVertex != null : "target vertex missing: " + target;
                Integer sourceWeight = targetVertex.getSources().get(label);
                assert sourceWeight != null && sourceWeight.equals(weight)
                    : "inconsistent edge weight for " + label + " -> " + target;
            }
        }
    }

    /**
     * Finds a vertex by label, or returns null if not found.
     */
    private Vertex findVertex(String label) {
        for (Vertex v : vertices) {
            if (v.getLabel().equals(label)) {
                return v;
            }
        }
        return null;
    }

    /**
     * Gets a vertex by label, creating it if it doesn't exist.
     */
    private Vertex getOrCreateVertex(String label) {
        Vertex v = findVertex(label);
        if (v == null) {
            v = new Vertex(label);
            vertices.add(v);
        }
        return v;
    }

    @Override
    public boolean add(String vertex) {
        if (vertex == null) {
            throw new IllegalArgumentException("vertex cannot be null");
        }
        if (findVertex(vertex) != null) {
            return false;
        }
        vertices.add(new Vertex(vertex));
        checkRep();
        return true;
    }

    @Override
    public int set(String source, String target, int weight) {
        if (source == null || target == null) {
            throw new IllegalArgumentException("source and target cannot be null");
        }
        if (weight < 0) {
            throw new IllegalArgumentException("weight cannot be negative");
        }

        int previousWeight = 0;

        if (weight == 0) {
            // Remove edge if it exists
            Vertex sourceVertex = findVertex(source);
            if (sourceVertex != null) {
                previousWeight = sourceVertex.removeTarget(target);
                // Also remove from target's sources
                Vertex targetVertex = findVertex(target);
                if (targetVertex != null) {
                    targetVertex.removeSource(source);
                }
            }
            // Do NOT add missing vertices when weight == 0
        } else {
            // weight > 0: add or update edge
            Vertex sourceVertex = getOrCreateVertex(source);
            Vertex targetVertex = getOrCreateVertex(target);

            previousWeight = sourceVertex.setTarget(target, weight);
            targetVertex.setSource(source, weight);
        }

        checkRep();
        return previousWeight;
    }

    @Override
    public boolean remove(String vertex) {
        if (vertex == null) {
            return false;
        }

        Vertex toRemove = findVertex(vertex);
        if (toRemove == null) {
            return false;
        }

        // Remove all incoming edges to this vertex
        for (String source : toRemove.getSources().keySet()) {
            Vertex sourceVertex = findVertex(source);
            if (sourceVertex != null) {
                sourceVertex.removeTarget(vertex);
            }
        }

        // Remove all outgoing edges from this vertex
        for (String target : toRemove.getTargets().keySet()) {
            Vertex targetVertex = findVertex(target);
            if (targetVertex != null) {
                targetVertex.removeSource(vertex);
            }
        }

        // Remove the vertex itself
        vertices.remove(toRemove);

        checkRep();
        return true;
    }

    @Override
    public Set<String> vertices() {
        checkRep();
        java.util.Set<String> result = new java.util.HashSet<>();
        for (Vertex v : vertices) {
            result.add(v.getLabel());
        }
        return Collections.unmodifiableSet(result);
    }

    @Override
    public Map<String, Integer> sources(String target) {
        checkRep();
        Vertex targetVertex = findVertex(target);
        if (targetVertex == null) {
            return Collections.emptyMap();
        }
        // Return defensive copy
        return Collections.unmodifiableMap(new HashMap<>(targetVertex.getSources()));
    }

    @Override
    public Map<String, Integer> targets(String source) {
        checkRep();
        Vertex sourceVertex = findVertex(source);
        if (sourceVertex == null) {
            return Collections.emptyMap();
        }
        // Return defensive copy
        return Collections.unmodifiableMap(new HashMap<>(sourceVertex.getTargets()));
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append("ConcreteVerticesGraph:\n");
        sb.append("  Vertices: ");
        for (int i = 0; i < vertices.size(); i++) {
            if (i > 0) sb.append(", ");
            sb.append(vertices.get(i).getLabel());
        }
        sb.append("\n  Edges:\n");
        for (Vertex v : vertices) {
            for (Map.Entry<String, Integer> entry : v.getTargets().entrySet()) {
                sb.append("    ").append(v.getLabel())
                  .append(" -> ").append(entry.getKey())
                  .append(" (").append(entry.getValue()).append(")\n");
            }
        }
        return sb.toString();
    }

    /**
     * Package-private mutable Vertex class representing a vertex and its incident edges.
     *
     * Abstraction Function (AF):
     *   - Represents a vertex with the given label.
     *   - Outgoing edges are represented by the 'targets' map: target label -> weight.
     *   - Incoming edges are represented by the 'sources' map: source label -> weight.
     *
     * Representation Invariant (RI):
     *   - label != null
     *   - targets != null, sources != null
     *   - No key in targets or sources is null
     *   - All weights in targets and sources are > 0
     *   - targets and sources are consistent with each other (enforced by graph-level RI)
     *
     * Safety from Rep Exposure:
     *   - label is private and final (String is immutable)
     *   - targets and sources are private
     *   - getTargets() and getSources() return defensive copies (new HashMap)
     *   - No mutable internal state is exposed to clients
     *   - Vertex is package-private, never returned to clients
     */
    static class Vertex {
        private final String label;
        private final Map<String, Integer> targets = new HashMap<>();  // outgoing edges
        private final Map<String, Integer> sources = new HashMap<>();  // incoming edges

        /**
         * Creates a new Vertex with the given label.
         *
         * @param label the vertex label
         * @throws IllegalArgumentException if label is null
         */
        Vertex(String label) {
            if (label == null) {
                throw new IllegalArgumentException("label cannot be null");
            }
            this.label = label;
            checkRep();
        }

        private void checkRep() {
            assert label != null : "label is null";
            assert targets != null : "targets map is null";
            assert sources != null : "sources map is null";

            for (String t : targets.keySet()) {
                assert t != null : "null target in targets";
                assert targets.get(t) > 0 : "non-positive weight in targets: " + targets.get(t);
            }

            for (String s : sources.keySet()) {
                assert s != null : "null source in sources";
                assert sources.get(s) > 0 : "non-positive weight in sources: " + sources.get(s);
            }
        }

        public String getLabel() {
            return label;
        }

        /**
         * Returns a defensive copy of the outgoing edges map.
         */
        public Map<String, Integer> getTargets() {
            return new HashMap<>(targets);
        }

        /**
         * Returns a defensive copy of the incoming edges map.
         */
        public Map<String, Integer> getSources() {
            return new HashMap<>(sources);
        }

        /**
         * Sets or updates an outgoing edge to the given target with the given weight.
         *
         * @param target the target vertex label
         * @param weight the edge weight (> 0)
         * @return the previous weight (0 if no such edge existed)
         */
        int setTarget(String target, int weight) {
            int previous = targets.getOrDefault(target, 0);
            if (weight > 0) {
                targets.put(target, weight);
            } else {
                targets.remove(target);
            }
            checkRep();
            return previous;
        }

        /**
         * Sets or updates an incoming edge from the given source with the given weight.
         *
         * @param source the source vertex label
         * @param weight the edge weight (> 0)
         * @return the previous weight (0 if no such edge existed)
         */
        int setSource(String source, int weight) {
            int previous = sources.getOrDefault(source, 0);
            if (weight > 0) {
                sources.put(source, weight);
            } else {
                sources.remove(source);
            }
            checkRep();
            return previous;
        }

        /**
         * Removes an outgoing edge to the given target.
         *
         * @param target the target vertex label
         * @return the previous weight (0 if no such edge existed)
         */
        int removeTarget(String target) {
            Integer prev = targets.remove(target);
            checkRep();
            return prev != null ? prev : 0;
        }

        /**
         * Removes an incoming edge from the given source.
         *
         * @param source the source vertex label
         * @return the previous weight (0 if no such edge existed)
         */
        int removeSource(String source) {
            Integer prev = sources.remove(source);
            checkRep();
            return prev != null ? prev : 0;
        }

        @Override
        public String toString() {
            return "Vertex(" + label + ")";
        }
    }
}