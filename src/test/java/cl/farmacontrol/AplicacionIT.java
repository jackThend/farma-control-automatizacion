package cl.farmacontrol;

import com.sun.net.httpserver.HttpServer;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class AplicacionIT {
    private HttpServer servidor;
    private HttpClient cliente;
    private String direccionBase;

    @BeforeEach
    public void iniciarServidor() throws IOException {
        servidor = Aplicacion.crearServidor(0);
        servidor.start();
        int puerto = servidor.getAddress().getPort();
        direccionBase = "http://localhost:" + puerto;
        cliente = HttpClient.newHttpClient();
    }

    @AfterEach
    public void detenerServidor() {
        servidor.stop(0);
    }

    @Test
    public void paginaPrincipalRespondeCorrectamente() throws IOException, InterruptedException {
        HttpResponse<String> respuesta = hacerGet("/");
        assertEquals(200, respuesta.statusCode());
        assertTrue(respuesta.body().contains("FarmaControl"));
    }

    @Test
    public void rutaDeEstadoRespondeCorrectamente() throws IOException, InterruptedException {
        HttpResponse<String> respuesta = hacerGet("/estado");
        assertEquals(200, respuesta.statusCode());
        assertTrue(respuesta.body().contains("\"estado\":\"ok\""));
    }

    @Test
    public void inventarioEntregaMedicamentosRegistrados() throws IOException, InterruptedException {
        HttpResponse<String> respuesta = hacerGet("/inventario");
        assertEquals(200, respuesta.statusCode());
        assertTrue(respuesta.body().contains("Paracetamol"));
        assertTrue(respuesta.body().contains("\"stock\":20"));
    }

    private HttpResponse<String> hacerGet(String ruta) throws IOException, InterruptedException {
        HttpRequest solicitud = HttpRequest.newBuilder()
                .uri(URI.create(direccionBase + ruta))
                .GET()
                .build();
        return cliente.send(solicitud, HttpResponse.BodyHandlers.ofString());
    }
}
