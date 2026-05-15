package structures;

/**
 * Clase que representa un nodo en un Grafo.
 * Cada nodo tiene un ID único, una etiqueta visible y coordenadas para visualización.
 */
public class GraphNode {
    private String id;
    private String label;
    private double x;
    private double y;

    /**
     * Constructor del nodo de grafo.
     * @param id Identificador único del nodo.
     * @param label Etiqueta visible del nodo.
     */
    public GraphNode(String id, String label) {
        this.id = id;
        this.label = label;
        this.x = Math.random() * 600 + 100;
        this.y = Math.random() * 400 + 100;
    }

    // ==================== GETTERS ====================

    public String getId() {
        return id;
    }

    public String getLabel() {
        return label;
    }

    public double getX() {
        return x;
    }

    public double getY() {
        return y;
    }

    // ==================== SETTERS ====================

    public void setLabel(String label) {
        this.label = label;
    }

    public void setX(double x) {
        this.x = x;
    }

    public void setY(double y) {
        this.y = y;
    }

    // ==================== UTILIDADES ====================

    public String toJson() {
        StringBuilder sb = new StringBuilder();
        sb.append("{");
        sb.append("\"id\":\"").append(escapeJson(id)).append("\"");
        sb.append(",\"label\":\"").append(escapeJson(label)).append("\"");
        sb.append(",\"x\":").append(x);
        sb.append(",\"y\":").append(y);
        sb.append("}");
        return sb.toString();
    }

    private String escapeJson(String s) {
        if (s == null) return "";
        return s.replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\n", "\\n")
                .replace("\r", "\\r")
                .replace("\t", "\\t");
    }

    @Override
    public String toString() {
        return "GraphNode{id='" + id + "', label='" + label + "'}";
    }
}
