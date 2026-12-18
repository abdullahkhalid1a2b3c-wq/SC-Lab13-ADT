package graph;

import java.util.Map;
import java.util.Set;

/**
 * A mutable, weighted, directed graph with vertices identified by immutable labels of type L.
 * <p>
 * Graph is an abstract data type. Concrete implementations include {@link ConcreteEdgesGraph}
 * (edge-centric representation) and {@link ConcreteVerticesGraph} (vertex-centric representation).
 *
 * @param <L> the type of vertex labels; must be immutable
 */
public interface Graph<L> {
    /**
     * Returns a new empty graph.
     *
     * @param <L> the label type
     * @return a new empty Graph instance
     */
    @SuppressWarnings("unchecked")
    public static <L> Graph<L> empty() {
        return (Graph<L>) new ConcreteEdgesGraph();
    }

    /**
     * Adds a vertex to the graph.
     *
     * @param vertex the label of the vertex to add
     * @return true if the vertex was added, false if it already existed in the graph
     * @throws IllegalArgumentException if vertex is null
     */
    boolean add(L vertex);

    /**
     * Sets the weight of the directed edge from source to target.
     *
     * If weight > 0: adds or updates the edge from source to target with the given weight.
     * If source or target vertices do not exist, they are added to the graph.
     * If an edge already exists, its weight is replaced.
     *
     * If weight == 0: removes the edge from source to target if it exists.
     * Does not add missing vertices when weight == 0.
     *
     * @param source the source vertex label
     * @param target the target vertex label
     * @param weight the new edge weight (must be >= 0)
     * @return the previous weight of the edge (0 if no such edge existed)
     * @throws IllegalArgumentException if source is null, target is null, or weight < 0
     */
    int set(L source, L target, int weight);

    /**
     * Removes a vertex and all its incident edges from the graph.
     *
     * @param vertex the label of the vertex to remove
     * @return true if the vertex was removed, false if it was not in the graph
     * @throws IllegalArgumentException if vertex is null
     */
    boolean remove(L vertex);

    /**
     * Returns all vertices in the graph.
     *
     * @return an unmodifiable set of all vertex labels
     */
    Set<L> vertices();

    /**
     * Returns all incoming edges to the target vertex.
     *
     * @param target the target vertex label
     * @return an unmodifiable map from source vertex labels to edge weights;
     *         empty if target has no incoming edges or does not exist
     */
    Map<L, Integer> sources(L target);

    /**
     * Returns all outgoing edges from the source vertex.
     *
     * @param source the source vertex label
     * @return an unmodifiable map from target vertex labels to edge weights;
     *         empty if source has no outgoing edges or does not exist
     */
    Map<L, Integer> targets(L source);
}