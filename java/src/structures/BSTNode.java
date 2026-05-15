package structures;

/**
 * Clase que representa un nodo en un Árbol Binario de Búsqueda (BST).
 * Cada nodo contiene un valor entero y referencias a sus hijos izquierdo y derecho.
 */
public class BSTNode {
    private int value;
    private BSTNode left;
    private BSTNode right;

    /**
     * Constructor del nodo BST.
     * @param value Valor entero del nodo.
     */
    public BSTNode(int value) {
        this.value = value;
        this.left = null;
        this.right = null;
    }

    // ==================== GETTERS ====================

    public int getValue() {
        return value;
    }

    public BSTNode getLeft() {
        return left;
    }

    public BSTNode getRight() {
        return right;
    }

    // ==================== SETTERS ====================

    public void setValue(int value) {
        this.value = value;
    }

    public void setLeft(BSTNode left) {
        this.left = left;
    }

    public void setRight(BSTNode right) {
        this.right = right;
    }

    // ==================== UTILIDADES ====================

    /**
     * Verifica si el nodo es una hoja (sin hijos).
     * @return true si no tiene hijos.
     */
    public boolean isLeaf() {
        return left == null && right == null;
    }

    /**
     * Serializa el nodo y su subárbol a formato JSON.
     * @return String JSON representando el nodo.
     */
    public String toJson() {
        StringBuilder sb = new StringBuilder();
        sb.append("{");
        sb.append("\"value\":").append(value);

        if (left != null) {
            sb.append(",\"left\":").append(left.toJson());
        } else {
            sb.append(",\"left\":null");
        }

        if (right != null) {
            sb.append(",\"right\":").append(right.toJson());
        } else {
            sb.append(",\"right\":null");
        }

        sb.append("}");
        return sb.toString();
    }

    @Override
    public String toString() {
        return "BSTNode{value=" + value + "}";
    }
}
