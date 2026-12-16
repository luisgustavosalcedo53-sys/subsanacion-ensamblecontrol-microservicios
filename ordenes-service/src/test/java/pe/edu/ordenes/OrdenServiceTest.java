package pe.edu.ordenes;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.util.*;
import org.junit.jupiter.api.*;
import org.springframework.web.server.ResponseStatusException;

class OrdenServiceTest {
  OrdenRepository repo;
  PlantaClient cliente;
  OrdenService s;

  @BeforeEach
  void setup() {
    repo = mock(OrdenRepository.class);
    cliente = mock(PlantaClient.class);
    s = new OrdenService(repo, cliente);
  }

  @Test
  void noFinalizaSinCalidad() {
    when(repo.buscar(1)).thenReturn(Optional.of(new Orden(1, "A", 1, 1, 1, "EN_PROCESO", "hoy")));
    when(cliente.aprobada(1)).thenReturn(false);
    assertThrows(ResponseStatusException.class, () -> s.finalizar(1));
    verify(repo, never()).cambiar(anyLong(), anyString(), anyString());
  }

  @Test
  void noIniciaOrdenCompletada() {
    when(repo.buscar(1)).thenReturn(Optional.of(new Orden(1, "A", 1, 1, 1, "COMPLETADA", "hoy")));
    assertThrows(ResponseStatusException.class, () -> s.iniciar(1));
    verifyNoInteractions(cliente);
  }

  @Test
  void iniciaConValidacion() {
    var o = new Orden(1, "A", 1, 1, 1, "PENDIENTE", "hoy");
    when(repo.buscar(1)).thenReturn(Optional.of(o));
    when(repo.cambiar(1, "PENDIENTE", "EN_PROCESO")).thenReturn(true);
    s.iniciar(1);
    verify(cliente).validar(new CrearOrden("A", 1, 1L, 1L));
    verify(repo).cambiar(1, "PENDIENTE", "EN_PROCESO");
  }
}
