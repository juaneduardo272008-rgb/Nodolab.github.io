package structures;

import java.util.*;

/**
 * Implementación de un Grafo usando lista de adyacencia.
 * Soporta grafos dirigidos y no dirigidos, con aristas ponderadas.
 * Incluye algoritmos BFS y DFS.
 */
public class Graph {
    private Map<String, GraphNode> nodes;
    private Map<String, List<Edge>> adjacencyList;
    private boolean directed;
    private int nodeCounter;

    /**
     * Constructor del grafo.
     * @param directed true para grafo dirigido, false para no dirigido.
     */
    public Graph(boolean directed) {
        this.nodes = new LinkedHashMap<>();
        this.adjacencyList = new LinkedHashMap<>();
        this.directed = directed;
        this.nodeCounter = 0;
    }

    /**
     * Constructor por defecto: grafo no dirigido.
     */
    public Graph() {
        this(false);
    }

    // ==================== OPERACIONES CON NODOS ====================

    /**
     * Agrega un nodo al grafo.
     * @param label Etiqueta del nodo.
     * @return El nodo creado.
     */
    public GraphNode addNode(String label) {
        String id = "n" + (nodeCounter++);
        GraphNode node = new GraphNode(id, label);

        // Posicionar nodos en círculo
        int count = nodes.size();
        double angle = (2 * Math.PI * count) / Math.max(count + 1, 6);
        double centerX = 400, centerY = 300, radius = 200;
        node.setX(centerX + radius * Math.cos(angle));
        node.setY(centerY + radius * Math.sin(angle));

        nodes.put(id, node);
        adjacencyList.put(id, new ArrayList<>());
        return node;
    }

    /**
     * Elimina un nodo y todas sus aristas asociadas.
     * @param id ID del nodo a eliminar.
     * @return true si se eliminó, false si no existía.
     */
    public boolean removeNode(String id) {
        if (!nodes.containsKey(id)) {
            return false;
        }

        // Eliminar todas las aristas que apuntan a este nodo
        for (Map.Entry<String, List<Edge>> entry : adjacencyList.entrySet()) {
            entry.getValue().removeIf(edge -> edge.getToId().equals(id));
        }

        // Eliminar el nodo y su lista de adyacencia
        nodes.remove(id);
        adjacencyList.remove(id);
        return true;
    }

    // ==================== OPERACIONES CON ARISTAS ====================

    /**
     * Agrega una arista entre dos nodos.
     * @param fromId ID del nodo origen.
     * @param toId ID del nodo destino.
     * @param weight Peso de la arista.
     * @return true si se agregó, false si ya existía o los nodos no existen.
     */
    public boolean addEdge(String fromId, String toId, int weight) {
        if (!nodes.containsKey(fromId) || !nodes.containsKey(toId)) {
            return false;
        }

        // Verificar si la arista ya existe
        for (Edge edge : adjacencyList.get(fromId)) {
            if (edge.getToId().equals(toId)) {
                return false;
            }
        }

        adjacencyList.get(fromId).add(new Edge(fromId, toId, weight));

        // Si es no dirigido, agregar también la arista inversa
        if (!directed) {
            adjacencyList.get(toId).add(new Edge(toId, fromId, weight));
        }

        return true;
    }

    /**
     * Elimina una arista entre dos nodos.
     * @param fromId ID del nodo origen.
     * @param toId ID del nodo destino.
     * @return true si se eliminó.
     */
    public boolean removeEdge(String fromId, String toId) {
        if (!adjacencyList.containsKey(fromId)) {
            return false;
        }

        boolean removed = adjacencyList.get(fromId).removeIf(
            edge -> edge.getToId().equals(toId)
        );

        // Si es no dirigido, eliminar también la arista inversa
        if (!directed && adjacencyList.containsKey(toId)) {
            adjacencyList.get(toId).removeIf(
                edge -> edge.getToId().equals(fromId)
            );
        }

        return removed;
    }

    // ==================== ALGORITMOS DE RECORRIDO ====================

