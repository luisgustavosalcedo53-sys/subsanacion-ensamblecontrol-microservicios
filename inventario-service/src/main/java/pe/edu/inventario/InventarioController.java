package pe.edu.inventario;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.util.*;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/piezas")
public class InventarioController {
  private final JdbcTemplate db;

  public InventarioController(JdbcTemplate d) {
    db = d;
  }

  private Pieza map(java.sql.ResultSet r, int i) throws java.sql.SQLException {
    return new Pieza(
        r.getLong("id"), r.getString("nombre"), r.getInt("stock"), r.getString("unidad"));
  }

  @GetMapping
  public List<Pieza> listar() {
    return db.query("SELECT * FROM piezas ORDER BY id", this::map);
  }

  @GetMapping("/{id}")
  public Pieza buscar(@PathVariable long id) {
    return db.query("SELECT * FROM piezas WHERE id=?", this::map, id).stream()
        .findFirst()
        .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "La pieza no existe"));
  }

  public record Ajuste(@NotNull @Min(0) @Max(1000000) Integer stock) {}

  @PatchMapping("/{id}/stock")
  public Pieza ajustar(@PathVariable long id, @Valid @RequestBody Ajuste a) {
    buscar(id);
    db.update("UPDATE piezas SET stock=? WHERE id=?", a.stock(), id);
    return buscar(id);
  }
}
