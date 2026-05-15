package structures;

import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;
import java.util.Queue;

/**
 * Implementación de un Árbol AVL (auto-balanceado).
 * Mantiene el factor de balance entre -1 y 1 en cada nodo
 * mediante rotaciones automáticas después de cada inserción o eliminación.
 */
public class AVLTree {
    private AVLNode root;
    private int size;

    public AVLTree() {
        this.root = null;
        this.size = 0;
    }

    // ==================== ROTACIONES ====================

    /**
     * Rotación simple a la derecha (caso Left-Left).
     */
    private AVLNode rotateRight(AVLNode y) {
        AVLNode x = y.getLeft();
        AVLNode t2 = x.getRight();

        x.setRight(y);
        y.setLeft(t2);

        updateHeight(y);
        updateHeight(x);

        return x;
    }

    /**
     * Rotación simple a la izquierda (caso Right-Right).
     */
    private AVLNode rotateLeft(AVLNode x) {
        AVLNode y = x.getRight();
        AVLNode t2 = y.getLeft();

        y.setLeft(x);
        x.setRight(t2);

        updateHeight(x);
        updateHeight(y);

        return y;
    }

    /**
     * Actualiza la altura de un nodo basándose en sus hijos.
     */
    private void updateHeight(AVLNode node) {
        if (node == null) return;
        int leftH = (node.getLeft() != null) ? node.getLeft().getHeight() : -1;
        int rightH = (node.getRight() != null) ? node.getRight().getHeight() : -1;
        node.setHeight(1 + Math.max(leftH, rightH));
    }

    /**
     * Obtiene el factor de balance de un nodo.
     */
    private int getBalance(AVLNode node) {
        if (node == null) return 0;
        return node.getBalanceFactor();
    }

    /**
     * Balancea un nodo aplicando rotaciones si es necesario.
     */
    private AVLNode balance(AVLNode node) {
        if (node == null) return null;

        updateHeight(node);
        int bf = getBalance(node);

        // Caso Left-Left
        if (bf > 1 && getBalance(node.getLeft()) >= 0) {
            return rotateRight(node);
        }

        // Caso Left-Right
        if (bf > 1 && getBalance(node.getLeft()) < 0) {
            node.setLeft(rotateLeft(node.getLeft()));
            return rotateRight(node);
        }

        // Caso Right-Right
        if (bf < -1 && getBalance(node.getRight()) <= 0) {
            return rotateLeft(node);
        }

        // Caso Right-Left
        if (bf < -1 && getBalance(node.getRight()) > 0) {
            node.setRight(rotateRight(node.getRight()));
            return rotateLeft(node);
        }

        return node;
    }

    // ==================== INSERCIÓN ====================

    /**
     * Inserta un valor en el AVL.
     * @param value Valor a insertar.
     * @return true si se insertó, false si ya existía.
     */
    public boolean insert(int value) {
        if (search(value) != null) {
            return false;
        }
        root = insertRecursive(root, value);
        size++;
        return true;
    }

    private AVLNode insertRecursive(AVLNode node, int value) {
        if (node == null) {
            return new AVLNode(value);
        }

        if (value < node.getValue()) {
            node.setLeft(insertRecursive(node.getLeft(), value));
        } else if (value > node.getValue()) {
            node.setRight(insertRecursive(node.getRight(), value));
        } else {
            return node; // Duplicado
        }

        return balance(node);
    }

    // ==================== ELIMINACIÓN ====================

    /**
     * Elimina un valor del AVL.
     * @param value Valor a eliminar.
     * @return true si se eliminó, false si no existía.
     */
    public boolean delete(int value) {
        if (search(value) == null) {
            return false;
        }
        root = deleteRecursive(root, value);
        size--;
        return true;
    }

