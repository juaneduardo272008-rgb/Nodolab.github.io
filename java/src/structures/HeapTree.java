package structures;

import java.util.ArrayList;
import java.util.List;

/**
 * Implementación de un Heap Binario (Min-Heap o Max-Heap).
 * Usa un arreglo interno pero serializa como árbol para la visualización.
 * Soporta inserción con sift-up y extracción con sift-down.
 */
public class HeapTree {
    private List<Integer> heap;
    private boolean isMinHeap;

    /**
     * Constructor del Heap.
     * @param isMinHeap true para Min-Heap, false para Max-Heap.
     */
    public HeapTree(boolean isMinHeap) {
        this.heap = new ArrayList<>();
        this.isMinHeap = isMinHeap;
    }

    public HeapTree() {
        this(true); // Min-Heap por defecto
    }

    // ==================== INSERCIÓN ====================

    /**
     * Inserta un valor en el Heap.
     * @param value Valor a insertar.
     * @return true siempre (el heap permite duplicados).
     */
    public boolean insert(int value) {
        heap.add(value);
        siftUp(heap.size() - 1);
        return true;
    }

    /**
     * Sift-Up: sube un elemento hasta restaurar la propiedad del heap.
     */
    private void siftUp(int index) {
        while (index > 0) {
            int parent = (index - 1) / 2;
            if (shouldSwap(index, parent)) {
                swap(index, parent);
                index = parent;
            } else {
                break;
            }
        }
    }

    // ==================== EXTRACCIÓN ====================

    /**
     * Extrae el elemento raíz (mínimo o máximo según el tipo).
     * @return El valor extraído, o Integer.MIN_VALUE si está vacío.
     */
    public int extract() {
        if (heap.isEmpty()) return Integer.MIN_VALUE;

        int extracted = heap.get(0);
        int lastVal = heap.remove(heap.size() - 1);

        if (!heap.isEmpty()) {
            heap.set(0, lastVal);
            siftDown(0);
        }

        return extracted;
    }

    /**
     * Sift-Down: baja un elemento hasta restaurar la propiedad del heap.
     */
    private void siftDown(int index) {
        int size = heap.size();
        while (true) {
            int target = index;
            int left = 2 * index + 1;
            int right = 2 * index + 2;

            if (left < size && shouldSwap(left, target)) {
                target = left;
            }
            if (right < size && shouldSwap(right, target)) {
                target = right;
            }

            if (target != index) {
                swap(index, target);
                index = target;
            } else {
                break;
            }
        }
    }

    // ==================== CONSULTAS ====================

    /**
     * Retorna el valor de la raíz sin extraerlo.
     */
    public int peek() {
        if (heap.isEmpty()) return Integer.MIN_VALUE;
        return heap.get(0);
    }

    /**
     * Busca si un valor existe en el heap.
     */
    public boolean search(int value) {
        return heap.contains(value);
    }

    /**
     * Retorna los elementos del heap en orden de array (por niveles).
     */
    public List<Integer> levelOrder() {
        return new ArrayList<>(heap);
    }

    // ==================== UTILIDADES INTERNAS ====================

    /**
     * Determina si el elemento en indexA debería estar arriba del de indexB.
     */
    private boolean shouldSwap(int childIndex, int parentIndex) {
        if (isMinHeap) {
            return heap.get(childIndex) < heap.get(parentIndex);
        } else {
            return heap.get(childIndex) > heap.get(parentIndex);
        }
    }

    private void swap(int i, int j) {
        int temp = heap.get(i);
        heap.set(i, heap.get(j));
        heap.set(j, temp);
    }

    // ==================== PROPIEDADES ====================

    public int getSize() {
        return heap.size();
    }

    public int getHeight() {
        if (heap.isEmpty()) return -1;
        return (int) (Math.log(heap.size()) / Math.log(2));
    }

    public boolean isMinHeap() {
        return isMinHeap;
    }

    public void setMinHeap(boolean minHeap) {
        this.isMinHeap = minHeap;
        // Rebuild heap con nueva propiedad
        List<Integer> elements = new ArrayList<>(heap);
        heap.clear();
        for (int val : elements) {
            insert(val);
        }
    }

    public void clear() {
        heap.clear();
    }

    public boolean isEmpty() {
        return heap.isEmpty();
    }

    // ==================== SERIALIZACIÓN JSON ====================

    /**
     * Serializa el heap como un árbol binario para visualización.
     * Convierte la representación de array a estructura de árbol JSON.
     */
    public String toJson() {
        StringBuilder sb = new StringBuilder();
        sb.append("{");
        sb.append("\"size\":").append(heap.size());
        sb.append(",\"height\":").append(getHeight());
        sb.append(",\"isMinHeap\":").append(isMinHeap);
        sb.append(",\"root\":");
        if (!heap.isEmpty()) {
            sb.append(nodeToJson(0));
        } else {
            sb.append("null");
        }
        sb.append("}");
        return sb.toString();
    }

    /**
     * Convierte un nodo del array (por índice) a JSON con estructura de árbol.
     */
    private String nodeToJson(int index) {
        if (index >= heap.size()) return "null";

        StringBuilder sb = new StringBuilder();
        sb.append("{");
        sb.append("\"value\":").append(heap.get(index));
        sb.append(",\"index\":").append(index);

        int leftIndex = 2 * index + 1;
        int rightIndex = 2 * index + 2;

        sb.append(",\"left\":");
        if (leftIndex < heap.size()) {
            sb.append(nodeToJson(leftIndex));
        } else {
            sb.append("null");
        }

        sb.append(",\"right\":");
        if (rightIndex < heap.size()) {
            sb.append(nodeToJson(rightIndex));
        } else {
            sb.append("null");
        }

        sb.append("}");
        return sb.toString();
    }
}
