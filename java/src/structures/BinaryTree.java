package structures;

import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;
import java.util.Queue;

/**
 * Implementación de un Árbol Binario genérico.
 * A diferencia del BST, la inserción se hace por niveles (BFS)
 * llenando de izquierda a derecha sin orden particular.
 * Reutiliza BSTNode como estructura base.
 */
public class BinaryTree {
    private BSTNode root;
    private int size;

    public BinaryTree() {
        this.root = null;
        this.size = 0;
    }

    // ==================== INSERCIÓN ====================

    /**
     * Inserta un valor en el primer espacio disponible por niveles (BFS).
     * Llena de izquierda a derecha, nivel por nivel.
     * @param value Valor a insertar.
     * @return true siempre (permite duplicados en árbol binario genérico).
     */
    public boolean insert(int value) {
        BSTNode newNode = new BSTNode(value);

        if (root == null) {
            root = newNode;
            size++;
            return true;
        }

        Queue<BSTNode> queue = new LinkedList<>();
        queue.add(root);

        while (!queue.isEmpty()) {
            BSTNode current = queue.poll();

            if (current.getLeft() == null) {
                current.setLeft(newNode);
                size++;
                return true;
            } else {
                queue.add(current.getLeft());
            }

            if (current.getRight() == null) {
                current.setRight(newNode);
                size++;
                return true;
            } else {
                queue.add(current.getRight());
            }
        }

        size++;
        return true;
    }

    // ==================== ELIMINACIÓN ====================

    /**
     * Elimina un valor del árbol binario.
     * Reemplaza el nodo a eliminar con el último nodo (por niveles)
     * y luego elimina el último nodo.
     * @param value Valor a eliminar.
     * @return true si se eliminó, false si no existía.
     */
    public boolean delete(int value) {
        if (root == null) return false;

        // Caso especial: un solo nodo
        if (root.getLeft() == null && root.getRight() == null) {
            if (root.getValue() == value) {
                root = null;
                size--;
                return true;
            }
            return false;
        }

        Queue<BSTNode> queue = new LinkedList<>();
        queue.add(root);
        BSTNode targetNode = null;
        BSTNode lastNode = null;
        BSTNode parentOfLast = null;

        while (!queue.isEmpty()) {
            lastNode = queue.poll();

            if (lastNode.getValue() == value) {
                targetNode = lastNode;
            }

            if (lastNode.getLeft() != null) {
                parentOfLast = lastNode;
                queue.add(lastNode.getLeft());
            }
            if (lastNode.getRight() != null) {
                parentOfLast = lastNode;
                queue.add(lastNode.getRight());
            }
        }

        if (targetNode == null) return false;

        // Reemplazar valor del nodo objetivo con el valor del último nodo
        targetNode.setValue(lastNode.getValue());

        // Eliminar el último nodo
        if (parentOfLast != null) {
            if (parentOfLast.getRight() == lastNode) {
                parentOfLast.setRight(null);
            } else {
                parentOfLast.setLeft(null);
            }
        }

        size--;
        return true;
    }

    // ==================== BÚSQUEDA ====================

    /**
     * Busca un valor en el árbol binario (BFS).
     * @param value Valor a buscar.
     * @return true si existe, false si no.
     */
    public boolean search(int value) {
        if (root == null) return false;
        Queue<BSTNode> queue = new LinkedList<>();
        queue.add(root);
        while (!queue.isEmpty()) {
            BSTNode current = queue.poll();
            if (current.getValue() == value) return true;
            if (current.getLeft() != null) queue.add(current.getLeft());
            if (current.getRight() != null) queue.add(current.getRight());
        }
        return false;
    }

    /**
     * Retorna el camino BFS hasta encontrar el valor.
     */
    public List<Integer> searchPath(int value) {
        List<Integer> path = new ArrayList<>();
        if (root == null) return path;
        Queue<BSTNode> queue = new LinkedList<>();
        queue.add(root);
        while (!queue.isEmpty()) {
            BSTNode current = queue.poll();
            path.add(current.getValue());
            if (current.getValue() == value) return path;
            if (current.getLeft() != null) queue.add(current.getLeft());
            if (current.getRight() != null) queue.add(current.getRight());
        }
        return path;
    }

    // ==================== RECORRIDOS ====================

    public List<Integer> preorder() {
        List<Integer> result = new ArrayList<>();
        preorderRec(root, result);
        return result;
    }

    private void preorderRec(BSTNode node, List<Integer> result) {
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

    private void inorderRec(BSTNode node, List<Integer> result) {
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

    private void postorderRec(BSTNode node, List<Integer> result) {
        if (node != null) {
            postorderRec(node.getLeft(), result);
            postorderRec(node.getRight(), result);
            result.add(node.getValue());
        }
    }

    public List<Integer> levelOrder() {
        List<Integer> result = new ArrayList<>();
        if (root == null) return result;
        Queue<BSTNode> queue = new LinkedList<>();
        queue.add(root);
        while (!queue.isEmpty()) {
            BSTNode current = queue.poll();
            result.add(current.getValue());
            if (current.getLeft() != null) queue.add(current.getLeft());
            if (current.getRight() != null) queue.add(current.getRight());
        }
        return result;
    }

    // ==================== UTILIDADES ====================

    public int getHeight() {
        return getHeightRec(root);
    }

    private int getHeightRec(BSTNode node) {
        if (node == null) return -1;
        return 1 + Math.max(getHeightRec(node.getLeft()), getHeightRec(node.getRight()));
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
     * Serializa el árbol binario a JSON.
     * Reutiliza el toJson() de BSTNode.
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
