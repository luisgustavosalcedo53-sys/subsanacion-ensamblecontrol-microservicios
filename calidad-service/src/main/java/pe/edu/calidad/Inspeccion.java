package pe.edu.calidad;

public record Inspeccion(
    long id, long ordenId, String resultado, String observacion, String fecha) {}
