package pe.edu.robots;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.util.*;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/robots")
public class RobotController {
  private final JdbcTemplate db;

  public RobotController(JdbcTemplate d) {
    db = d;
  }

  private Robot map(java.sql.ResultSet r, int i) throws java.sql.SQLException {
    return new Robot(
        r.getLong("id"), r.getString("nombre"), r.getString("tarea"), r.getString("estado"));
  }

  @GetMapping
  public List<Robot> listar() {
    return db.query("SELECT * FROM robots ORDER BY id", this::map);
  }

  @GetMapping("/{id}")
  public Robot buscar(@PathVariable long id) {
    return db.query("SELECT * FROM robots WHERE id=?", this::map, id).stream()
        .findFirst()
        .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "El robot no existe"));
  }

  public record Estado(@NotNull @Pattern(regexp = "DISPONIBLE|MANTENIMIENTO") String estado) {}

  @PatchMapping("/{id}/estado")
  public Robot estado(@PathVariable long id, @Valid @RequestBody Estado e) {
    buscar(id);
    db.update("UPDATE robots SET estado=? WHERE id=?", e.estado(), id);
    return buscar(id);
  }
}
