package pe.edu.portal;

import static org.junit.jupiter.api.Assertions.*;

import com.sun.net.httpserver.HttpServer;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import org.junit.jupiter.api.Test;
import pe.edu.portal.service.PlantaService;

class PlantaServiceHttpTest {
  @Test
  void ajustesUsanPatchEnUnaConexionHttpReal() throws Exception {
    var solicitudes = new ArrayList<String>();
    var server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
    server.createContext(
        "/api/",
        e -> {
          solicitudes.add(
              e.getRequestMethod()
                  + " "
                  + e.getRequestURI()
                  + " "
                  + new String(e.getRequestBody().readAllBytes(), StandardCharsets.UTF_8));
          byte[] response = "{}".getBytes(StandardCharsets.UTF_8);
          e.getResponseHeaders().add("Content-Type", "application/json");
          e.sendResponseHeaders(200, response.length);
          e.getResponseBody().write(response);
          e.close();
        });
    server.start();
    try {
      var url = "http://127.0.0.1:" + server.getAddress().getPort();
      var servicio = new PlantaService(url, url, url, url);
      servicio.robot(2, "MANTENIMIENTO");
      servicio.stock(2, 125);
      assertEquals(2, solicitudes.size());
      assertTrue(solicitudes.get(0).startsWith("PATCH /api/robots/2/estado "));
      assertTrue(solicitudes.get(0).contains("MANTENIMIENTO"));
      assertTrue(solicitudes.get(1).startsWith("PATCH /api/piezas/2/stock "));
      assertTrue(solicitudes.get(1).contains("125"));
    } finally {
      server.stop(0);
    }
  }
}
