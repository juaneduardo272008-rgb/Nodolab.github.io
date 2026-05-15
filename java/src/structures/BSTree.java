package structures;

import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;
import java.util.Queue;

/**
 * Implementación de un Árbol Binario de Búsqueda (BST).
 * Soporta inserción, eliminación, búsqueda y recorridos
 * (preorden, inorden, postorden, por niveles).
 */
public class BSTree {
    private BSTNode root;
    private int size;

    /**
     * Constructor: crea un árbol vacío.
     */
    public BSTree() {
        this.root = null;
        this.size = 0;
    }

    // ==================== INSERCIÓN ====================

    /**
     * Inserta un valor en el BST.
     * @param value Valor a insertar.
     * @return true si se insertó, false si ya existía.
     */
    public boolean insert(int value) {
        if (search(value) != null) {
            return false; // No permitir duplicados
        }
        root = insertRecursive(root, value);
        size++;
        return true;
    }

    private BSTNode insertRecursive(BSTNode node, int value) {
        if (node == null) {
            return new BSTNode(value);
        }

        if (value < node.getValue()) {
            node.setLeft(insertRecursive(node.getLeft(), value));
        } else if (value > node.getValue()) {
            node.setRight(insertRecursive(node.getRight(), value));
        }

        return node;
    }

    // ==================== BÚSQUEDA ====================

    /**
     * Busca un valor en el BST.
     * @param value Valor a buscar.
     * @return El nodo encontrado o null si no existe.
     */
    public BSTNode search(int value) {
        return searchRecursive(root, value);
    }

    /**
     * Busca un valor y retorna el camino recorrido.
     * @param value Valor a buscar.
     * @return Lista con los valores visitados durante la búsqueda.
     */
    public List<Integer> searchPath(int value) {
        List<Integer> path = new ArrayList<>();
        searchWithPath(root, value, path);
        return path;
    }

    private BSTNode searchRecursive(BSTNode node, int value) {
        if (node == null || node.getValue() == value) {
            return node;
        }

        if (value < node.getValue()) {
            return searchRecursive(node.getLeft(), value);
        } else {
            return searchRecursive(node.getRight(), value);
        }
    }

    private boolean searchWithPath(BSTNode node, int value, List<Integer> path) {
        if (node == null) {
            return false;
        }
        path.add(node.getValue());

        if (value == node.getValue()) {
            return true;
        } else if (value < node.getValue()) {
            return searchWithPath(node.getLeft(), value, path);
        } else {
            return searchWithPath(node.getRight(), value, path);
        }
    }

    // ==================== ELIMINACIÓN ====================

    /**
     * Elimina un valor del BST.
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

    private BSTNode deleteRecursive(BSTNode node, int value) {
        if (node == null) {
            return null;
        }

        if (value < node.getValue()) {
            node.setLeft(deleteRecursive(node.getLeft(), value));
        } else if (value > node.getValue()) {
            node.setRight(deleteRecursive(node.getRight(), value));
        } else {
            // Caso 1: Nodo hoja (sin hijos)
            if (node.isLeaf()) {
                return null;
            }
            // Caso 2: Nodo con un solo hijo
            if (node.getLeft() == null) {
                return node.getRight();
            }
            if (node.getRight() == null) {
                return node.getLeft();
            }
            // Caso 3: Nodo con dos hijos
            // Encontrar el sucesor inorden (mínimo del subárbol derecho)
            int minValue = findMin(node.getRight());
            node.setValue(minValue);
            node.setRight(deleteRecursive(node.getRight(), minValue));
        }

        return node;
    }

    /**
     * Encuentra el valor mínimo en un subárbol.
     */
    private int findMin(BSTNode node) {
        while (node.getLeft() != null) {
            node = node.getLeft();
        }
        return node.getValue();
    }

    // ==================== RECORRIDOS ====================

    /**
     * Recorrido Preorden: Raíz → Izquierda → Derecha
     * @return Lista con los valores en preorden.
     */
    public List<Integer> preorder() {
        List<Integer> result = new ArrayList<>();
        preorderRecursive(root, result);
        return result;
    }

    private void preorderRecursive(BSTNode node, List<Integer> result) {
        if (node != null) {
            result.add(node.getValue());          // Visitar raíz
            preorderRecursive(node.getLeft(), result);  // Recorrer izquierda
            preorderRecursive(node.getRight(), result); // Recorrer derecha
        }
    }

    /**
     * Recorrido Inorden: Izquierda → Raíz → Derecha
     * @return Lista con los valores en inorden (ordenados).
     */
    public List<Integer> inorder() {
        List<Integer> result = new ArrayList<>();
        inorderRecursive(root, result);
        return result;
    }

    private void inorderRecursive(BSTNode node, List<Integer> result) {
        if (node != null) {
            inorderRecursive(node.getLeft(), result);   // Recorrer izquierda
            result.add(node.getValue());          // Visitar raíz
            inorderRecursive(node.getRight(), result);  // Recorrer derecha
        }
    }

    /**
     * Recorrido Postorden: Izquierda → Derecha → Raíz
     * @return Lista con los valores en postorden.
     */
    public List<Integer> postorder() {
        List<Integer> result = new ArrayList<>();
        postorderRecursive(root, result);
        return result;
    }

    private void postorderRecursive(BSTNode node, List<Integer> result) {
        if (node != null) {
            postorderRecursive(node.getLeft(), result);  // Recorrer izquierda
            postorderRecursive(node.getRight(), result); // Recorrer derecha
            result.add(node.getValue());           // Visitar raíz
        }
    }

    /**
     * Recorrido por Niveles (BFS): visita nodo por nodo de arriba hacia abajo.
     * @return Lista con los valores por niveles.
     */
    public List<Integer> levelOrder() {
        List<Integer> result = new ArrayList<>();
        if (root == null) return result;

        Queue<BSTNode> queue = new LinkedList<>();
        queue.add(root);

        while (!queue.isEmpty()) {
            BSTNode current = queue.poll();
            result.add(current.getValue());

            if (current.getLeft() != null) {
                queue.add(current.getLeft());
            }
            if (current.getRight() != null) {
                queue.add(current.getRight());
            }
        }

        return result;
    }

    // ==================== UTILIDADES ====================

    /**
     * Obtiene la altura del árbol.
     * @return Altura del árbol (-1 si está vacío).
     */
    public int getHeight() {
        return getHeightRecursive(root);
    }

    private int getHeightRecursive(BSTNode node) {
        if (node == null) return -1;
        return 1 + Math.max(getHeightRecursive(node.getLeft()),
                           getHeightRecursive(node.getRight()));
    }

    /**
     * Obtiene el número de nodos.
     */
    public int getSize() {
        return size;
    }

    /**
     * Limpia el árbol.
     */
    public void clear() {
        root = null;
        size = 0;
    }

    /**
     * Verifica si el árbol está vacío.
     */
    public boolean isEmpty() {
        return root == null;
    }

    /**
     * Serializa el árbol completo a JSON.
     * @return String JSON del árbol.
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
