package pe.edu.ordenes;

public record Orden(
    long id,
    String modelo,
    int cantidad,
    long robotId,
    long piezaId,
    String estado,
    String fecha) {}
