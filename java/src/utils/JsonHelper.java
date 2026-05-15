package utils;

import java.util.List;

/**
 * Utilidad para construir respuestas JSON sin dependencias externas.
 */
public class JsonHelper {

    /**
     * Crea un JSON de respuesta exitosa con un mensaje.
     */
    public static String successResponse(String message, String dataKey, String dataJson) {
        StringBuilder sb = new StringBuilder();
        sb.append("{");
        sb.append("\"success\":true");
        sb.append(",\"message\":\"").append(escapeJson(message)).append("\"");
        if (dataKey != null && dataJson != null) {
            sb.append(",\"").append(dataKey).append("\":").append(dataJson);
        }
        sb.append("}");
        return sb.toString();
    }

    /**
     * Crea un JSON de respuesta exitosa con datos de árbol.
     */
    public static String successWithTree(String message, String treeJson) {
        StringBuilder sb = new StringBuilder();
        sb.append("{");
        sb.append("\"success\":true");
        sb.append(",\"message\":\"").append(escapeJson(message)).append("\"");
        sb.append(",\"tree\":").append(treeJson);
        sb.append("}");
        return sb.toString();
    }

    /**
     * Crea un JSON de respuesta exitosa con recorrido.
     */
    public static String traversalResponse(String type, List<Integer> traversal, String treeJson) {
        StringBuilder sb = new StringBuilder();
        sb.append("{");
        sb.append("\"success\":true");
        sb.append(",\"type\":\"").append(escapeJson(type)).append("\"");
        sb.append(",\"traversal\":").append(intListToJson(traversal));
        sb.append(",\"tree\":").append(treeJson);
        sb.append("}");
        return sb.toString();
    }

    /**
     * Crea un JSON de respuesta exitosa con búsqueda.
     */
    public static String searchResponse(boolean found, int value, List<Integer> path, String treeJson) {
        StringBuilder sb = new StringBuilder();
        sb.append("{");
        sb.append("\"success\":true");
        sb.append(",\"found\":").append(found);
        sb.append(",\"value\":").append(value);
        sb.append(",\"path\":").append(intListToJson(path));
        sb.append(",\"tree\":").append(treeJson);
        sb.append("}");
        return sb.toString();
    }

    /**
     * Crea un JSON de respuesta de extracción de heap.
     */
    public static String extractResponse(int extracted, String heapJson) {
        StringBuilder sb = new StringBuilder();
        sb.append("{");
        sb.append("\"success\":true");
        sb.append(",\"message\":\"Valor ").append(extracted).append(" extraído.\"");
        sb.append(",\"extracted\":").append(extracted);
        sb.append(",\"tree\":").append(heapJson);
        sb.append("}");
        return sb.toString();
    }

    /**
     * Crea un JSON de respuesta de error.
     */
    public static String errorResponse(String message) {
        return "{\"success\":false,\"message\":\"" + escapeJson(message) + "\"}";
    }

    /**
     * Convierte una lista de enteros a JSON array.
     */
    public static String intListToJson(List<Integer> list) {
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < list.size(); i++) {
            if (i > 0) sb.append(",");
            sb.append(list.get(i));
        }
        sb.append("]");
        return sb.toString();
    }

    /**
     * Convierte una lista de strings a JSON array.
     */
    public static String stringListToJson(List<String> list) {
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < list.size(); i++) {
            if (i > 0) sb.append(",");
            sb.append("\"").append(escapeJson(list.get(i))).append("\"");
        }
        sb.append("]");
        return sb.toString();
    }

    /**
     * Escapa caracteres especiales para JSON.
     */
    public static String escapeJson(String s) {
        if (s == null) return "";
        return s.replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\n", "\\n")
                .replace("\r", "\\r")
                .replace("\t", "\\t");
    }
}
