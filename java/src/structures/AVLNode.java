package structures;

/**
 * Clase que representa un nodo en un Árbol AVL.
 * Extiende la funcionalidad de un nodo BST agregando la altura
 * para calcular el factor de balance.
 */
public class AVLNode {
    private int value;
    private AVLNode left;
    private AVLNode right;
    private int height;

    /**
     * Constructor del nodo AVL.
     * @param value Valor entero del nodo.
     */
    public AVLNode(int value) {
        this.value = value;
        this.left = null;
        this.right = null;
        this.height = 0;
    }

    // ==================== GETTERS ====================

    public int getValue() {
        return value;
    }

    public AVLNode getLeft() {
        return left;
    }

    public AVLNode getRight() {
        return right;
    }

    public int getHeight() {
        return height;
    }

    // ==================== SETTERS ====================

    public void setValue(int value) {
        this.value = value;
    }

    public void setLeft(AVLNode left) {
        this.left = left;
    }

    public void setRight(AVLNode right) {
        this.right = right;
    }

    public void setHeight(int height) {
        this.height = height;
    }

    // ==================== UTILIDADES ====================

    /**
     * Verifica si el nodo es una hoja (sin hijos).
     */
    public boolean isLeaf() {
        return left == null && right == null;
    }

    /**
     * Obtiene el factor de balance del nodo.
     * Factor = altura(izquierdo) - altura(derecho)
     */
    public int getBalanceFactor() {
        int leftHeight = (left != null) ? left.height : -1;
        int rightHeight = (right != null) ? right.height : -1;
        return leftHeight - rightHeight;
    }

    /**
     * Serializa el nodo y su subárbol a formato JSON.
     * Incluye el factor de balance para visualización.
     */
    public String toJson() {
        StringBuilder sb = new StringBuilder();
        sb.append("{");
        sb.append("\"value\":").append(value);
        sb.append(",\"height\":").append(height);
        sb.append(",\"balanceFactor\":").append(getBalanceFactor());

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
        return "AVLNode{value=" + value + ", bf=" + getBalanceFactor() + "}";
    }
}
