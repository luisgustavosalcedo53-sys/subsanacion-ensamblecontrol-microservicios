package pe.edu.calidad;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.util.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/inspecciones")
public class CalidadController {
  private final JdbcTemplate db;
  private final RestClient ordenes;

  public CalidadController(JdbcTemplate d, @Value("${servicios.ordenes.url}") String u) {
    db = d;
    var f = new org.springframework.http.client.SimpleClientHttpRequestFactory();
    f.setConnectTimeout(2000);
    f.setReadTimeout(3000);
    ordenes = RestClient.builder().baseUrl(u).requestFactory(f).build();
  }

  private Inspeccion map(java.sql.ResultSet r, int i) throws java.sql.SQLException {
    return new Inspeccion(
        r.getLong("id"),
        r.getLong("orden_id"),
        r.getString("resultado"),
        r.getString("observacion"),
        r.getString("fecha"));
  }

  @GetMapping
  public List<Inspeccion> listar(@RequestParam(required = false) Long ordenId) {
    return ordenId == null
        ? db.query("SELECT * FROM inspecciones ORDER BY id DESC", this::map)
        : db.query(
            "SELECT * FROM inspecciones WHERE orden_id=? ORDER BY id DESC", this::map, ordenId);
  }

  public record Nueva(
      @NotNull @Positive Long ordenId,
      @NotNull @Pattern(regexp = "APROBADO|RECHAZADO") String resultado,
      @NotBlank @Size(max = 300) String observacion) {}

  public record Orden(long id, String estado) {}

  @PostMapping
  @ResponseStatus(HttpStatus.CREATED)
  public Inspeccion crear(@Valid @RequestBody Nueva n) {
    Orden o;
    try {
      o = ordenes.get().uri("/api/ordenes/{id}", n.ordenId()).retrieve().body(Orden.class);
    } catch (HttpClientErrorException.NotFound e) {
      throw new ResponseStatusException(HttpStatus.NOT_FOUND, "La orden no existe");
    }
    if (o == null)
      throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "Órdenes no responde");
    if (!"EN_PROCESO".equals(o.estado()))
      throw new ResponseStatusException(
          HttpStatus.CONFLICT, "Solo se inspeccionan órdenes en proceso");
    var key = new GeneratedKeyHolder();
    db.update(
        c -> {
          var p =
              c.prepareStatement(
                  "INSERT INTO inspecciones(orden_id,resultado,observacion,fecha)"
                      + " VALUES(?,?,?,CURRENT_TIMESTAMP)",
                  new String[] {"id"});
          p.setLong(1, n.ordenId());
          p.setString(2, n.resultado());
          p.setString(3, n.observacion().trim());
          return p;
        },
        key);
    long id = key.getKey().longValue();
    return db.query("SELECT * FROM inspecciones WHERE id=?", this::map, id).get(0);
  }
}