    /**
     * Búsqueda en Anchura (BFS) desde un nodo inicial.
     * @param startId ID del nodo de inicio.
     * @return Lista ordenada de IDs de nodos visitados.
     */
    public List<String> bfs(String startId) {
        List<String> visited = new ArrayList<>();
        if (!nodes.containsKey(startId)) {
            return visited;
        }

        Set<String> visitedSet = new LinkedHashSet<>();
        Queue<String> queue = new LinkedList<>();

        queue.add(startId);
        visitedSet.add(startId);

        while (!queue.isEmpty()) {
            String currentId = queue.poll();
            visited.add(currentId);

            List<Edge> neighbors = adjacencyList.get(currentId);
            if (neighbors != null) {
                // Ordenar vecinos por label para consistencia
                neighbors.sort((a, b) -> {
                    String labelA = nodes.get(a.getToId()).getLabel();
                    String labelB = nodes.get(b.getToId()).getLabel();
                    return labelA.compareTo(labelB);
                });

                for (Edge edge : neighbors) {
                    if (!visitedSet.contains(edge.getToId())) {
                        visitedSet.add(edge.getToId());
                        queue.add(edge.getToId());
                    }
                }
            }
        }

        return visited;
    }

    /**
     * Búsqueda en Profundidad (DFS) desde un nodo inicial.
     * @param startId ID del nodo de inicio.
     * @return Lista ordenada de IDs de nodos visitados.
     */
    public List<String> dfs(String startId) {
        List<String> visited = new ArrayList<>();
        if (!nodes.containsKey(startId)) {
            return visited;
        }

        Set<String> visitedSet = new LinkedHashSet<>();
        dfsRecursive(startId, visitedSet, visited);
        return visited;
    }

    private void dfsRecursive(String currentId, Set<String> visitedSet, List<String> visited) {
        visitedSet.add(currentId);
        visited.add(currentId);

        List<Edge> neighbors = adjacencyList.get(currentId);
        if (neighbors != null) {
            // Ordenar vecinos por label para consistencia
            List<Edge> sorted = new ArrayList<>(neighbors);
            sorted.sort((a, b) -> {
                String labelA = nodes.get(a.getToId()).getLabel();
                String labelB = nodes.get(b.getToId()).getLabel();
                return labelA.compareTo(labelB);
            });

            for (Edge edge : sorted) {
                if (!visitedSet.contains(edge.getToId())) {
                    dfsRecursive(edge.getToId(), visitedSet, visited);
                }
            }
        }
    }

    // ==================== CONSULTAS ====================

    public List<Edge> getNeighbors(String nodeId) {
        return adjacencyList.getOrDefault(nodeId, new ArrayList<>());
    }

    public GraphNode getNode(String id) {
        return nodes.get(id);
    }

    public Collection<GraphNode> getNodes() {
        return nodes.values();
    }

    public boolean isDirected() {
        return directed;
    }

    public void setDirected(boolean directed) {
        this.directed = directed;
    }

    public int getNodeCount() {
        return nodes.size();
    }

    public void clear() {
        nodes.clear();
        adjacencyList.clear();
        nodeCounter = 0;
    }

    public boolean updateNodePosition(String id, double x, double y) {
        GraphNode node = nodes.get(id);
        if (node == null) return false;
        node.setX(x);
        node.setY(y);
        return true;
    }

    // ==================== SERIALIZACIÓN JSON ====================

    public String toJson() {
        StringBuilder sb = new StringBuilder();
        sb.append("{");
        sb.append("\"directed\":").append(directed);
        sb.append(",\"nodeCount\":").append(nodes.size());

        // Nodos
        sb.append(",\"nodes\":[");
        boolean first = true;
        for (GraphNode node : nodes.values()) {
            if (!first) sb.append(",");
            sb.append(node.toJson());
            first = false;
        }
        sb.append("]");

        // Aristas (sin duplicar en grafos no dirigidos)
        sb.append(",\"edges\":[");
        Set<String> addedEdges = new HashSet<>();
        first = true;
        for (Map.Entry<String, List<Edge>> entry : adjacencyList.entrySet()) {
            for (Edge edge : entry.getValue()) {
                String edgeKey;
                if (!directed) {
                    String minId = edge.getFromId().compareTo(edge.getToId()) < 0
                                   ? edge.getFromId() : edge.getToId();
                    String maxId = edge.getFromId().compareTo(edge.getToId()) >= 0
                                   ? edge.getFromId() : edge.getToId();
                    edgeKey = minId + "-" + maxId;
                } else {
                    edgeKey = edge.getFromId() + "->" + edge.getToId();
                }

                if (!addedEdges.contains(edgeKey)) {
                    if (!first) sb.append(",");
                    sb.append(edge.toJson());
                    addedEdges.add(edgeKey);
                    first = false;
                }
            }
        }
        sb.append("]");

        sb.append("}");
        return sb.toString();
    }
}
