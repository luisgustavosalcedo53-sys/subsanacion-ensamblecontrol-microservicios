package pe.edu.portal.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import pe.edu.portal.service.PlantaService;

@Controller
public class PortalController {
  private final PlantaService s;

  public PortalController(PlantaService s) {
    this.s = s;
  }

  @GetMapping("/")
  public String panel(Model m) {
    var o = s.ordenes();
    m.addAttribute("ordenes", o);
    m.addAttribute("total", o.size());
    m.addAttribute("completadas", o.stream().filter(x -> "COMPLETADA".equals(x.estado())).count());
    m.addAttribute(
        "robots", s.robots().stream().filter(x -> "DISPONIBLE".equals(x.estado())).count());
    m.addAttribute("inspecciones", s.inspecciones().size());
    return "panel";
  }

  @GetMapping("/ordenes")
  public String ordenes(Model m) {
    m.addAttribute("ordenes", s.ordenes());
    m.addAttribute("robots", s.robots());
    m.addAttribute("piezas", s.piezas());
    return "ordenes";
  }

  @PostMapping("/ordenes")
  public String crear(
      @RequestParam String modelo,
      @RequestParam int cantidad,
      @RequestParam long robotId,
      @RequestParam long piezaId,
      RedirectAttributes ra) {
    s.crear(modelo, cantidad, robotId, piezaId);
    ra.addFlashAttribute("mensaje", "Orden creada correctamente");
    return "redirect:/ordenes";
  }

  @PostMapping("/ordenes/{id}/{accion:iniciar|finalizar}")
  public String cambiar(@PathVariable long id, @PathVariable String accion) {
    s.cambiar(id, accion);
    return "redirect:/ordenes";
  }

  @GetMapping("/robots")
  public String robots(Model m) {
    m.addAttribute("robots", s.robots());
    return "robots";
  }

  @PostMapping("/robots/{id}/estado")
  public String robot(@PathVariable long id, @RequestParam String estado) {
    s.robot(id, estado);
    return "redirect:/robots";
  }

  @GetMapping("/inventario")
  public String inventario(Model m) {
    m.addAttribute("piezas", s.piezas());
    return "inventario";
  }

  @PostMapping("/inventario/{id}/stock")
  public String stock(@PathVariable long id, @RequestParam int stock) {
    s.stock(id, stock);
    return "redirect:/inventario";
  }

  @GetMapping("/calidad")
  public String calidad(Model m) {
    m.addAttribute("inspecciones", s.inspecciones());
    m.addAttribute(
        "ordenes", s.ordenes().stream().filter(x -> "EN_PROCESO".equals(x.estado())).toList());
    return "calidad";
  }

  @PostMapping("/calidad")
  public String inspeccionar(
      @RequestParam long ordenId,
      @RequestParam String resultado,
      @RequestParam String observacion) {
    s.inspeccionar(ordenId, resultado, observacion);
    return "redirect:/calidad";
  }

  @GetMapping("/arquitectura")
  public String arquitectura() {
    return "arquitectura";
  }
}
