package cl.farmacontrol;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;

public class Aplicacion {

    public static void main(String[] args) throws IOException {
        // puerto por defecto o el de la variable de entorno
        int puerto = 8080;
        String puertoEntorno = System.getenv("PORT");
        if (puertoEntorno != null && !puertoEntorno.isBlank()) {
            puerto = Integer.parseInt(puertoEntorno);
        }

        HttpServer servidor = crearServidor(puerto);
        servidor.start();

        // System.out.println("puerto usado: " + puerto);
        System.out.println("Servidor iniciado en http://localhost:" + puerto);
    }

    static HttpServer crearServidor(int puerto) throws IOException {
        // datos de prueba del inventario
        GestorInventario gestor = new GestorInventario();
        gestor.registrarMedicamento("Paracetamol", 20);
        gestor.registrarMedicamento("Ibuprofeno", 15);

        // rutas del servidor
        HttpServer servidor = HttpServer.create(new InetSocketAddress(puerto), 0);
        servidor.createContext("/", new ManejadorInicio());
        servidor.createContext("/estado", new ManejadorEstado());
        servidor.createContext("/inventario", new ManejadorInventario(gestor));
        servidor.setExecutor(null);
        return servidor;
    }

    private static void responder(HttpExchange intercambio, String contenido, String tipo) throws IOException {
        byte[] respuesta = contenido.getBytes(StandardCharsets.UTF_8);
        intercambio.getResponseHeaders().set("Content-Type", tipo + "; charset=UTF-8");
        intercambio.sendResponseHeaders(200, respuesta.length);
        try (OutputStream salida = intercambio.getResponseBody()) {
            salida.write(respuesta);
        }
    }

    private static class ManejadorInicio implements HttpHandler {
        @Override
        public void handle(HttpExchange intercambio) throws IOException {
            String pagina = "<!doctype html><html lang='es'><head><meta charset='UTF-8'>"
                    + "<title>FarmaControl</title></head><body><h1>FarmaControl</h1>"
                    + "<p>Servicio de inventario en funcionamiento</p></body></html>";
            responder(intercambio, pagina, "text/html");
        }
    }

    private static class ManejadorEstado implements HttpHandler {
        @Override
        public void handle(HttpExchange intercambio) throws IOException {
            responder(intercambio, "{\"estado\":\"ok\"}", "application/json");
        }
    }

    private static class ManejadorInventario implements HttpHandler {
        private final GestorInventario gestor;

        public ManejadorInventario(GestorInventario gestor) {
            this.gestor = gestor;
        }

        @Override
        public void handle(HttpExchange intercambio) throws IOException {
            responder(intercambio, gestor.obtenerResumenJson(), "application/json");
        }
    }
}
