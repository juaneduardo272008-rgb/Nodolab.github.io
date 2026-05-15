package server;

import com.sun.net.httpserver.HttpServer;
import java.net.InetSocketAddress;

/**
 * Configuración y arranque del servidor HTTP.
 * Registra los handlers REST para todas las estructuras de datos
 * y el handler de archivos estáticos.
 */
public class ServerApp {
    private HttpServer server;
    private final int port;
    private final String staticPath;

    public ServerApp(int port, String staticPath) {
        this.port = port;
        this.staticPath = staticPath;
    }

    /**
     * Inicia el servidor HTTP.
     */
    public void start() throws Exception {
        server = HttpServer.create(new InetSocketAddress("0.0.0.0", port), 0);

        // Registrar handlers de API — Estructuras de datos
        server.createContext("/api/bst", new BSTHandler());
        server.createContext("/api/avl", new AVLHandler());
        server.createContext("/api/binarytree", new BinaryTreeHandler());
        server.createContext("/api/heap", new HeapHandler());
        server.createContext("/api/graph", new GraphHandler());

        // Registrar handler de archivos estáticos (debe ser el último)
        server.createContext("/", new StaticFileHandler(staticPath));

        server.setExecutor(null);
        server.start();

        System.out.println("╔══════════════════════════════════════════════════════╗");
        System.out.println("║  Servidor iniciado correctamente                    ║");
        System.out.println("║  URL: http://localhost:" + port + "                        ║");
        System.out.println("║  Archivos: " + padRight(staticPath, 41) + "║");
        System.out.println("║                                                      ║");
        System.out.println("║  APIs disponibles:                                   ║");
        System.out.println("║    /api/bst         — Árbol BST                      ║");
        System.out.println("║    /api/avl         — Árbol AVL                      ║");
        System.out.println("║    /api/binarytree  — Árbol Binario                  ║");
        System.out.println("║    /api/heap        — Heap                           ║");
        System.out.println("║    /api/graph       — Grafos                         ║");
        System.out.println("║                                                      ║");
        System.out.println("║  Presiona Ctrl+C para detener                        ║");
        System.out.println("╚══════════════════════════════════════════════════════╝");
    }

    public void stop() {
        if (server != null) {
            server.stop(0);
            System.out.println("Servidor detenido.");
        }
    }

    private static String padRight(String s, int n) {
        if (s.length() >= n) return s.substring(0, n);
        return String.format("%-" + n + "s", s);
    }
}
