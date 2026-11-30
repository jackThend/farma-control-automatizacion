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

public class AceptacionIT {
    private HttpServer servidorLocal;
    private HttpClient cliente;
    private String direccionBase;

    @BeforeEach
    public void configurarServicio() throws IOException {
        direccionBase = System.getenv("URL_BASE");
        if (direccionBase == null || direccionBase.isBlank()) {
            servidorLocal = Aplicacion.crearServidor(0);
            servidorLocal.start();
            direccionBase = "http://localhost:" + servidorLocal.getAddress().getPort();
        }
        cliente = HttpClient.newHttpClient();
    }

    @AfterEach
    public void detenerServidorLocal() {
        if (servidorLocal != null) {
            servidorLocal.stop(0);
        }
    }

    @Test
    public void usuarioCompruebaQueElServicioEstaDisponible() throws IOException, InterruptedException {
        HttpResponse<String> respuesta = hacerGet("/estado");

        assertEquals(200, respuesta.statusCode());
        assertEquals("{\"estado\":\"ok\"}", respuesta.body());
    }

    @Test
    public void usuarioConsultaElInventarioYRevisaElStock() throws IOException, InterruptedException {
        HttpResponse<String> respuesta = hacerGet("/inventario");

        assertEquals(200, respuesta.statusCode());
        assertTrue(respuesta.body().contains("\"nombre\":\"Paracetamol\""));
        assertTrue(respuesta.body().contains("\"stock\":20"));
        assertTrue(respuesta.body().contains("\"nombre\":\"Ibuprofeno\""));
        assertTrue(respuesta.body().contains("\"stock\":15"));
    }

    private HttpResponse<String> hacerGet(String ruta) throws IOException, InterruptedException {
        HttpRequest solicitud = HttpRequest.newBuilder()
                .uri(URI.create(direccionBase + ruta))
                .GET()
                .build();
        return cliente.send(solicitud, HttpResponse.BodyHandlers.ofString());
    }
}
