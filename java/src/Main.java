import server.ServerApp;
import java.io.File;

/**
 * Punto de entrada principal de la aplicación.
 * Inicia el servidor HTTP que sirve la plataforma educativa.
 */
public class Main {
    public static void main(String[] args) {
        int port = 8080;

        // Determinar ruta base del proyecto (2 niveles arriba de java/src)
        String currentDir = System.getProperty("user.dir");
        String staticPath;

        // Si se ejecuta desde java/, subir un nivel
        File javaDir = new File(currentDir);
        if (javaDir.getName().equals("java")) {
            staticPath = javaDir.getParent();
        } else if (new File(currentDir, "java").exists()) {
            staticPath = currentDir;
        } else {
            staticPath = currentDir;
        }

        // Leer puerto de variable de entorno (Render.com lo inyecta aquí)
        String portEnv = System.getenv("PORT");
        if (portEnv != null && !portEnv.isEmpty()) {
            try {
                port = Integer.parseInt(portEnv);
            } catch (NumberFormatException e) {
                System.out.println("Puerto de entorno inválido, usando " + port);
            }
        } else if (args.length > 0) {
            // Permitir puerto personalizado por argumento (fallback local)
            try {
                port = Integer.parseInt(args[0]);
            } catch (NumberFormatException e) {
                System.out.println("Puerto inválido, usando " + port);
            }
        }

        try {
            ServerApp serverApp = new ServerApp(port, staticPath);
            serverApp.start();

            // Capturar Ctrl+C para cierre limpio
            Runtime.getRuntime().addShutdownHook(new Thread(() -> {
                System.out.println("\nCerrando servidor...");
                serverApp.stop();
            }));

        } catch (Exception e) {
            System.err.println("Error al iniciar el servidor: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
