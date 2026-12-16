package pe.edu.ordenes;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/ordenes")
public class OrdenController {
  private final OrdenService service;

  public OrdenController(OrdenService s) {
    service = s;
  }

  @GetMapping
  public java.util.List<Orden> listar() {
    return service.listar();
  }

  @GetMapping("/{id}")
  public Orden buscar(@PathVariable long id) {
    return service.buscar(id);
  }

  @PostMapping
  @ResponseStatus(HttpStatus.CREATED)
  public Orden crear(@Valid @RequestBody CrearOrden o) {
    return service.crear(o);
  }

  @PostMapping("/{id}/iniciar")
  public Orden iniciar(@PathVariable long id) {
    return service.iniciar(id);
  }

  @PostMapping("/{id}/finalizar")
  public Orden finalizar(@PathVariable long id) {
    return service.finalizar(id);
  }
}
