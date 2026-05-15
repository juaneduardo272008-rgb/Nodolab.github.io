package structures;

/**
 * Clase que representa una arista en un grafo.
 * Puede ser ponderada (con peso).
 */
public class Edge {
    private String fromId;
    private String toId;
    private int weight;

    /**
     * Constructor de la arista.
     * @param fromId ID del nodo origen.
     * @param toId ID del nodo destino.
     * @param weight Peso de la arista.
     */
    public Edge(String fromId, String toId, int weight) {
        this.fromId = fromId;
        this.toId = toId;
        this.weight = weight;
    }

    /**
     * Constructor sin peso (peso = 1 por defecto).
     */
    public Edge(String fromId, String toId) {
        this(fromId, toId, 1);
    }

    // ==================== GETTERS ====================

    public String getFromId() {
        return fromId;
    }

    public String getToId() {
        return toId;
    }

    public int getWeight() {
        return weight;
    }

    // ==================== SETTERS ====================

    public void setWeight(int weight) {
        this.weight = weight;
    }

    // ==================== UTILIDADES ====================

    public String toJson() {
        StringBuilder sb = new StringBuilder();
        sb.append("{");
        sb.append("\"from\":\"").append(fromId).append("\"");
        sb.append(",\"to\":\"").append(toId).append("\"");
        sb.append(",\"weight\":").append(weight);
        sb.append("}");
        return sb.toString();
    }

    @Override
    public String toString() {
        return "Edge{" + fromId + " -> " + toId + ", weight=" + weight + "}";
    }
}
