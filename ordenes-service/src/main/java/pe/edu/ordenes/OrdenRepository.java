package pe.edu.ordenes;

import java.util.*;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.stereotype.Repository;

@Repository
public class OrdenRepository {
  private final JdbcTemplate db;

  public OrdenRepository(JdbcTemplate d) {
    db = d;
  }

  private Orden map(java.sql.ResultSet r, int i) throws java.sql.SQLException {
    return new Orden(
        r.getLong("id"),
        r.getString("modelo"),
        r.getInt("cantidad"),
        r.getLong("robot_id"),
        r.getLong("pieza_id"),
        r.getString("estado"),
        r.getString("fecha"));
  }

  public List<Orden> listar() {
    return db.query("SELECT * FROM ordenes ORDER BY id DESC", this::map);
  }

  public Optional<Orden> buscar(long id) {
    return db.query("SELECT * FROM ordenes WHERE id=?", this::map, id).stream().findFirst();
  }

  public long crear(CrearOrden o) {
    var key = new GeneratedKeyHolder();
    db.update(
        c -> {
          var p =
              c.prepareStatement(
                  "INSERT INTO ordenes(modelo,cantidad,robot_id,pieza_id,estado,fecha)"
                      + " VALUES(?,?,?,?,'PENDIENTE',CURRENT_TIMESTAMP)",
                  new String[] {"id"});
          p.setString(1, o.modelo().trim());
          p.setInt(2, o.cantidad());
          p.setLong(3, o.robotId());
          p.setLong(4, o.piezaId());
          return p;
        },
        key);
    return key.getKey().longValue();
  }

  public boolean cambiar(long id, String previo, String nuevo) {
    return db.update("UPDATE ordenes SET estado=? WHERE id=? AND estado=?", nuevo, id, previo) == 1;
  }
}
