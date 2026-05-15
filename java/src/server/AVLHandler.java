package server;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import structures.AVLTree;
import utils.JsonHelper;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;

/**
 * Handler HTTP para todas las operaciones del Árbol AVL.
 * Procesa peticiones REST y ejecuta operaciones en la estructura de datos real.
 */
public class AVLHandler implements HttpHandler {
    private final AVLTree tree;

    public AVLHandler() {
        this.tree = new AVLTree();
    }

    @Override
    public void handle(HttpExchange exchange) throws IOException {
        exchange.getResponseHeaders().set("Content-Type", "application/json; charset=UTF-8");
        exchange.getResponseHeaders().set("Access-Control-Allow-Origin", "*");
        exchange.getResponseHeaders().set("Access-Control-Allow-Methods", "GET, POST, DELETE, OPTIONS");
        exchange.getResponseHeaders().set("Access-Control-Allow-Headers", "Content-Type");

        if ("OPTIONS".equals(exchange.getRequestMethod())) {
            exchange.sendResponseHeaders(204, -1);
            return;
        }

        String path = exchange.getRequestURI().getPath();
        String method = exchange.getRequestMethod();
        String response;

        try {
            if (path.equals("/api/avl/insert") && method.equals("POST")) {
                response = handleInsert(exchange);
            } else if (path.equals("/api/avl/delete") && method.equals("POST")) {
                response = handleDelete(exchange);
            } else if (path.equals("/api/avl/search") && method.equals("POST")) {
                response = handleSearch(exchange);
            } else if (path.equals("/api/avl/traversal") && method.equals("GET")) {
                response = handleTraversal(exchange);
            } else if (path.equals("/api/avl/tree") && method.equals("GET")) {
                response = handleGetTree();
            } else if (path.equals("/api/avl/clear") && method.equals("POST")) {
                response = handleClear();
            } else {
                response = JsonHelper.errorResponse("Ruta no encontrada: " + path);
            }
        } catch (Exception e) {
            response = JsonHelper.errorResponse("Error interno: " + e.getMessage());
        }

        byte[] bytes = response.getBytes(StandardCharsets.UTF_8);
        exchange.sendResponseHeaders(200, bytes.length);
        OutputStream os = exchange.getResponseBody();
        os.write(bytes);
        os.close();
    }

    private String handleInsert(HttpExchange exchange) throws IOException {
        Map<String, String> params = HandlerUtils.parseBody(exchange);
        String valueStr = params.get("value");
        if (valueStr == null || valueStr.isEmpty()) {
            return JsonHelper.errorResponse("Se requiere un valor numérico.");
        }
        try {
            int value = Integer.parseInt(valueStr.trim());
            boolean inserted = tree.insert(value);
            if (inserted) {
                return JsonHelper.successWithTree("Valor " + value + " insertado en AVL. Auto-balanceado.", tree.toJson());
            } else {
                return JsonHelper.errorResponse("El valor " + value + " ya existe en el árbol AVL.");
            }
        } catch (NumberFormatException e) {
            return JsonHelper.errorResponse("Valor inválido: debe ser un número entero.");
        }
    }

    private String handleDelete(HttpExchange exchange) throws IOException {
        Map<String, String> params = HandlerUtils.parseBody(exchange);
        String valueStr = params.get("value");
        if (valueStr == null || valueStr.isEmpty()) {
            return JsonHelper.errorResponse("Se requiere un valor numérico.");
        }
        try {
            int value = Integer.parseInt(valueStr.trim());
            boolean deleted = tree.delete(value);
            if (deleted) {
                return JsonHelper.successWithTree("Valor " + value + " eliminado del AVL. Auto-balanceado.", tree.toJson());
            } else {
                return JsonHelper.errorResponse("El valor " + value + " no existe en el árbol AVL.");
            }
        } catch (NumberFormatException e) {
            return JsonHelper.errorResponse("Valor inválido: debe ser un número entero.");
        }
    }

    private String handleSearch(HttpExchange exchange) throws IOException {
        Map<String, String> params = HandlerUtils.parseBody(exchange);
        String valueStr = params.get("value");
        if (valueStr == null || valueStr.isEmpty()) {
            return JsonHelper.errorResponse("Se requiere un valor numérico.");
        }
        try {
            int value = Integer.parseInt(valueStr.trim());
            boolean found = tree.search(value) != null;
            List<Integer> path = tree.searchPath(value);
            return JsonHelper.searchResponse(found, value, path, tree.toJson());
        } catch (NumberFormatException e) {
            return JsonHelper.errorResponse("Valor inválido: debe ser un número entero.");
        }
    }

    private String handleTraversal(HttpExchange exchange) {
        String query = exchange.getRequestURI().getQuery();
        Map<String, String> params = HandlerUtils.parseQuery(query);
        String type = params.getOrDefault("type", "inorder");

        List<Integer> result;
        String typeName;

        switch (type.toLowerCase()) {
            case "preorder":
                result = tree.preorder();
                typeName = "Preorden";
                break;
            case "inorder":
                result = tree.inorder();
                typeName = "Inorden";
                break;
            case "postorder":
                result = tree.postorder();
                typeName = "Postorden";
                break;
            case "levelorder":
                result = tree.levelOrder();
                typeName = "Por Niveles";
                break;
            default:
                return JsonHelper.errorResponse("Tipo de recorrido no válido: " + type);
        }

        return JsonHelper.traversalResponse(typeName, result, tree.toJson());
    }

    private String handleGetTree() {
        return JsonHelper.successWithTree("Árbol AVL obtenido.", tree.toJson());
    }

    private String handleClear() {
        tree.clear();
        return JsonHelper.successWithTree("Árbol AVL limpiado.", tree.toJson());
    }
}
