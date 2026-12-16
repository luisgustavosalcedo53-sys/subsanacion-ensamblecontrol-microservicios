package pe.edu.portal.service;

import java.util.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import pe.edu.portal.model.Datos.*;

@Service
public class PlantaService {
  private final RestClient ordenes, robots, inventario, calidad;

  private RestClient cliente(String u) {
    var client =
        java.net.http.HttpClient.newBuilder()
            .connectTimeout(java.time.Duration.ofSeconds(2))
            .build();
    var f = new org.springframework.http.client.JdkClientHttpRequestFactory(client);
    f.setReadTimeout(java.time.Duration.ofSeconds(3));
    return RestClient.builder().baseUrl(u).requestFactory(f).build();
  }

  public PlantaService(
      @Value("${servicios.ordenes.url}") String o,
      @Value("${servicios.robots.url}") String r,
      @Value("${servicios.inventario.url}") String i,
      @Value("${servicios.calidad.url}") String c) {
    ordenes = cliente(o);
    robots = cliente(r);
    inventario = cliente(i);
    calidad = cliente(c);
  }

  public List<Orden> ordenes() {
    return Arrays.asList(ordenes.get().uri("/api/ordenes").retrieve().body(Orden[].class));
  }

  public List<Robot> robots() {
    return Arrays.asList(robots.get().uri("/api/robots").retrieve().body(Robot[].class));
  }

  public List<Pieza> piezas() {
    return Arrays.asList(inventario.get().uri("/api/piezas").retrieve().body(Pieza[].class));
  }

  public List<Inspeccion> inspecciones() {
    return Arrays.asList(
        calidad.get().uri("/api/inspecciones").retrieve().body(Inspeccion[].class));
  }

  public void crear(String modelo, int cantidad, long robot, long pieza) {
    ordenes
        .post()
        .uri("/api/ordenes")
        .body(Map.of("modelo", modelo, "cantidad", cantidad, "robotId", robot, "piezaId", pieza))
        .retrieve()
        .toBodilessEntity();
  }

  public void cambiar(long id, String accion) {
    ordenes.post().uri("/api/ordenes/{id}/{accion}", id, accion).retrieve().toBodilessEntity();
  }

  public void inspeccionar(long id, String resultado, String observacion) {
    calidad
        .post()
        .uri("/api/inspecciones")
        .body(Map.of("ordenId", id, "resultado", resultado, "observacion", observacion))
        .retrieve()
        .toBodilessEntity();
  }

  public void robot(long id, String estado) {
    robots
        .patch()
        .uri("/api/robots/{id}/estado", id)
        .body(Map.of("estado", estado))
        .retrieve()
        .toBodilessEntity();
  }

  public void stock(long id, int stock) {
    inventario
        .patch()
        .uri("/api/piezas/{id}/stock", id)
        .body(Map.of("stock", stock))
        .retrieve()
        .toBodilessEntity();
  }
}