    private AVLNode deleteRecursive(AVLNode node, int value) {
        if (node == null) return null;

        if (value < node.getValue()) {
            node.setLeft(deleteRecursive(node.getLeft(), value));
        } else if (value > node.getValue()) {
            node.setRight(deleteRecursive(node.getRight(), value));
        } else {
            // Nodo encontrado
            if (node.getLeft() == null || node.getRight() == null) {
                node = (node.getLeft() != null) ? node.getLeft() : node.getRight();
            } else {
                // Sucesor inorden
                AVLNode minNode = findMinNode(node.getRight());
                node.setValue(minNode.getValue());
                node.setRight(deleteRecursive(node.getRight(), minNode.getValue()));
            }
        }

        return balance(node);
    }

    private AVLNode findMinNode(AVLNode node) {
        while (node.getLeft() != null) {
            node = node.getLeft();
        }
        return node;
    }

    // ==================== BÚSQUEDA ====================

    /**
     * Busca un valor en el AVL.
     * @param value Valor a buscar.
     * @return El nodo encontrado o null.
     */
    public AVLNode search(int value) {
        return searchRecursive(root, value);
    }

    public List<Integer> searchPath(int value) {
        List<Integer> path = new ArrayList<>();
        searchWithPath(root, value, path);
        return path;
    }

    private AVLNode searchRecursive(AVLNode node, int value) {
        if (node == null || node.getValue() == value) return node;
        if (value < node.getValue()) return searchRecursive(node.getLeft(), value);
        return searchRecursive(node.getRight(), value);
    }

    private boolean searchWithPath(AVLNode node, int value, List<Integer> path) {
        if (node == null) return false;
        path.add(node.getValue());
        if (value == node.getValue()) return true;
        if (value < node.getValue()) return searchWithPath(node.getLeft(), value, path);
        return searchWithPath(node.getRight(), value, path);
    }

    // ==================== RECORRIDOS ====================

    public List<Integer> preorder() {
        List<Integer> result = new ArrayList<>();
        preorderRec(root, result);
        return result;
    }

    private void preorderRec(AVLNode node, List<Integer> result) {
        if (node != null) {
            result.add(node.getValue());
            preorderRec(node.getLeft(), result);
            preorderRec(node.getRight(), result);
        }
    }

    public List<Integer> inorder() {
        List<Integer> result = new ArrayList<>();
        inorderRec(root, result);
        return result;
    }

    private void inorderRec(AVLNode node, List<Integer> result) {
        if (node != null) {
            inorderRec(node.getLeft(), result);
            result.add(node.getValue());
            inorderRec(node.getRight(), result);
        }
    }

    public List<Integer> postorder() {
        List<Integer> result = new ArrayList<>();
        postorderRec(root, result);
        return result;
    }

    private void postorderRec(AVLNode node, List<Integer> result) {
        if (node != null) {
            postorderRec(node.getLeft(), result);
            postorderRec(node.getRight(), result);
            result.add(node.getValue());
        }
    }

    public List<Integer> levelOrder() {
        List<Integer> result = new ArrayList<>();
        if (root == null) return result;
        Queue<AVLNode> queue = new LinkedList<>();
        queue.add(root);
        while (!queue.isEmpty()) {
            AVLNode current = queue.poll();
            result.add(current.getValue());
            if (current.getLeft() != null) queue.add(current.getLeft());
            if (current.getRight() != null) queue.add(current.getRight());
        }
        return result;
    }

    // ==================== UTILIDADES ====================

    public int getHeight() {
        return (root != null) ? root.getHeight() : -1;
    }

    public int getSize() {
        return size;
    }

    public void clear() {
        root = null;
        size = 0;
    }

    public boolean isEmpty() {
        return root == null;
    }

    /**
     * Serializa el árbol AVL completo a JSON.
     */
    public String toJson() {
        StringBuilder sb = new StringBuilder();
        sb.append("{");
        sb.append("\"size\":").append(size);
        sb.append(",\"height\":").append(getHeight());
        sb.append(",\"root\":");
        if (root != null) {
            sb.append(root.toJson());
        } else {
            sb.append("null");
        }
        sb.append("}");
        return sb.toString();
    }
}
