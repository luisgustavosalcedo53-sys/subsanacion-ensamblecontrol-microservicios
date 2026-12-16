package pe.edu.ordenes;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.client.*;
import org.springframework.web.server.ResponseStatusException;

@Component
public class PlantaClient {
  public record Robot(long id, String nombre, String tarea, String estado) {}

  public record Pieza(long id, String nombre, int stock, String unidad) {}

  public record Inspeccion(
      long id, long ordenId, String resultado, String observacion, String fecha) {}

  private final RestClient robots, piezas, calidad;

  private RestClient cliente(String url) {
    var f = new org.springframework.http.client.SimpleClientHttpRequestFactory();
    f.setConnectTimeout(2000);
    f.setReadTimeout(3000);
    return RestClient.builder().baseUrl(url).requestFactory(f).build();
  }

  public PlantaClient(
      @Value("${servicios.robots.url}") String r,
      @Value("${servicios.inventario.url}") String p,
      @Value("${servicios.calidad.url}") String c) {
    robots = cliente(r);
    piezas = cliente(p);
    calidad = cliente(c);
  }

  public void validar(CrearOrden o) {
    Robot r;
    Pieza p;
    try {
      r = robots.get().uri("/api/robots/{id}", o.robotId()).retrieve().body(Robot.class);
      p = piezas.get().uri("/api/piezas/{id}", o.piezaId()).retrieve().body(Pieza.class);
    } catch (HttpClientErrorException.NotFound e) {
      throw new ResponseStatusException(HttpStatus.NOT_FOUND, "El robot o la pieza no existe");
    }
    if (r == null || p == null)
      throw new ResponseStatusException(
          HttpStatus.SERVICE_UNAVAILABLE, "Respuesta incompleta de un servicio");
    if (!"DISPONIBLE".equals(r.estado()))
      throw new ResponseStatusException(HttpStatus.CONFLICT, "El robot está en mantenimiento");
    if (p.stock() < o.cantidad())
      throw new ResponseStatusException(
          HttpStatus.CONFLICT, "Stock insuficiente para planificar la orden");
  }

  public boolean aprobada(long id) {
    var datos =
        calidad.get().uri("/api/inspecciones?ordenId={id}", id).retrieve().body(Inspeccion[].class);
    return datos != null && datos.length > 0 && "APROBADO".equals(datos[0].resultado());
  }
}
