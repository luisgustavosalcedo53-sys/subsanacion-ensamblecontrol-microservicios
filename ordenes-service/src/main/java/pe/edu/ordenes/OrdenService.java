package pe.edu.ordenes;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class OrdenService {
  private final OrdenRepository repo;
  private final PlantaClient planta;

  public OrdenService(OrdenRepository r, PlantaClient p) {
    repo = r;
    planta = p;
  }

  public java.util.List<Orden> listar() {
    return repo.listar();
  }

  public Orden buscar(long id) {
    return repo.buscar(id)
        .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "La orden no existe"));
  }

  public Orden crear(CrearOrden o) {
    planta.validar(o);
    return buscar(repo.crear(o));
  }

  public Orden iniciar(long id) {
    var o = buscar(id);
    if (!"PENDIENTE".equals(o.estado()))
      throw new ResponseStatusException(
          HttpStatus.CONFLICT, "Solo se puede iniciar una orden pendiente");
    planta.validar(new CrearOrden(o.modelo(), o.cantidad(), o.robotId(), o.piezaId()));
    if (!repo.cambiar(id, "PENDIENTE", "EN_PROCESO"))
      throw new ResponseStatusException(HttpStatus.CONFLICT, "La orden cambió de estado");
    return buscar(id);
  }

  public Orden finalizar(long id) {
    if (!"EN_PROCESO".equals(buscar(id).estado()))
      throw new ResponseStatusException(HttpStatus.CONFLICT, "La orden debe estar en proceso");
    if (!planta.aprobada(id))
      throw new ResponseStatusException(
          HttpStatus.CONFLICT, "La última inspección debe estar aprobada");
    if (!repo.cambiar(id, "EN_PROCESO", "COMPLETADA"))
      throw new ResponseStatusException(HttpStatus.CONFLICT, "La orden cambió de estado");
    return buscar(id);
  }
}
