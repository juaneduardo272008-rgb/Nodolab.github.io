package server;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import structures.Graph;
import structures.GraphNode;
import utils.JsonHelper;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;

/**
 * Handler HTTP para todas las operaciones del Grafo.
 * Procesa peticiones REST y ejecuta operaciones en la estructura de datos real.
 */
public class GraphHandler implements HttpHandler {
    private final Graph graph;

    public GraphHandler() {
        this.graph = new Graph(false);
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
            if (path.equals("/api/graph/node") && method.equals("POST")) {
                response = handleAddNode(exchange);
            } else if (path.equals("/api/graph/node") && method.equals("DELETE")) {
                response = handleRemoveNode(exchange);
            } else if (path.equals("/api/graph/edge") && method.equals("POST")) {
                response = handleAddEdge(exchange);
            } else if (path.equals("/api/graph/edge") && method.equals("DELETE")) {
                response = handleRemoveEdge(exchange);
            } else if (path.equals("/api/graph/bfs") && method.equals("GET")) {
                response = handleBFS(exchange);
            } else if (path.equals("/api/graph/dfs") && method.equals("GET")) {
                response = handleDFS(exchange);
            } else if (path.equals("/api/graph/data") && method.equals("GET")) {
                response = handleGetGraph();
            } else if (path.equals("/api/graph/clear") && method.equals("POST")) {
                response = handleClear();
            } else if (path.equals("/api/graph/directed") && method.equals("POST")) {
                response = handleSetDirected(exchange);
            } else if (path.equals("/api/graph/node/position") && method.equals("POST")) {
                response = handleUpdatePosition(exchange);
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

    private String handleAddNode(HttpExchange exchange) throws IOException {
        Map<String, String> params = HandlerUtils.parseBody(exchange);
        String label = params.getOrDefault("label", "");
        if (label.isEmpty()) {
            return JsonHelper.errorResponse("Se requiere una etiqueta para el nodo.");
        }
        GraphNode node = graph.addNode(label);
        return JsonHelper.successResponse(
            "Nodo '" + label + "' agregado (ID: " + node.getId() + ").",
            "graph", graph.toJson()
        );
    }

    private String handleRemoveNode(HttpExchange exchange) {
        String query = exchange.getRequestURI().getQuery();
        Map<String, String> params = HandlerUtils.parseQuery(query);
        String id = params.get("id");
        if (id == null || id.isEmpty()) {
            return JsonHelper.errorResponse("Se requiere el ID del nodo.");
        }
        GraphNode node = graph.getNode(id);
        if (node == null) {
            return JsonHelper.errorResponse("Nodo con ID '" + id + "' no encontrado.");
        }
        String label = node.getLabel();
        boolean removed = graph.removeNode(id);
        if (removed) {
            return JsonHelper.successResponse("Nodo '" + label + "' eliminado.", "graph", graph.toJson());
        } else {
            return JsonHelper.errorResponse("No se pudo eliminar el nodo.");
        }
    }

    private String handleAddEdge(HttpExchange exchange) throws IOException {
        Map<String, String> params = HandlerUtils.parseBody(exchange);
        String fromId = params.get("from");
        String toId = params.get("to");
        String weightStr = params.getOrDefault("weight", "1");
        if (fromId == null || toId == null) {
            return JsonHelper.errorResponse("Se requieren los IDs de origen (from) y destino (to).");
        }
        int weight;
        try { weight = Integer.parseInt(weightStr.trim()); }
        catch (NumberFormatException e) { weight = 1; }

        boolean added = graph.addEdge(fromId.trim(), toId.trim(), weight);
        if (added) {
            GraphNode fromNode = graph.getNode(fromId.trim());
            GraphNode toNode = graph.getNode(toId.trim());
            String fromLabel = fromNode != null ? fromNode.getLabel() : fromId;
            String toLabel = toNode != null ? toNode.getLabel() : toId;
            return JsonHelper.successResponse(
                "Arista agregada: " + fromLabel + " → " + toLabel + " (peso: " + weight + ").",
                "graph", graph.toJson()
            );
        } else {
            return JsonHelper.errorResponse("No se pudo agregar la arista.");
        }
    }

    private String handleRemoveEdge(HttpExchange exchange) {
        String query = exchange.getRequestURI().getQuery();
        Map<String, String> params = HandlerUtils.parseQuery(query);
        String fromId = params.get("from");
        String toId = params.get("to");
        if (fromId == null || toId == null) {
            return JsonHelper.errorResponse("Se requieren los parámetros 'from' y 'to'.");
        }
        boolean removed = graph.removeEdge(fromId, toId);
        if (removed) {
            return JsonHelper.successResponse("Arista eliminada.", "graph", graph.toJson());
        } else {
            return JsonHelper.errorResponse("No se encontró la arista.");
        }
    }

    private String handleBFS(HttpExchange exchange) {
        String query = exchange.getRequestURI().getQuery();
        Map<String, String> params = HandlerUtils.parseQuery(query);
        String startId = params.get("start");
        if (startId == null || startId.isEmpty()) {
            return JsonHelper.errorResponse("Se requiere el ID del nodo de inicio (start).");
        }
        GraphNode startNode = graph.getNode(startId);
        if (startNode == null) {
            return JsonHelper.errorResponse("Nodo de inicio no encontrado.");
        }
        List<String> visited = graph.bfs(startId);
        List<String> labels = new ArrayList<>();
        for (String id : visited) {
            GraphNode node = graph.getNode(id);
            if (node != null) labels.add(node.getLabel());
        }
        StringBuilder sb = new StringBuilder();
        sb.append("{");
        sb.append("\"success\":true");
        sb.append(",\"algorithm\":\"BFS\"");
        sb.append(",\"startNode\":\"").append(JsonHelper.escapeJson(startNode.getLabel())).append("\"");
        sb.append(",\"visitedIds\":").append(JsonHelper.stringListToJson(visited));
        sb.append(",\"visitedLabels\":").append(JsonHelper.stringListToJson(labels));
        sb.append(",\"graph\":").append(graph.toJson());
        sb.append("}");
        return sb.toString();
    }

    private String handleDFS(HttpExchange exchange) {
        String query = exchange.getRequestURI().getQuery();
        Map<String, String> params = HandlerUtils.parseQuery(query);
        String startId = params.get("start");
        if (startId == null || startId.isEmpty()) {
            return JsonHelper.errorResponse("Se requiere el ID del nodo de inicio (start).");
        }
        GraphNode startNode = graph.getNode(startId);
        if (startNode == null) {
            return JsonHelper.errorResponse("Nodo de inicio no encontrado.");
        }
        List<String> visited = graph.dfs(startId);
        List<String> labels = new ArrayList<>();
        for (String id : visited) {
            GraphNode node = graph.getNode(id);
            if (node != null) labels.add(node.getLabel());
        }
        StringBuilder sb = new StringBuilder();
        sb.append("{");
        sb.append("\"success\":true");
        sb.append(",\"algorithm\":\"DFS\"");
        sb.append(",\"startNode\":\"").append(JsonHelper.escapeJson(startNode.getLabel())).append("\"");
        sb.append(",\"visitedIds\":").append(JsonHelper.stringListToJson(visited));
        sb.append(",\"visitedLabels\":").append(JsonHelper.stringListToJson(labels));
        sb.append(",\"graph\":").append(graph.toJson());
        sb.append("}");
        return sb.toString();
    }

    private String handleGetGraph() {
        return JsonHelper.successResponse("Grafo obtenido.", "graph", graph.toJson());
    }

    private String handleClear() {
        graph.clear();
        return JsonHelper.successResponse("Grafo limpiado.", "graph", graph.toJson());
    }

    private String handleSetDirected(HttpExchange exchange) throws IOException {
        Map<String, String> params = HandlerUtils.parseBody(exchange);
        String directedStr = params.getOrDefault("directed", "false");
        boolean isDirected = Boolean.parseBoolean(directedStr);
        graph.clear();
        graph.setDirected(isDirected);
        return JsonHelper.successResponse(
            "Grafo configurado como " + (isDirected ? "dirigido" : "no dirigido") + ". Se limpió el grafo.",
            "graph", graph.toJson()
        );
    }

    private String handleUpdatePosition(HttpExchange exchange) throws IOException {
        Map<String, String> params = HandlerUtils.parseBody(exchange);
        String id = params.get("id");
        String xStr = params.get("x");
        String yStr = params.get("y");
        if (id == null || xStr == null || yStr == null) {
            return JsonHelper.errorResponse("Se requieren id, x, y.");
        }
        try {
            double x = Double.parseDouble(xStr);
            double y = Double.parseDouble(yStr);
            graph.updateNodePosition(id, x, y);
            return JsonHelper.successResponse("Posición actualizada.", "graph", graph.toJson());
        } catch (NumberFormatException e) {
            return JsonHelper.errorResponse("Coordenadas inválidas.");
        }
    }
}
