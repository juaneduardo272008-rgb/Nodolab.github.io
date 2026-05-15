package server;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import structures.HeapTree;
import utils.JsonHelper;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;

/**
 * Handler HTTP para todas las operaciones del Heap.
 */
public class HeapHandler implements HttpHandler {
    private HeapTree heap;

    public HeapHandler() {
        this.heap = new HeapTree(true); // Min-Heap por defecto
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
            if (path.equals("/api/heap/insert") && method.equals("POST")) {
                response = handleInsert(exchange);
            } else if (path.equals("/api/heap/extract") && method.equals("POST")) {
                response = handleExtract();
            } else if (path.equals("/api/heap/peek") && method.equals("GET")) {
                response = handlePeek();
            } else if (path.equals("/api/heap/tree") && method.equals("GET")) {
                response = handleGetHeap();
            } else if (path.equals("/api/heap/clear") && method.equals("POST")) {
                response = handleClear();
            } else if (path.equals("/api/heap/type") && method.equals("POST")) {
                response = handleSetType(exchange);
            } else if (path.equals("/api/heap/traversal") && method.equals("GET")) {
                response = handleTraversal();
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
            heap.insert(value);
            String heapType = heap.isMinHeap() ? "Min-Heap" : "Max-Heap";
            return JsonHelper.successWithTree("Valor " + value + " insertado en " + heapType + ".", heap.toJson());
        } catch (NumberFormatException e) {
            return JsonHelper.errorResponse("Valor inválido: debe ser un número entero.");
        }
    }

    private String handleExtract() {
        if (heap.isEmpty()) {
            return JsonHelper.errorResponse("El heap está vacío.");
        }
        int extracted = heap.extract();
        return JsonHelper.extractResponse(extracted, heap.toJson());
    }

    private String handlePeek() {
        if (heap.isEmpty()) {
            return JsonHelper.errorResponse("El heap está vacío.");
        }
        int top = heap.peek();
        String heapType = heap.isMinHeap() ? "mínimo" : "máximo";
        return JsonHelper.successWithTree("El valor " + heapType + " es " + top + ".", heap.toJson());
    }

    private String handleGetHeap() {
        return JsonHelper.successWithTree("Heap obtenido.", heap.toJson());
    }

    private String handleClear() {
        heap.clear();
        return JsonHelper.successWithTree("Heap limpiado.", heap.toJson());
    }

    private String handleSetType(HttpExchange exchange) throws IOException {
        Map<String, String> params = HandlerUtils.parseBody(exchange);
        String typeStr = params.getOrDefault("isMinHeap", "true");
        boolean isMin = Boolean.parseBoolean(typeStr);
        heap.setMinHeap(isMin);
        String heapType = isMin ? "Min-Heap" : "Max-Heap";
        return JsonHelper.successWithTree("Cambiado a " + heapType + ". Heap reorganizado.", heap.toJson());
    }

    private String handleTraversal() {
        List<Integer> result = heap.levelOrder();
        return JsonHelper.traversalResponse("Por Niveles", result, heap.toJson());
    }
}
