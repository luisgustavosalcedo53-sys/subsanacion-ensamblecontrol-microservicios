package pe.edu.ordenes;

import jakarta.validation.constraints.*;

public record CrearOrden(
    @NotBlank @Size(max = 80) String modelo,
    @NotNull @Min(1) @Max(1000) Integer cantidad,
    @NotNull @Positive Long robotId,
    @NotNull @Positive Long piezaId) {}
