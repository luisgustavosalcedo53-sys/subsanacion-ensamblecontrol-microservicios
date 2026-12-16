package pe.edu.portal.model;

public class Datos {
  public record Orden(
      long id,
      String modelo,
      int cantidad,
      long robotId,
      long piezaId,
      String estado,
      String fecha) {}

  public record Robot(long id, String nombre, String tarea, String estado) {}

  public record Pieza(long id, String nombre, int stock, String unidad) {}

  public record Inspeccion(
      long id, long ordenId, String resultado, String observacion, String fecha) {}
}
